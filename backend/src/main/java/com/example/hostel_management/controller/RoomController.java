package com.example.hostel_management.controller;

import com.example.hostel_management.entity.Room;
import com.example.hostel_management.entity.RoomAllocation;
import com.example.hostel_management.repository.RoomAllocationRepository;
import com.example.hostel_management.repository.RoomRepository;
import com.example.hostel_management.service.AllocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomRepository roomRepository;
    private final RoomAllocationRepository allocationRepository;
    private final AllocationService allocationService;

    @GetMapping
    public List<Room> listRooms() {
        return roomRepository.findAll();
    }

    @GetMapping("/available")
    public List<Room> listAvailableRooms() {
        return roomRepository.findByStatusIgnoreCase("available");
    }

    @GetMapping("/{id}")
    public ResponseEntity<Room> getRoom(@PathVariable Long id) {
        return roomRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Room> createRoom(@Valid @RequestBody Room room) {
        room.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(roomRepository.save(room));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Room> updateRoom(@PathVariable Long id, @Valid @RequestBody Room updatedRoom) {
        return roomRepository.findById(id)
                .map(existing -> {
                    existing.setBlockName(updatedRoom.getBlockName());
                    existing.setFloor(updatedRoom.getFloor());
                    existing.setRoomNumber(updatedRoom.getRoomNumber());
                    existing.setCapacity(updatedRoom.getCapacity());
                    existing.setGender(updatedRoom.getGender());
                    existing.setStatus(updatedRoom.getStatus());
                    existing.setHostel(updatedRoom.getHostel());
                    return ResponseEntity.ok(roomRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {
        if (!roomRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        long activeAllocations = allocationRepository.countByRoomIdAndActive(id, true);
        if (activeAllocations > 0) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        roomRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{roomId}/allocations")
    public ResponseEntity<List<RoomAllocation>> getRoomAllocations(@PathVariable Long roomId) {
        List<RoomAllocation> allocations = allocationService.getRoomAllocations(roomId);
        return ResponseEntity.ok(allocations);
    }

    @PostMapping("/{roomId}/allocations")
    public ResponseEntity<RoomAllocation> allocate(@PathVariable Long roomId,
                                                   @RequestBody AllocationRequest request) {
        RoomAllocation allocation = allocationService.allocateRoom(
            request.studentId(), 
            roomId, 
            request.allocatedBy()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(allocation);
    }

    private record AllocationRequest(Long studentId, Long allocatedBy) {
    }

}
