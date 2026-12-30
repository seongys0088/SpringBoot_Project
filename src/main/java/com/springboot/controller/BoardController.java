package com.springboot.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.springboot.domain.Board;
import com.springboot.domain.BoardFormDto;
import com.springboot.domain.Member;
import com.springboot.service.BoardService;
import com.springboot.service.CommentService;
import com.springboot.service.MemberService;
import com.springboot.validator.UnicodeTrimEditor;

import jakarta.validation.Valid;

@Controller
@RequestMapping(value = "/board")
public class BoardController {
	
	@Autowired
    private BoardService boardService;

	@Autowired
    private MemberService memberService;

	@Autowired
    private CommentService commentService;

	// 제목·작성자·내용 앞뒤의 모든 공백(NBSP, 전각 공백 포함)을 검사 전에 제거
	// → 공백만 입력하면 빈 값이 되어 @NotBlank로 막힘(가운데 공백·줄바꿈은 유지)
	@InitBinder
	public void initBinder(WebDataBinder binder) {
		binder.registerCustomEditor(String.class, "title", new UnicodeTrimEditor());
		binder.registerCustomEditor(String.class, "content", new UnicodeTrimEditor());
		// 작성자 ID·이름은 폼 값을 받지 않고 서버에서 로그인 정보로 채움(다른 사람 이름으로 글 쓰기 방지)
		binder.setDisallowedFields("writerid", "writer");
	}

		
	@GetMapping("/list")
    public String viewHomePage(Model model) {
		return viewPage( 1, "id", "desc", "titleContent", null, model );
	}
  
    @GetMapping("/page")
	public String viewPage(@RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
			@RequestParam(value = "sortField", defaultValue = "id") String sortField,
			@RequestParam(value = "sortDir", defaultValue = "desc") String sortDir,
			@RequestParam(value = "searchType", defaultValue = "titleContent") String searchType,
			@RequestParam(value = "keyword", required = false) String keyword, Model model) {
		// 주소만 입력해도 열리도록 기본값 사용, 정렬 링크에 있는 항목만 허용(없는 항목 이름이면 예외 발생하므로 기본값으로)
		if (pageNum < 1) pageNum = 1;
		if (!java.util.Set.of("id", "title", "writer", "createdDate").contains(sortField)) sortField = "id";
		if (!sortDir.equals("asc") && !sortDir.equals("desc")) sortDir = "desc";
	
			
		
		// 검색 종류는 정해진 값만 허용, 키워드 앞뒤 공백 제거
		if (!java.util.Set.of("titleContent", "title", "content", "writer").contains(searchType)) searchType = "titleContent";
		keyword = (keyword == null) ? "" : keyword.strip();

		Page<Board> page = boardService.listAll(pageNum, sortField, sortDir, searchType, keyword);
		
		List<Board> listBoard = page.getContent();
		
		model.addAttribute("currentPage", pageNum);		
		model.addAttribute("totalPages", page.getTotalPages());
		model.addAttribute("totalItems", page.getTotalElements());
		
		model.addAttribute("sortField", sortField);
		model.addAttribute("sortDir", sortDir);
		model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
		
		model.addAttribute("boardList", listBoard);
		// 제목 옆에 표시할 댓글 수(게시글ID → 댓글 수)
		model.addAttribute("commentCounts", commentService.countByBoardIds(listBoard.stream().map(Board::getId).toList()));
		model.addAttribute("searchType", searchType);
		model.addAttribute("keyword", keyword);
	    
		   return "board/list";
	}
    

    // 로그인한 회원의 이름(회원 정보가 없으면 아이디)
    private String writerName(Authentication authentication) {
    	Member member = memberService.getMemberById(loginId(authentication));
    	return member != null ? member.getName() : loginId(authentication);
    }

    @GetMapping("/write")
    public String post(Model model, Authentication authentication) {
    	// 작성자 이름 기본값: 로그인한 회원 이름(세션에 의존하지 않음)
    	BoardFormDto boardFormDto = new BoardFormDto();
    	Member member = memberService.getMemberById(loginId(authentication));
    	if(member != null) boardFormDto.setWriter(member.getName());
    	model.addAttribute("boardFormDto", boardFormDto);
        return "board/write";
    }

