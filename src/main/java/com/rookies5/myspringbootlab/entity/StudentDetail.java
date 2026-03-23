package com.rookies5.myspringbootlab.entity;

import jakarta.persistence.*;
import lombok.*;

import java.awt.print.Book;
import java.time.LocalDate;

@Entity
@Table(name = "student_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String phoneNumber;

    @Column
    private String email;

    @Column
    private LocalDate dateOfBirth;

    // Student와 1:1 매핑, 지연 로딩, 외래 키 소유
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", unique = true)
    private Student student;
}