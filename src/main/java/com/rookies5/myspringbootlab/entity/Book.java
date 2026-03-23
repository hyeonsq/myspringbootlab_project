package com.rookies5.myspringbootlab.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "books")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Column(nullable = false, unique = true)
    private String isbn;

    private Integer price;

    private LocalDate publishDate;

    // 관계의 주인이 아님을 mappedBy로 명시, Cascade를 통해 함께 저장/삭제
    @OneToOne(mappedBy = "book", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude // 무한 참조 방지
    private BookDetail bookDetail;

    // 편의 메서드: 양방향 관계 설정
    public void setBookDetail(BookDetail detail) {
        this.bookDetail = detail;
        if (detail != null && detail.getBook() != this) {
            detail.setBook(this);
        }
    }
}