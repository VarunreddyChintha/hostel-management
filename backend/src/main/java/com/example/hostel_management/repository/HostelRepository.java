package com.example.hostel_management.repository;


import com.example.hostel_management.entity.Hostel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HostelRepository extends JpaRepository<Hostel, Long> {}
