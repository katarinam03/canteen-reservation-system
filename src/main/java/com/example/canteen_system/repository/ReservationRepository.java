package com.example.canteen_system.repository;

import com.example.canteen_system.model.Canteen;
import com.example.canteen_system.model.Reservation;
import com.example.canteen_system.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByStudentAndDate(Student student, LocalDate date);

    List<Reservation> findByCanteenAndDateAndTime(Canteen canteen, LocalDate date, LocalTime time);
}
