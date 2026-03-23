package com.rookies5.myspringbootlab.controller.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.time.LocalDate;
import com.rookies5.myspringbootlab.entity.Student;

public class StudentDTO {

    // =========================
    // Request DTO (학생 생성/수정용)
    // =========================
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {
        @NotBlank(message = "Student name is required")
        @Size(max = 100, message = "Student name cannot exceed 100 characters")
        private String name;

        @NotBlank(message = "Student number is required")
        @Size(max = 20, message = "Student number cannot exceed 20 characters")
        private String studentNumber;

        @Valid
        private StudentDetailDTO detailRequest; // 중첩 DTO
    }

    // =========================
    // 중첩 Request DTO (학생 상세 정보)
    // =========================
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StudentDetailDTO {
        @NotBlank(message = "Address is required")
        @Size(max = 200, message = "Address cannot exceed 200 characters")
        private String address;

        @NotBlank(message = "Phone number is required")
        @Size(max = 20, message = "Phone number cannot exceed 20 characters")
        private String phoneNumber;

        @Size(max = 100, message = "Email cannot exceed 100 characters")
        private String email;

        private LocalDate dateOfBirth;
    }

    // =========================
    // Response DTO (API 응답용)
    // =========================
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private String name;
        private String studentNumber;
        private StudentDetailResponse detail;

        // 엔티티 → Response DTO 변환
        public static Response fromEntity(Student student) {
            StudentDetailResponse detailResponse = student.getStudentDetail() != null
                    ? StudentDetailResponse.builder()
                    .id(student.getStudentDetail().getId())
                    .address(student.getStudentDetail().getAddress())
                    .phoneNumber(student.getStudentDetail().getPhoneNumber())
                    .email(student.getStudentDetail().getEmail())
                    .dateOfBirth(student.getStudentDetail().getDateOfBirth())
                    .build()
                    : null;

            return Response.builder()
                    .id(student.getId())
                    .name(student.getName())
                    .studentNumber(student.getStudentNumber())
                    .detail(detailResponse)
                    .build();
        }
    }

    // =========================
    // 중첩 Response DTO (상세 정보)
    // =========================
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StudentDetailResponse {
        private Long id;
        private String address;
        private String phoneNumber;
        private String email;
        private LocalDate dateOfBirth;
    }
}