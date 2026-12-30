package com.springboot.service;

import java.util.List;
import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.springboot.domain.Board;
import com.springboot.domain.BoardFormDto;

import com.springboot.repository.BoardRepository;
import com.springboot.repository.CommentRepository;

import jakarta.transaction.Transactional;

@Service
public class BoardService  {
	
	@Autowired
	 private BoardRepository boardRepository;

	@Autowired
	 private CommentRepository commentRepository;

	@Transactional
	  public Long savePost(BoardFormDto boardDto) {
	        return boardRepository.save(boardDto.toEntity()).getId();
	    }
	
	  @Transactional
	    public List<BoardFormDto> getBoardList() {
	        List<Board> boardList = boardRepository.findAll();
	        List<BoardFormDto> boardDtoList = new ArrayList<>();

	        for(Board board : boardList) {
	        	BoardFormDto boardDto = BoardFormDto.builder()
	                    .id(board.getId())
	                    .writerid(board.getWriterid())
	                    .writer(board.getWriter())
	                    .title(board.getTitle())
	                    .content(board.getContent())
	                    .createdDate(board.getCreatedDate())
	                    .build();
	            boardDtoList.add(boardDto);
	        }
	        return boardDtoList;
	    }
	
	  public Board getBoardById(Long id){
	    	// 없는 글이면 "No value present" 대신 알 수 있는 메시지로(공통 오류 처리에서 404)
	    	Board board = boardRepository.findById(id)
	    			.orElseThrow(() -> new java.util.NoSuchElementException("error.board.notFound"));
	    	// System.out.println("22222   "+ board.findById(id));
	        return board;
	    }
	  
	  
	  @Transactional
	  public void deleteBoardById(Long id){
	    	 commentRepository.deleteByBoardId(id);   // 댓글이 남아 있으면 외래 키 때문에 게시글을 지울 수 없으므로 먼저 삭제
	    	 boardRepository.deleteById(id);
	    	// System.out.println("22222   "+ board.findById(id));
	      
	    }	  
	
			
		public Page<Board> listAll(int pageNum, String sortField, String sortDir) {
			return listAll(pageNum, sortField, sortDir, null, null);
		}

		// 검색어가 없으면 전체 목록, 있으면 검색 종류(title/content/writer/titleContent)에 따라 검색
		public Page<Board> listAll(int pageNum, String sortField, String sortDir, String searchType, String keyword) {
			 int pageSize = 5;
			 
			Pageable pageable = PageRequest.of(pageNum - 1, pageSize, 
					sortDir.equals("asc") ? Sort.by(sortField).ascending()  : Sort.by(sortField).descending()
			);

			if (keyword == null || keyword.isBlank())
				return boardRepository.findAll(pageable);

			switch (searchType == null ? "" : searchType) {
				case "title":   return boardRepository.findByTitleContaining(keyword, pageable);
				case "content": return boardRepository.findByContentContaining(keyword, pageable);
				case "writer":  return boardRepository.findByWriterContaining(keyword, pageable);
				default:        return boardRepository.findByTitleContainingOrContentContaining(keyword, keyword, pageable);
			}
		}
				 
	  
}
