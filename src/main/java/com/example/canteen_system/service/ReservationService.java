package com.example.canteen_system.service;

import com.example.canteen_system.model.Canteen;
import com.example.canteen_system.model.Reservation;
import com.example.canteen_system.model.Student;
import com.example.canteen_system.repository.CanteenRepository;
import com.example.canteen_system.repository.ReservationRepository;
import com.example.canteen_system.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final CanteenRepository canteenRepository;
    private final StudentRepository studentRepository;

    public ReservationService(ReservationRepository reservationRepository, CanteenService canteenService, StudentService studentService, CanteenRepository canteenRepository, StudentRepository studentRepository) {
        this.reservationRepository = reservationRepository;
        this.canteenRepository = canteenRepository;
        this.studentRepository = studentRepository;
    }

    public Reservation createReservation(Long studentId, Long canteenId, LocalDate date, LocalTime time, int duration){

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));

        Canteen canteen = canteenRepository.findById(canteenId)
                .orElseThrow(() -> new IllegalArgumentException("Canteen not found"));

        if(date.isBefore(LocalDate.now())){
            throw new IllegalArgumentException("Date is in the past");
        }

        if(duration!=30 && duration!=60){
            throw new IllegalArgumentException("Invalid duration");
        }

        if(time.getMinute()!=0 && time.getMinute()!=30){
            throw new IllegalArgumentException("Invalid time");
        }

        if(!isWithinWorkingHours(canteen,time,duration)){
            throw new IllegalArgumentException("Time is outside meal hours");
        }

        validateStudentNoOverlap(student,date,time,duration);

        validateCanteenCapacity(canteen,date,time);

        Reservation reservation = new Reservation(student,canteen,date,time,duration, "Active");
        return reservationRepository.save(reservation);
    }

    private void validateCanteenCapacity(Canteen canteen, LocalDate date, LocalTime time) {

        List<Reservation> reservations = reservationRepository.findByCanteenAndDateAndTime(canteen,date,time);
        long active = reservations.stream()
                .filter(r -> r.getStatus().equals("Active"))
                .count();

        if(active >= canteen.getCapacity()){
            throw new IllegalArgumentException("Canteen is full");
        }
    }

    private void validateStudentNoOverlap(Student student, LocalDate date, LocalTime time, int duration) {

        List<Reservation> reservations = reservationRepository.findByStudentAndDate(student,date);
        LocalTime end = time.plusMinutes(duration);

        for(Reservation r : reservations){
            if(!r.getStatus().equals("Active")) continue;

            LocalTime rStart = r.getTime();
            LocalTime rEnd = rStart.plusMinutes(r.getDuration());

            boolean overlaps = time.isBefore(rEnd) && end.isAfter(rStart);

            if(overlaps){
                throw new IllegalArgumentException("Student already has reservation in this interval");
            }
        }
    }

    private boolean isWithinWorkingHours(Canteen canteen, LocalTime time, int duration) {

        LocalTime end = time.plusMinutes(duration);
        return canteen.getWorkingHours().stream().anyMatch(slot -> {
            LocalTime slotStart = LocalTime.parse(slot.getFromTime());
            LocalTime slotEnd = LocalTime.parse(slot.getToTime());
            return !time.isBefore(slotStart) && !end.isAfter(slotEnd);
        });
    }

    public Reservation cancelReservation(Long studentId, Long resId){
        Student s = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));

        Reservation res = reservationRepository.findById(resId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found"));

        res.setStatus("Cancelled");
        return reservationRepository.save(res);
    }
}
