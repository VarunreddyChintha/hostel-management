package com.example.hostel_management.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "room_allocations", indexes = {
        @Index(columnList = "room_id"), @Index(columnList = "student_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomAllocation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id")
    private Student student;

    @ManyToOne(optional = false)
    @JoinColumn(name = "room_id")
    private Room room;

    private Long allocatedBy; // employee id if available
    private LocalDateTime startDate = LocalDateTime.now();
    private LocalDateTime endDate;
    private Boolean active = true;
    private String note;
    private LocalDateTime createdAt = LocalDateTime.now();
}
