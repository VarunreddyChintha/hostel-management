package com.example.hostel_management.service;



import com.example.hostel_management.entity.Room;
import com.example.hostel_management.entity.RoomAllocation;
import com.example.hostel_management.entity.Student;
import com.example.hostel_management.repository.RoomAllocationRepository;
import com.example.hostel_management.repository.RoomRepository;
import com.example.hostel_management.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AllocationService {

    private final RoomRepository roomRepo;
    private final RoomAllocationRepository allocRepo;
    private final StudentRepository studentRepo;

    @Transactional
    public RoomAllocation allocateRoom(Long studentId, Long roomId, Long allocatedBy) {
        Room room = roomRepo.findByIdForUpdate(roomId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found"));

        long occ = allocRepo.countByRoomIdAndActive(room.getId(), true);
        if (occ >= room.getCapacity()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Room is full. Current occupancy: " + occ + "/" + room.getCapacity());
        }

        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));

        // Validate gender matching: student gender must match room gender
        if (student.getGender() == null || student.getGender().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                "Student gender is not set. Please update student profile with gender information.");
        }
        
        if (room.getGender() == null || room.getGender().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                "Room gender is not set. Please update room configuration.");
        }

        String studentGender = student.getGender().trim().toLowerCase();
        String roomGender = room.getGender().trim().toLowerCase();
        
        // Check if genders match (case-insensitive)
        if (!studentGender.equals(roomGender)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                String.format("Gender mismatch: Cannot allocate %s student to %s room. " +
                    "Male students can only be allocated to male rooms, and female students to female rooms.",
                    studentGender, roomGender));
        }

        // Check if student already has an active allocation
        Optional<RoomAllocation> existingAlloc = allocRepo.findFirstByStudentIdAndActiveTrueOrderByStartDateDesc(studentId);
        if (existingAlloc.isPresent()) {
            // Deactivate existing allocation
            allocRepo.deactivateActiveAllocationByStudentId(studentId);
        }

        RoomAllocation alloc = new RoomAllocation();
        alloc.setStudent(student);
        alloc.setRoom(room);
        alloc.setAllocatedBy(allocatedBy);
        alloc.setActive(true);
        alloc.setStartDate(LocalDateTime.now());
        alloc.setEndDate(null);
        alloc.setCreatedAt(LocalDateTime.now());
        return allocRepo.save(alloc);
    }

    @Transactional(readOnly = true)
    public RoomAllocation getActiveAllocationForStudent(Long studentId) {
        return allocRepo.findFirstByStudentIdAndActiveTrueOrderByStartDateDesc(studentId)
                .orElse(null);
    }

    @Transactional
    public void releaseAllocation(Long allocationId, String note) {
        RoomAllocation allocation = allocRepo.findByIdAndActiveTrue(allocationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Active allocation not found"));
        allocation.setActive(false);
        allocation.setEndDate(LocalDateTime.now());
        if (note != null && !note.isBlank()) {
            allocation.setNote(note);
        }
        allocRepo.save(allocation);
    }

    @Transactional(readOnly = true)
    public List<RoomAllocation> getRoomAllocations(Long roomId) {
        return allocRepo.findByRoomIdAndActiveTrue(roomId);
    }

    @Transactional(readOnly = true)
    public List<RoomAllocation> getAllActiveAllocations() {
        return allocRepo.findByActiveTrueOrderByStartDateDesc();
    }
}

