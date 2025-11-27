package com.example.hostel_management.controller;

import com.example.hostel_management.entity.RoomAllocation;
import com.example.hostel_management.service.AllocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/allocations")
@RequiredArgsConstructor
public class AllocationController {

    private final AllocationService allocationService;

    @GetMapping
    public ResponseEntity<List<RoomAllocation>> getAllActiveAllocations() {
        List<RoomAllocation> allocations = allocationService.getAllActiveAllocations();
        return ResponseEntity.ok(allocations);
    }

    @PostMapping("/{allocationId}/release")
    public ResponseEntity<Void> releaseAllocation(@PathVariable Long allocationId,
                                                  @RequestBody(required = false) ReleaseRequest request) {
        allocationService.releaseAllocation(allocationId, request != null ? request.note() : null);
        return ResponseEntity.noContent().build();
    }

    private record ReleaseRequest(String note) {
    }
}

