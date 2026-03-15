package com.rookies5.myspringbootlab.repository;

import com.rookies5.myspringbootlab.entity.Book;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest // @SpringBootTest는 삭제합니다.
@ActiveProfiles("test") // application-test.properties를 사용
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE) // 실제 DB(MariaDB) 사용 설정
public class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Test
    @DisplayName("도서 등록 테스트 (testCreateBook)")
    void testCreateBook() {
        Book book = new Book();
        book.setTitle("스프링 부트 입문");
        book.setAuthor("홍길동");
        book.setIsbn("9788956746425");
        book.setPrice(30000);
        book.setPublishDate(LocalDate.of(2025, 5, 7));

        Book savedBook = bookRepository.save(book);

        assertThat(savedBook.getId()).isNotNull();
        assertThat(savedBook.getTitle()).isEqualTo("스프링 부트 입문");
    }

    @Test
    @DisplayName("ISBN으로 도서 조회 테스트 (testFindByIsbn)")
    void testFindByIsbn() {
        Book book = new Book();
        book.setTitle("JPA 프로그래밍");
        book.setAuthor("박둘리");
        book.setIsbn("9788956746432");
        book.setPrice(35000);
        book.setPublishDate(LocalDate.of(2025, 4, 30));
        bookRepository.save(book);

        Optional<Book> found = bookRepository.findByIsbn("9788956746432");

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("JPA 프로그래밍");
    }

    @Test
    @DisplayName("저자명으로 도서 목록 조회 테스트 (testFindByAuthor)")
    void testFindByAuthor() {
        Book b1 = new Book();
        b1.setTitle("스프링 부트 입문");
        b1.setAuthor("홍길동");
        b1.setIsbn("9788956746425");
        bookRepository.save(b1);

        List<Book> books = bookRepository.findByAuthor("홍길동");

        assertThat(books).isNotEmpty();
        assertThat(books.get(0).getAuthor()).isEqualTo("홍길동");
    }

    @Test
    @DisplayName("도서 정보 수정 테스트 (testUpdateBook)")
    void testUpdateBook() {
        Book book = new Book();
        book.setTitle("원래 제목");
        book.setIsbn("000-000");
        Book savedBook = bookRepository.save(book);

        savedBook.setTitle("수정된 제목");
        savedBook.setPrice(50000);
        Book updatedBook = bookRepository.save(savedBook);

        assertThat(updatedBook.getTitle()).isEqualTo("수정된 제목");
        assertThat(updatedBook.getPrice()).isEqualTo(50000);
    }

    @Test
    @DisplayName("도서 삭제 테스트 (testDeleteBook)")
    void testDeleteBook() {
        Book book = new Book();
        book.setTitle("삭제용 도서");
        book.setIsbn("999-999");
        Book savedBook = bookRepository.save(book);
        Long id = savedBook.getId();

        bookRepository.deleteById(id);

        Optional<Book> deleted = bookRepository.findById(id);
        assertThat(deleted).isEmpty();
    }
}