package com.springboot.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.springboot.domain.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {

	// 게시글의 댓글(오래된 순)
	List<Comment> findByBoardIdOrderByIdAsc(Long boardId);

	// 게시글 삭제 전에 그 글의 댓글을 한 번에 삭제
	@Modifying
	@Query("DELETE FROM Comment c WHERE c.board.id = :boardId")
	void deleteByBoardId(@Param("boardId") Long boardId);

	// 목록 화면용: 여러 게시글의 댓글 수를 한 번의 쿼리로 [게시글ID, 댓글 수]
	@Query("SELECT c.board.id, COUNT(c) FROM Comment c WHERE c.board.id IN :boardIds GROUP BY c.board.id")
	List<Object[]> countByBoardIds(@Param("boardIds") Collection<Long> boardIds);
}
