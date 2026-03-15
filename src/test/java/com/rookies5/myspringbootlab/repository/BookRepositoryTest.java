package com.rookies5.myspringbootlab.repository;

import com.rookies5.myspringbootlab.entity.Book;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Test
    @DisplayName("도서 등록 테스트")
    void testCreateBook() {
        Book book = new Book(null, "테스트 도서", "홍길동", "ISBN-123", 15000, LocalDate.now());
        Book savedBook = bookRepository.save(book);

        assertThat(savedBook.getId()).isNotNull();
        assertThat(savedBook.getTitle()).isEqualTo("테스트 도서");
    }

    @Test
    @DisplayName("ISBN으로 도서 조회 테스트")
    void testFindByIsbn() {
        bookRepository.save(new Book(null, "Java 기초", "이순신", "ISBN-100", 20000, LocalDate.now()));

        Optional<Book> found = bookRepository.findByIsbn("ISBN-100");

        assertThat(found).isPresent();
        assertThat(found.get().getAuthor()).isEqualTo("이순신");
    }

    @Test
    @DisplayName("저자명으로 도서 목록 조회 테스트")
    void testFindByAuthor() {
        bookRepository.save(new Book(null, "Spring A", "김철수", "ISBN-A", 10000, LocalDate.now()));
        bookRepository.save(new Book(null, "Spring B", "김철수", "ISBN-B", 12000, LocalDate.now()));

        List<Book> books = bookRepository.findByAuthor("김철수");

        assertThat(books).hasSize(2);
    }

    @Test
    @DisplayName("도서 정보 수정 테스트")
    void testUpdateBook() {
        Book book = bookRepository.save(new Book(null, "Original", "Author", "ISBN-X", 5000, LocalDate.now()));

        book.setTitle("Updated Title");
        book.setPrice(9900);
        Book updatedBook = bookRepository.save(book);

        assertThat(updatedBook.getTitle()).isEqualTo("Updated Title");
        assertThat(updatedBook.getPrice()).isEqualTo(9900);
    }

    @Test
    @DisplayName("도서 삭제 테스트")
    void testDeleteBook() {
        Book book = bookRepository.save(new Book(null, "Delete Me", "Author", "ISBN-D", 0, LocalDate.now()));
        Long id = book.getId();

        bookRepository.deleteById(id);

        assertThat(bookRepository.findById(id)).isEmpty();
    }
}