package com.example.hostel_management.config;

import com.example.hostel_management.entity.*;
import com.example.hostel_management.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

// Disabled - data will be added via API
// @Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final HostelRepository hostelRepository;
    private final RoomRepository roomRepository;
    private final StudentRepository studentRepository;
    private final EmployeeRepository employeeRepository;
    private final RoomAllocationRepository allocationRepository;

    @Override
    @Transactional
    public void run(String... args) {
        try {
            // Skip if ANY data already exists to avoid conflicts
            if (hostelRepository.count() > 0 || roomRepository.count() > 0 || 
                studentRepository.count() > 0 || employeeRepository.count() > 0) {
                System.out.println("Database already has data. Skipping initialization.");
                System.out.println("Current counts - Hostels: " + hostelRepository.count() + 
                                 ", Rooms: " + roomRepository.count() + 
                                 ", Students: " + studentRepository.count() + 
                                 ", Employees: " + employeeRepository.count());
                return;
            }

            System.out.println("Initializing database with dummy data...");

        // Create Hostels (only if none exist)
        List<Hostel> hostels;
        if (hostelRepository.count() == 0) {
            Hostel boysHostel = new Hostel(null, "Boys Hostel A", "123 University Road", 5);
            Hostel girlsHostel = new Hostel(null, "Girls Hostel B", "456 Campus Avenue", 4);
            hostels = hostelRepository.saveAll(Arrays.asList(boysHostel, girlsHostel));
            System.out.println("Created " + hostels.size() + " hostels");
        } else {
            hostels = hostelRepository.findAll();
            System.out.println("Hostels already exist. Using " + hostels.size() + " existing hostels.");
        }

        // Create Rooms (only if none exist)
        List<Room> rooms;
        if (roomRepository.count() == 0) {
            List<Room> roomsToCreate = Arrays.asList(
                // Boys Hostel Rooms
                createRoom(hostels.get(0), "Block A", 1, "101", 2, "male", "available"),
                createRoom(hostels.get(0), "Block A", 1, "102", 2, "male", "available"),
                createRoom(hostels.get(0), "Block A", 1, "103", 3, "male", "available"),
                createRoom(hostels.get(0), "Block A", 2, "201", 2, "male", "available"),
                createRoom(hostels.get(0), "Block A", 2, "202", 2, "male", "occupied"),
                createRoom(hostels.get(0), "Block B", 1, "101", 2, "male", "available"),
                createRoom(hostels.get(0), "Block B", 1, "102", 3, "male", "available"),
                
                // Girls Hostel Rooms
                createRoom(hostels.get(1), "Block C", 1, "101", 2, "female", "available"),
                createRoom(hostels.get(1), "Block C", 1, "102", 2, "female", "available"),
                createRoom(hostels.get(1), "Block C", 2, "201", 3, "female", "available"),
                createRoom(hostels.get(1), "Block C", 2, "202", 2, "female", "occupied")
            );
            rooms = roomRepository.saveAll(roomsToCreate);
            System.out.println("Created " + rooms.size() + " rooms");
        } else {
            rooms = roomRepository.findAll();
            System.out.println("Rooms already exist. Using " + rooms.size() + " existing rooms.");
        }

        // Create Students (only if none exist)
        List<Student> students;
        if (studentRepository.count() == 0) {
            List<Student> studentsToCreate = Arrays.asList(
                createStudent(1L, "STU001", "John", "Doe", "john.doe@university.edu"),
                createStudent(2L, "STU002", "Jane", "Smith", "jane.smith@university.edu"),
                createStudent(3L, "STU003", "Bob", "Johnson", "bob.johnson@university.edu"),
                createStudent(4L, "STU004", "Alice", "Williams", "alice.williams@university.edu"),
                createStudent(5L, "STU005", "Charlie", "Brown", "charlie.brown@university.edu"),
                createStudent(6L, "STU006", "Diana", "Davis", "diana.davis@university.edu"),
                createStudent(7L, "STU007", "Eve", "Miller", "eve.miller@university.edu"),
                createStudent(8L, "STU008", "Frank", "Wilson", "frank.wilson@university.edu")
            );
            students = studentRepository.saveAll(studentsToCreate);
            System.out.println("Created " + students.size() + " students");
        } else {
            students = studentRepository.findAll();
            System.out.println("Students already exist. Using " + students.size() + " existing students.");
        }

        // Create Employees (only if none exist)
        List<Employee> employees;
        if (employeeRepository.count() == 0) {
            List<Employee> employeesToCreate = Arrays.asList(
                createEmployee(1L, "EMP001", "Admin", "User", "admin@hostel.edu", "administration", "ROLE_ADMIN"),
                createEmployee(2L, "EMP002", "Manager", "Staff", "manager@hostel.edu", "estate", "ROLE_EMPLOYEE")
            );
            employees = employeeRepository.saveAll(employeesToCreate);
            System.out.println("Created " + employees.size() + " employees");
        } else {
            employees = employeeRepository.findAll();
            System.out.println("Employees already exist. Using " + employees.size() + " existing employees.");
        }

        // Create Room Allocations (only if none exist and we have enough data)
        if (allocationRepository.count() == 0 && students.size() >= 3 && rooms.size() >= 11 && employees.size() >= 1) {
            List<RoomAllocation> allocations = Arrays.asList(
                createAllocation(students.get(0), rooms.get(4), employees.get(0).getId(), true), // John in room 202
                createAllocation(students.get(1), rooms.get(10), employees.get(0).getId(), true), // Jane in room 202 (girls)
                createAllocation(students.get(2), rooms.get(4), employees.get(0).getId(), true)  // Bob in same room 202 (shared)
            );
            allocationRepository.saveAll(allocations);
            System.out.println("Created " + allocations.size() + " room allocations");
        } else {
            System.out.println("Allocations already exist or insufficient data. Skipping allocation creation.");
        }

            System.out.println("Database initialization completed successfully!");
            System.out.println("\nSample data summary:");
            System.out.println("- Hostels: " + hostelRepository.count());
            System.out.println("- Rooms: " + roomRepository.count());
            System.out.println("- Students: " + studentRepository.count());
            System.out.println("- Employees: " + employeeRepository.count());
            System.out.println("- Allocations: " + allocationRepository.count());
        } catch (Exception e) {
            System.err.println("Error during database initialization: " + e.getMessage());
            System.err.println("Application will continue with existing data.");
            e.printStackTrace();
        }
    }

    private Room createRoom(Hostel hostel, String blockName, Integer floor, String roomNumber, 
                           Integer capacity, String gender, String status) {
        Room room = new Room();
        room.setHostel(hostel);
        room.setBlockName(blockName);
        room.setFloor(floor);
        room.setRoomNumber(roomNumber);
        room.setCapacity(capacity);
        room.setGender(gender);
        room.setStatus(status);
        return room;
    }

    private Student createStudent(Long id, String rollNumber, String firstName, 
                                 String lastName, String email) {
        Student student = new Student();
        student.setId(id);
        student.setRollNumber(rollNumber);
        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setEmail(email);
        return student;
    }

    private Employee createEmployee(Long employeeId, String empIdStr, String firstName, 
                                   String lastName, String email, String department, String role) {
        Employee employee = new Employee();
        employee.setEmployeeId(employeeId);
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setEmail(email);
        employee.setDepartment(department);
        employee.setRole(role);
        return employee;
    }

    private RoomAllocation createAllocation(Student student, Room room, Long allocatedBy, Boolean active) {
        RoomAllocation allocation = new RoomAllocation();
        allocation.setStudent(student);
        allocation.setRoom(room);
        allocation.setAllocatedBy(allocatedBy);
        allocation.setActive(active);
        allocation.setStartDate(LocalDateTime.now().minusDays(30));
        allocation.setCreatedAt(LocalDateTime.now().minusDays(30));
        return allocation;
    }
}

