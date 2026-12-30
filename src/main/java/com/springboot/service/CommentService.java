package com.springboot.service;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.springboot.domain.Board;
import com.springboot.domain.Comment;
import com.springboot.repository.CommentRepository;

import jakarta.transaction.Transactional;

@Service
public class CommentService {

	@Autowired
	private CommentRepository commentRepository;

	@Autowired
	private BoardService boardService;

	public List<Comment> getComments(Long boardId) {
		return commentRepository.findByBoardIdOrderByIdAsc(boardId);
	}

	public Comment getCommentById(Long id) {
		return commentRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("error.comment.notFound"));
	}

	// 댓글 등록: 없는 게시글이면 NoSuchElementException(공통 오류 처리에서 404)
	@Transactional
	public Comment addComment(Long boardId, String writerid, String writer, String content) {
		Board board = boardService.getBoardById(boardId);
		return commentRepository.save(Comment.builder()
				.board(board).writerid(writerid).writer(writer).content(content).build());
	}

	@Transactional
	public void deleteComment(Long id) {
		commentRepository.deleteById(id);
	}

	// 게시글ID → 댓글 수(댓글 없는 글은 맵에 없음)
	public Map<Long, Long> countByBoardIds(Collection<Long> boardIds) {
		Map<Long, Long> counts = new HashMap<>();
		if (boardIds.isEmpty()) return counts;
		for (Object[] row : commentRepository.countByBoardIds(boardIds)) {
			counts.put((Long) row[0], (Long) row[1]);
		}
		return counts;
	}
}
