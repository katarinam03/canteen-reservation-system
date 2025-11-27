package com.example.canteen_system.service;

import com.example.canteen_system.model.Student;
import com.example.canteen_system.repository.StudentRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentService {
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student createStudent(Student student){
        if(studentRepository.existsByEmail(student.getEmail())){
            throw new IllegalArgumentException("Email already exists");
        }
        return studentRepository.save(student);
    }

    public Student getStudentById(Long id){
        return studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));
    }
}
