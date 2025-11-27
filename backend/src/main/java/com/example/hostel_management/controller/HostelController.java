package com.example.hostel_management.controller;

import com.example.hostel_management.entity.Hostel;
import com.example.hostel_management.repository.HostelRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hostels")
@RequiredArgsConstructor
public class HostelController {

    private final HostelRepository hostelRepository;

    @GetMapping
    public List<Hostel> listHostels() {
        return hostelRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Hostel> getHostel(@PathVariable Long id) {
        return hostelRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Hostel> createHostel(@Valid @RequestBody Hostel hostel) {
        hostel.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(hostelRepository.save(hostel));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Hostel> updateHostel(@PathVariable Long id, @Valid @RequestBody Hostel updated) {
        return hostelRepository.findById(id)
                .map(existing -> {
                    existing.setName(updated.getName());
                    existing.setAddress(updated.getAddress());
                    existing.setTotalFloors(updated.getTotalFloors());
                    return ResponseEntity.ok(hostelRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHostel(@PathVariable Long id) {
        if (!hostelRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        hostelRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

