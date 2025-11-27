package com.example.hostel_management.controller;

import com.example.hostel_management.dto.RoomWithVacancy;
import com.example.hostel_management.entity.Room;
import com.example.hostel_management.entity.RoomAllocation;
import com.example.hostel_management.entity.Student;
import com.example.hostel_management.repository.RoomAllocationRepository;
import com.example.hostel_management.repository.RoomRepository;
import com.example.hostel_management.repository.StudentRepository;
import com.example.hostel_management.service.AllocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/student-allocation")
@RequiredArgsConstructor
public class StudentAllocationController {

    private final StudentRepository studentRepository;
    private final RoomAllocationRepository allocationRepository;
    private final RoomRepository roomRepository;
    private final AllocationService allocationService;

    @GetMapping("/unallocated-students")
    public ResponseEntity<List<Student>> getUnallocatedStudents() {
        // Get all students
        List<Student> allStudents = studentRepository.findAll();
        
        // Get all student IDs that have active allocations
        List<Long> allocatedStudentIds = allocationRepository.findByActiveTrueOrderByStartDateDesc()
                .stream()
                .map(alloc -> alloc.getStudent().getId())
                .distinct()
                .collect(Collectors.toList());
        
        // Filter students without active allocations
        List<Student> unallocatedStudents = allStudents.stream()
                .filter(student -> !allocatedStudentIds.contains(student.getId()))
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(unallocatedStudents);
    }

    @GetMapping("/students/{studentId}/available-rooms")
    public ResponseEntity<List<RoomWithVacancy>> getAvailableRoomsForStudent(@PathVariable Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        
        if (student.getGender() == null || student.getGender().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                "Student gender is not set. Please update student profile with gender information.");
        }

        String studentGender = student.getGender().trim().toLowerCase();
        
        // Get all rooms matching student's gender
        List<Room> genderMatchedRooms = roomRepository.findAll().stream()
                .filter(room -> room.getGender() != null && 
                               room.getGender().trim().toLowerCase().equals(studentGender))
                .collect(Collectors.toList());
        
        // Filter rooms that are not full and calculate vacancy
        List<RoomWithVacancy> availableRooms = genderMatchedRooms.stream()
                .map(room -> {
                    long occupancy = allocationRepository.countByRoomIdAndActive(room.getId(), true);
                    long capacity = room.getCapacity();
                    long vacancy = capacity - occupancy;
                    return new RoomWithVacancy(room, vacancy, occupancy, capacity);
                })
                .filter(roomWithVacancy -> roomWithVacancy.getVacancy() > 0)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(availableRooms);
    }

    @PostMapping("/students/{studentId}/allocate")
    public ResponseEntity<RoomAllocation> allocateRoomToStudent(
            @PathVariable Long studentId,
            @RequestParam Long roomId,
            @RequestParam(required = false) Long allocatedBy) {
        RoomAllocation allocation = allocationService.allocateRoom(studentId, roomId, allocatedBy);
        return ResponseEntity.status(HttpStatus.CREATED).body(allocation);
    }
}

