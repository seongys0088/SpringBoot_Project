package com.springboot.domain;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 게시글 댓글
@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class Comment {

	@Id
	@GeneratedValue
	private Long id;

	// 댓글이 달린 게시글(게시글 삭제 시 BoardService 에서 댓글을 먼저 삭제)
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "board_id", nullable = false)
	private Board board;

	// 작성자 ID·이름: 폼 값이 아니라 로그인 정보로 채움(Board 와 같은 길이)
	@Column(length = 20, nullable = false)
	private String writerid;

	@Column(length = 20, nullable = false)
	private String writer;

	@Column(length = 500, nullable = false)   // CommentFormDto 검사와 같은 길이
	private String content;

	@CreatedDate
	@Column(updatable = false)
	private LocalDateTime createdDate;

	@Builder
	public Comment(Board board, String writerid, String writer, String content) {
		this.board = board;
		this.writerid = writerid;
		this.writer = writer;
		this.content = content;
	}
}
