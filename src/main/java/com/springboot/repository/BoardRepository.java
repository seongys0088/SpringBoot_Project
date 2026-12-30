package com.springboot.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.springboot.domain.Board;


public interface BoardRepository extends JpaRepository<Board, Long> {

	// 게시판 검색(Containing: LIKE %키워드% , 특수문자는 Spring Data가 이스케이프)
	Page<Board> findByTitleContaining(String keyword, Pageable pageable);
	Page<Board> findByContentContaining(String keyword, Pageable pageable);
	Page<Board> findByWriterContaining(String keyword, Pageable pageable);
	Page<Board> findByTitleContainingOrContentContaining(String title, String content, Pageable pageable);

	
}
