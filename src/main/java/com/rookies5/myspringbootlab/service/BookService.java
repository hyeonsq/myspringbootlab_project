package com.rookies5.myspringbootlab.service;

import com.rookies5.myspringbootlab.controller.dto.BookDTO.*;
import com.rookies5.myspringbootlab.entity.Book;
import com.rookies5.myspringbootlab.exception.BusinessException;
import com.rookies5.myspringbootlab.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;

    // 1. 도서 등록
    @Transactional
    public BookResponse createBook(BookCreateRequest request) {
        Book book = request.toEntity();
        Book savedBook = bookRepository.save(book);
        return BookResponse.from(savedBook);
    }

    // 2. 전체 도서 조회
    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(BookResponse::from)
                .toList();
    }

    // 3. ID로 도서 조회
    public BookResponse getBookById(Long id) {
        return bookRepository.findById(id)
                .map(BookResponse::from)
                .orElseThrow(() -> new BusinessException("해당 ID의 도서가 없습니다: " + id, HttpStatus.NOT_FOUND));
    }

    // 4. ISBN으로 도서 조회
    public BookResponse getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .map(BookResponse::from)
                .orElseThrow(() -> new BusinessException("ISBN에 해당하는 도서가 없습니다: " + isbn, HttpStatus.NOT_FOUND));
    }

    // 5. 저자명으로 도서 목록 조회
    public List<BookResponse> getBooksByAuthor(String author) {
        List<Book> books = bookRepository.findByAuthor(author);
        return books.stream()
                .map(BookResponse::from)
                .toList();
    }

    // 6. 도서 정보 수정
    @Transactional
    public BookResponse updateBook(Long id, BookUpdateRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException("수정할 도서가 존재하지 않습니다. ID: " + id, HttpStatus.NOT_FOUND));

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setPrice(request.getPrice());
        book.setPublishDate(request.getPublishDate());

        return BookResponse.from(book);
    }

    // 7. 도서 삭제
    @Transactional
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException("삭제할 도서가 존재하지 않습니다. ID: " + id, HttpStatus.NOT_FOUND));

        bookRepository.delete(book);
    }
}