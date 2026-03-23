package com.rookies5.myspringbootlab.repository;

import com.rookies5.myspringbootlab.entity.Book;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    // ID로 책 조회 (BookDetail도 함께 로드)
    @EntityGraph(attributePaths = "bookDetail")
    Optional<Book> findById(Long id);

    // ISBN으로 책 조회 (BookDetail도 함께 로드)
    @EntityGraph(attributePaths = "bookDetail")
    Optional<Book> findByIsbn(String isbn);

    // 저자명으로 책 검색 (대소문자 구분 없이 포함 검색)
    List<Book> findByAuthorContainingIgnoreCase(String author);

    // 제목으로 책 검색 (대소문자 구분 없이 포함 검색)
    List<Book> findByTitleContainingIgnoreCase(String title);

    // ISBN 중복 확인
    boolean existsByIsbn(String isbn);
}