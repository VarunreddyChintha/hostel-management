package com.example.hostel_management.repository;



import com.example.hostel_management.entity.RoomAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RoomAllocationRepository extends JpaRepository<RoomAllocation, Long> {

    long countByRoomIdAndActive(Long roomId, Boolean active);

    List<RoomAllocation> findByRoomIdAndActiveTrue(Long roomId);

    List<RoomAllocation> findByActiveTrueOrderByStartDateDesc();

    Optional<RoomAllocation> findFirstByStudentIdAndActiveTrueOrderByStartDateDesc(Long studentId);

    Optional<RoomAllocation> findByIdAndActiveTrue(Long id);

    @Modifying
    @Query("update RoomAllocation ra set ra.active = false, ra.endDate = current_timestamp where ra.student.id = ?1 and ra.active = true")
    int deactivateActiveAllocationByStudentId(Long studentId);
}