    @PostMapping("/write")
    public String write(@Valid BoardFormDto boardDto, BindingResult bindingResult, Authentication authentication) {
        boardDto.setWriter(writerName(authentication));    // 작성자 이름은 로그인한 회원 이름으로(폼 값 무시)
        if(bindingResult.hasErrors())                       // 제목/내용 입력값 검사
            return "board/write";
        boardDto.setId(null);                               // 새 글로만 저장(기존 글 덮어쓰기 방지)
        boardDto.setWriterid(loginId(authentication));      // 작성자 ID는 폼 값이 아닌 로그인 사용자로 설정
        boardService.savePost(boardDto);
        return "redirect:/board/list";
    }
    
    // 게시글 상세보기(읽기 전용): 누구나 볼 수 있음
    @GetMapping("/view/{id}")
    public String viewPost(@PathVariable(name = "id") Long id, Model model, Authentication authentication){
    	Board board = boardService.getBoardById(id);
    	model.addAttribute("board", board);

    	// 세션(userLoginInfo) 대신 로그인 정보로 판단
    	// 수정 버튼: 본인 글만 / 삭제 버튼: 본인 글 또는 관리자(삭제 처리 권한과 동일)
    	boolean owner = board.getWriterid().equals(loginId(authentication));
    	model.addAttribute("canEdit", owner);
    	model.addAttribute("canDelete", owner || isAdmin(authentication));

    	// 댓글 목록과 로그인 사용자 정보(댓글 삭제 버튼: 본인 댓글 또는 관리자)
    	model.addAttribute("comments", commentService.getComments(id));
    	model.addAttribute("loginId", loginId(authentication));
    	model.addAttribute("isAdmin", isAdmin(authentication));
    	return "board/detail";
    }

    // 게시글 수정 화면: 본인 글만(로그인 필요는 SecurityConfig 에서 처리)
    @GetMapping("/edit/{id}")
    public String requestUpdateForm(@PathVariable(name = "id") Long id, Model model, Authentication authentication){
    	Board board = boardService.getBoardById(id);
    	if(!board.getWriterid().equals(loginId(authentication)))
    		throw new AccessDeniedException("error.board.notOwner.update");
        model.addAttribute("boardFormDto", board);
		model.addAttribute("buttonOk", true);
        return "board/edit";
    }
     
    
    @PostMapping("/update")
    public String submitUpdateMember(@Valid BoardFormDto boardDto, BindingResult bindingResult, Model model,
    		                         Authentication authentication){

    	// 본인 글만 수정 가능: DB에 저장된 작성자와 로그인 사용자 비교
    	Board board = boardService.getBoardById(boardDto.getId());
    	if(!board.getWriterid().equals(loginId(authentication)))
    		throw new AccessDeniedException("error.board.notOwner.update");
    	boardDto.setWriterid(board.getWriterid());
    	boardDto.setWriter(board.getWriter());   // 작성자 이름은 기존 값 유지(폼 값 무시)

        if(bindingResult.hasErrors()) {
        	model.addAttribute("buttonOk", true);   // 본인 글 확인됨: 오류 화면에서도 수정/삭제 버튼 유지
            return "board/edit";        
        }

        try {
            
            boardService.savePost(boardDto);
        } catch (IllegalStateException e){
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("buttonOk", true);
            return "board/edit";
        }

        return "redirect:/board/view/" + boardDto.getId();   // 수정 후 그 글의 상세보기로
    }
    
    @PostMapping("/delete/{id}")   // 삭제는 CSRF 토큰이 담긴 POST 요청으로만
	public String deleteOrder(@PathVariable(name = "id") Long id, Authentication authentication) {
    	// 본인 글 또는 관리자만 삭제 가능
    	Board board = boardService.getBoardById(id);
    	if(!board.getWriterid().equals(loginId(authentication)) && !isAdmin(authentication))
    		throw new AccessDeniedException("error.board.notOwner.delete");
    	boardService.deleteBoardById(id);
		
		return "redirect:/board/list";
	}

    // 로그인한 사용자 ID (비로그인 시 null)
    private String loginId(Authentication authentication) {
    	return (authentication == null) ? null : authentication.getName();
    }

    private boolean isAdmin(Authentication authentication) {
    	return authentication != null && authentication.getAuthorities().stream()
    			.anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
