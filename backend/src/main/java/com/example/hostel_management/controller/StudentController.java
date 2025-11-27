package com.example.hostel_management.controller;

import com.example.hostel_management.entity.RoomAllocation;
import com.example.hostel_management.entity.Student;
import com.example.hostel_management.repository.StudentRepository;
import com.example.hostel_management.service.AllocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentRepository studentRepository;
    private final AllocationService allocationService;

    @GetMapping
    public List<Student> listStudents() {
        return studentRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudent(@PathVariable Long id) {
        return studentRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student) {
        // Ignore ID if provided - it will be auto-generated
        student.setId(null);
        Student saved = studentRepository.save(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @Valid @RequestBody Student updated) {
        return studentRepository.findById(id)
                .map(existing -> {
                    existing.setFirstName(updated.getFirstName());
                    existing.setLastName(updated.getLastName());
                    existing.setEmail(updated.getEmail());
                    existing.setRollNumber(updated.getRollNumber());
                    existing.setGender(updated.getGender());
                    return ResponseEntity.ok(studentRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        if (!studentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        studentRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/allocation")
    public ResponseEntity<RoomAllocation> getStudentAllocation(@PathVariable Long id) {
        RoomAllocation allocation = allocationService.getActiveAllocationForStudent(id);
        if (allocation == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(allocation);
    }
}

