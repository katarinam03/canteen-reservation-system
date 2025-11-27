package com.example.canteen_system.service;

import com.example.canteen_system.model.Canteen;
import com.example.canteen_system.model.Student;
import com.example.canteen_system.model.WorkingHours;
import com.example.canteen_system.repository.CanteenRepository;
import com.example.canteen_system.repository.ReservationRepository;
import com.example.canteen_system.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CanteenService {

    private final CanteenRepository canteenRepository;
    private final StudentRepository studentRepository;
    private final ReservationRepository reservationRepository;

    public CanteenService(CanteenRepository canteenRepository, StudentRepository studentRepository, ReservationRepository reservationRepository) {
        this.canteenRepository = canteenRepository;
        this.studentRepository = studentRepository;
        this.reservationRepository = reservationRepository;
    }

    public Canteen createCanteen(Long studentId, Canteen canteen){
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        if(!student.isAdmin()){
            throw new IllegalArgumentException("Only admin students can create canteen");
        }
        return canteenRepository.save(canteen);
    }

    public List<Canteen> getAllCanteen(){
        return canteenRepository.findAll();
    }

    public Canteen getOneCanteen(Long id){
        return canteenRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Canteen not found"));
    }

    public Canteen updateCanteen(Long studentId, Long canteenId, Canteen updateData){
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        if(!student.isAdmin()){
            throw new IllegalArgumentException("Only admin students can update canteens");
        }

        Canteen canteen = getOneCanteen(canteenId);

        if(updateData.getName() != null && !updateData.getName().isEmpty()){
            canteen.setName(updateData.getName());
        }
        if(updateData.getLocation() != null){
            canteen.setLocation(updateData.getLocation());
        }
        if(updateData.getCapacity()>0){
            canteen.setCapacity(updateData.getCapacity());
        }
        if(updateData.getWorkingHours() != null && !updateData.getWorkingHours().isEmpty()){
            canteen.setWorkingHours(updateData.getWorkingHours());
        }
        return canteenRepository.save(canteen);
    }

    public void delete(Long studentId, Long canteenId){
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        if(!student.isAdmin()){
            throw new IllegalArgumentException("Only admin students can delete canteens");
        }
        Canteen canteen = getOneCanteen(canteenId);
        canteenRepository.delete(canteen);
    }

    public List<Map<String,Object>> getStatusForAll(
            LocalDate startDate, LocalDate endDate, LocalTime startTime, LocalTime endTime, int duration){

        List<Canteen> canteens = canteenRepository.findAll();
        List<Map<String,Object>> result = new ArrayList<>();

        for(Canteen canteen : canteens){
            Map<String,Object> status = getStatusForOne(canteen,startDate,endDate,startTime,endTime,duration);
            result.add(status);
        }
        return result;
    }

    public Map<String, Object> getStatusForOne(
            Canteen canteen, LocalDate startDate, LocalDate endDate, LocalTime startTime, LocalTime endTime, int duration) {

        List<Map<String,Object>> slots = new ArrayList<>();

        LocalDate date = startDate;
        while(!date.isAfter(endDate)){
            LocalTime t = startTime;
            while(!t.isAfter(endTime.minusMinutes(duration))){
                if(isWithinWorkingHours(canteen,t,duration)){
                    long active = reservationRepository
                            .findByCanteenAndDateAndTime(canteen,date,t)
                            .stream()
                            .filter(r->r.getStatus().equals("Active"))
                            .count();
                    int remaining = canteen.getCapacity() - (int)active;

                    Map<String,Object> s = new HashMap<>();
                    s.put("date", date.toString());
                    s.put("meal", getMealName(canteen,t));
                    s.put("startTime", t.toString());
                    s.put("remainingCapacity", remaining);

                    slots.add(s);
                }
                t=t.plusMinutes(30);
            }
            date=date.plusDays(1);
        }
        Map<String,Object> response = new HashMap<>();
        response.put("canteenId",canteen.getId());
        response.put("slots",slots);

        return response;
    }

    private String getMealName(Canteen canteen, LocalTime time) {
        for(WorkingHours wh : canteen.getWorkingHours()){
            LocalTime fromTime = LocalTime.parse(wh.getFromTime());
            LocalTime toTime = LocalTime.parse(wh.getToTime());
            if(!time.isBefore(fromTime) && !time.isAfter(toTime.minusSeconds(1))){
                return wh.getMeal();
            }
        }
        return null;
    }

    private boolean isWithinWorkingHours(Canteen canteen, LocalTime time, int duration) {

        LocalTime end = time.plusMinutes(duration);
        return canteen.getWorkingHours().stream().anyMatch(slot -> {
            LocalTime slotStart = LocalTime.parse(slot.getFromTime());
            LocalTime slotEnd = LocalTime.parse(slot.getToTime());
            return !time.isBefore(slotStart) && !end.isAfter(slotEnd);
        });
    }

}
