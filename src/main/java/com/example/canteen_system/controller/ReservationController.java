package com.example.canteen_system.controller;

import com.example.canteen_system.model.Reservation;
import com.example.canteen_system.service.ReservationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<?> createReservation(@RequestBody Map<String, String> body){
        try{
            Long studentId = Long.parseLong(body.get("studentId"));
            Long canteenId = Long.parseLong(body.get("canteenId"));

            LocalDate date = LocalDate.parse(body.get("date"));
            LocalTime time = LocalTime.parse(body.get("time"));
            int duration = Integer.parseInt(body.get("duration"));

            Reservation createdRes = reservationService.createReservation(studentId,canteenId,date,time,duration);

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");

            Map<String, Object> response = new HashMap<>();
            response.put("id", createdRes.getId());
            response.put("status",createdRes.getStatus());
            response.put("studentId", createdRes.getStudent().getId());
            response.put("canteenId", createdRes.getCanteen().getId());
            response.put("date", createdRes.getDate());
            response.put("time",createdRes.getTime().format(fmt));
            response.put("duration", createdRes.getDuration());

            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelReservation(@RequestHeader("studentId") Long studentId, @PathVariable Long id){
        try {
            Reservation res = reservationService.cancelReservation(studentId,id);

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");

            Map<String, Object> response = new HashMap<>();
            response.put("id",res.getId());
            response.put("status", res.getStatus());
            response.put("studentId", res.getStudent().getId());
            response.put("canteenId", res.getCanteen().getId());
            response.put("date", res.getDate());
            response.put("time",res.getTime().format(fmt));
            response.put("duration", res.getDuration());

            return new ResponseEntity<>(response,HttpStatus.OK);
        } catch (IllegalArgumentException e){
            if(e.getMessage().contains("not found")){
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }
}
