package com.example.canteen_system.controller;

import com.example.canteen_system.model.Canteen;
import com.example.canteen_system.service.CanteenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/canteens")
public class CanteenController {

    private final CanteenService canteenService;

    public CanteenController(CanteenService canteenService) {
        this.canteenService = canteenService;
    }

    @PostMapping
    public ResponseEntity<?> createCanteen(@RequestHeader("studentId") Long studentId, @RequestBody Canteen canteen){
        try{
            Canteen newCanteen = canteenService.createCanteen(studentId,canteen);
            return new ResponseEntity<>(newCanteen, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping
    public ResponseEntity<List<Canteen>> gelAllCanteen(){
        return new ResponseEntity<>(canteenService.getAllCanteen(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCanteen(@PathVariable Long id){
        try {
            return new ResponseEntity<>(canteenService.getOneCanteen(id), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCanteen(
            @RequestHeader("studentId") Long studentId, @PathVariable Long id, @RequestBody Canteen canteen
    ){
        try {
            Canteen updatedCanteen = canteenService.updateCanteen(studentId,id,canteen);
            return new ResponseEntity<>(updatedCanteen,HttpStatus.OK);
        } catch (IllegalArgumentException e){
            if(e.getMessage().contains("not found")){
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCanteen(@RequestHeader("studentId") Long studentId, @PathVariable Long id){
        try {
            canteenService.delete(studentId,id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IllegalArgumentException e){
            if(e.getMessage().contains("not found")){
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/status")
    public ResponseEntity<?>getStatusAll(
            @RequestParam String startDate, @RequestParam String endDate, @RequestParam String startTime, @RequestParam String endTime, @RequestParam int duration){
        try {
            LocalDate sd = LocalDate.parse(startDate);
            LocalDate ed = LocalDate.parse(endDate);
            LocalTime st = LocalTime.parse(startTime);
            LocalTime et = LocalTime.parse(endTime);

            List<Map<String,Object>> res = canteenService.getStatusForAll(sd,ed,st,et,duration);

            return new ResponseEntity<>(res,HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<?>getStatusOne(@PathVariable Long id,
            @RequestParam String startDate, @RequestParam String endDate, @RequestParam String startTime, @RequestParam String endTime, @RequestParam int duration){
        try {
            Canteen canteen = canteenService.getOneCanteen(id);

            LocalDate sd = LocalDate.parse(startDate);
            LocalDate ed = LocalDate.parse(endDate);
            LocalTime st = LocalTime.parse(startTime);
            LocalTime et = LocalTime.parse(endTime);

            Map<String,Object> res = canteenService.getStatusForOne(canteen,sd,ed,st,et,duration);

            return new ResponseEntity<>(res,HttpStatus.OK);
        }catch (IllegalArgumentException e){
            if(e.getMessage().contains("not found")){
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }
}
