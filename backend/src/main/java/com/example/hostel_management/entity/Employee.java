package com.example.hostel_management.entity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "employees")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private Long employeeId;     // login ID

    private String firstName;
    private String lastName;

    @Column(unique = true)
    private String email;

    private String department = "estate";
    private String role = "ROLE_EMPLOYEE";

    @Column
    private String passwordHash;
}
