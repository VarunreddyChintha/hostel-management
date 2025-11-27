package com.example.hostel_management.dto;

import com.example.hostel_management.entity.Room;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomWithVacancy {
    private Room room;
    private Long vacancy; // Number of available spots
    private Long occupancy; // Current number of students
    private Long capacity; // Total capacity
}

