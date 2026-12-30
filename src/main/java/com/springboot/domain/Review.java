package com.springboot.domain;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 도서 리뷰(별점 1~5 + 내용). 회원 한 명은 도서 한 권에 리뷰 하나만
// 도서는 JdbcTemplate 으로 관리하는 book 테이블이라 연관관계 대신 도서ID 문자열로 연결
// (도서를 삭제하면 BookRepositoryImpl.setDeleteBook 에서 리뷰도 삭제)
@Getter
@Entity
@Table(name = "review",
       uniqueConstraints = @UniqueConstraint(columnNames = {"book_id", "writerid"}),
       indexes = @Index(columnList = "book_id"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class Review {

	@Id
	@GeneratedValue
	private Long id;

	@Column(name = "book_id", length = 10, nullable = false)   // book.b_bookId 와 같은 길이
	private String bookId;

	// 작성자 ID·이름: 폼 값이 아니라 로그인 정보로 채움(게시판·댓글과 같은 길이)
	@Column(length = 20, nullable = false)
	private String writerid;

	@Column(length = 20, nullable = false)
	private String writer;

	@Column(nullable = false)
	private int rating;   // 별점 1~5

	@Column(length = 500, nullable = false)   // ReviewFormDto 검사와 같은 길이
	private String content;

	@CreatedDate
	@Column(updatable = false)
	private LocalDateTime createdDate;

	@Builder
	public Review(String bookId, String writerid, String writer, int rating, String content) {
		this.bookId = bookId;
		this.writerid = writerid;
		this.writer = writer;
		this.rating = rating;
		this.content = content;
	}
}
