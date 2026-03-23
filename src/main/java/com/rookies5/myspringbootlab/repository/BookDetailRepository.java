package com.rookies5.myspringbootlab.repository;

import com.rookies5.myspringbootlab.entity.BookDetail;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookDetailRepository extends JpaRepository<BookDetail, Long> {

    // 특정 책의 상세 정보 조회 (Book ID로)
    Optional<BookDetail> findByBookId(Long bookId);

    // 상세 정보와 함께 책 정보를 로드 (fetch join)
    @EntityGraph(attributePaths = "book")
    Optional<BookDetail> findById(Long id);

    // 특정 출판사의 책 상세 정보 조회
    List<BookDetail> findByPublisher(String publisher);
}