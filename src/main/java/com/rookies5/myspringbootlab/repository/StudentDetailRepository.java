package com.rookies5.myspringbootlab.repository;

import com.rookies5.myspringbootlab.entity.StudentDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentDetailRepository extends JpaRepository<StudentDetail, Long> {

    Optional<StudentDetail> findByStudentId(Long studentId); // 특정 학생의 Detail 조회

    @Query("SELECT sd FROM StudentDetail sd JOIN FETCH sd.student WHERE sd.id = :id")
    Optional<StudentDetail> findByIdWithStudent(@Param("id") Long id); // Student 즉시 로딩

    boolean existsByPhoneNumber(String phoneNumber); // 중복 체크
    boolean existsByEmail(String email); // 중복 체크
}