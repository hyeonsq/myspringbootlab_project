package com.rookies5.myspringbootlab.controller;

import com.rookies5.myspringbootlab.entity.Book;
import com.rookies5.myspringbootlab.exception.BusinessException;
import com.rookies5.myspringbootlab.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/books")
public class BookRestController {

    private final BookRepository bookRepository;

    // 1. 새 도서 등록 (POST /api/books)
    @PostMapping
    public Book createBook(@RequestBody Book book) {
        return bookRepository.save(book);
    }

    // 2. 모든 도서 조회 (GET /api/books)
    @GetMapping
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    // 3. ID로 특정 도서 조회 (GET /api/books/{id})
    @GetMapping("/{id}")
    public ResponseEntity<Book> getUserById(@PathVariable Long id) {
        return bookRepository.findById(id)
                .map(book -> ResponseEntity.ok(book))
                .orElse(ResponseEntity.notFound().build()); // 404 처리
    }

    // 4. ISBN으로 도서 조회 (GET /api/books/isbn/{isbn}/)
    @GetMapping("/isbn/{isbn}/")
    public Book getUserByIsbn(@PathVariable String isbn) {
        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BusinessException("ISBN에 해당하는 도서가 없습니다: " + isbn, HttpStatus.NOT_FOUND));
    }

    // 5. 도서 정보 수정 (PUT /api/books/{id})
    @PutMapping("/{id}")
    public ResponseEntity<Book> updateBook(@PathVariable Long id, @RequestBody Book bookDetail) {
        return bookRepository.findById(id)
                .map(book -> {
                    book.setTitle(bookDetail.getTitle());
                    book.setAuthor(bookDetail.getAuthor());
                    book.setIsbn(bookDetail.getIsbn());
                    book.setPrice(bookDetail.getPrice());
                    book.setPublishDate(bookDetail.getPublishDate());
                    return ResponseEntity.ok(bookRepository.save(book));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 6. 도서 삭제 (DELETE /api/books/{id})
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBook(@PathVariable Long id) {
        return bookRepository.findById(id)
                .map(book -> {
                    bookRepository.delete(book);
                    return ResponseEntity.ok("ID = " + id + " 도서가 삭제되었습니다.");
                })
                .orElseThrow(() -> new BusinessException("삭제할 도서가 존재하지 않습니다. ID: " + id, HttpStatus.NOT_FOUND));
    }
}