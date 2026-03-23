package com.rookies5.myspringbootlab.service;

import com.rookies5.myspringbootlab.controller.dto.BookDTO.*;
import com.rookies5.myspringbootlab.entity.Book;
import com.rookies5.myspringbootlab.entity.BookDetail;
import com.rookies5.myspringbootlab.repository.BookDetailRepository;
import com.rookies5.myspringbootlab.repository.BookRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final BookDetailRepository bookDetailRepository;

    // 1. 모든 책 조회
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<Response> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(Response::fromEntity)
                .collect(Collectors.toList());
    }

    // 2. ID로 책 조회
    @Transactional(Transactional.TxType.SUPPORTS)
    public Response getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found with id: " + id));
        return Response.fromEntity(book);
    }

    // 3. ISBN으로 책 조회
    @Transactional(Transactional.TxType.SUPPORTS)
    public Response getBookByIsbn(String isbn) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new IllegalArgumentException("Book not found with ISBN: " + isbn));
        return Response.fromEntity(book);
    }

    // 4. 저자명으로 책 검색
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<Response> getBooksByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author).stream()
                .map(Response::fromEntity)
                .collect(Collectors.toList());
    }

    // 5. 제목으로 책 검색
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<Response> getBooksByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title).stream()
                .map(Response::fromEntity)
                .collect(Collectors.toList());
    }

    // 6. 책 생성
    public Response createBook(Request request) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new IllegalArgumentException("ISBN already exists: " + request.getIsbn());
        }

        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .price(request.getPrice())
                .publishDate(request.getPublishDate())
                .build();

        // BookDetail 생성 및 연관 설정
        if (request.getDetailRequest() != null) {
            BookDetail detail = BookDetail.builder()
                    .description(request.getDetailRequest().getDescription())
                    .language(request.getDetailRequest().getLanguage())
                    .pageCount(request.getDetailRequest().getPageCount())
                    .publisher(request.getDetailRequest().getPublisher())
                    .coverImageUrl(request.getDetailRequest().getCoverImageUrl())
                    .edition(request.getDetailRequest().getEdition())
                    .book(book)
                    .build();
            book.setBookDetail(detail);
        }

        Book savedBook = bookRepository.save(book);
        return Response.fromEntity(savedBook);
    }

    // 7. 책 수정
    public Response updateBook(Long id, Request request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found with id: " + id));

        if (!book.getIsbn().equals(request.getIsbn()) && bookRepository.existsByIsbn(request.getIsbn())) {
            throw new IllegalArgumentException("ISBN already exists: " + request.getIsbn());
        }

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setPrice(request.getPrice());
        book.setPublishDate(request.getPublishDate());

        BookDetail detail = book.getBookDetail();

        if (request.getDetailRequest() != null) {
            if (detail == null) {
                detail = new BookDetail();
                detail.setBook(book);
                book.setBookDetail(detail);
            }
            BookDetailDTO detailReq = request.getDetailRequest();
            detail.setDescription(detailReq.getDescription());
            detail.setLanguage(detailReq.getLanguage());
//            detail.setDescription(request.getDetailRequest().getDescription());
//            detail.setLanguage(request.getDetailRequest().getLanguage());
            detail.setPageCount(request.getDetailRequest().getPageCount());
            detail.setPublisher(request.getDetailRequest().getPublisher());
            detail.setCoverImageUrl(request.getDetailRequest().getCoverImageUrl());
            detail.setEdition(request.getDetailRequest().getEdition());
        } else if (detail != null) {
            // 요청에 상세정보가 없으면 기존 상세정보 삭제 처리(필요 시)
            book.setBookDetail(null);
            bookDetailRepository.delete(detail);
        }

        Book updatedBook = bookRepository.save(book);
        return Response.fromEntity(updatedBook);
    }

    // 8. 책 삭제
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found with id: " + id));
        bookRepository.delete(book);
    }

    public Response patchBook(Long id, PatchRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found with id: " + id));

        if (request.getIsbn() != null && !book.getIsbn().equals(request.getIsbn())) {
            if (bookRepository.existsByIsbn(request.getIsbn())) {
                throw new IllegalArgumentException("ISBN already exists: " + request.getIsbn());
            }
            book.setIsbn(request.getIsbn());
        }

        if (request.getTitle() != null) book.setTitle(request.getTitle());
        if (request.getAuthor() != null) book.setAuthor(request.getAuthor());
        if (request.getPrice() != null) book.setPrice(request.getPrice());
        if (request.getPublishDate() != null) book.setPublishDate(request.getPublishDate());

        if (request.getDetailRequest() != null) {
            updateBookDetailFields(book, request.getDetailRequest());
        }

        return Response.fromEntity(book);
    }

    // PATCH /api/books/{id}/detail : 상세 정보만 부분 수정
    public Response patchBookDetail(Long id, BookDetailPatchRequest detailRequest) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + id));

        updateBookDetailFields(book, detailRequest);
        return Response.fromEntity(book);
    }

    // BookDetail 필드 업데이트 공통 로직
    private void updateBookDetailFields(Book book, BookDetailPatchRequest dReq) {
        BookDetail detail = book.getBookDetail();
        if (detail == null) {
            detail = new BookDetail();
            detail.setBook(book);
            book.setBookDetail(detail);
        }

        if (dReq.getDescription() != null) detail.setDescription(dReq.getDescription());
        if (dReq.getLanguage() != null) detail.setLanguage(dReq.getLanguage());
        if (dReq.getPageCount() != null) detail.setPageCount(dReq.getPageCount());
        if (dReq.getPublisher() != null) detail.setPublisher(dReq.getPublisher());
        if (dReq.getCoverImageUrl() != null) detail.setCoverImageUrl(dReq.getCoverImageUrl());
        if (dReq.getEdition() != null) detail.setEdition(dReq.getEdition());
    }
}