package com.springboot.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.springboot.domain.Comment;
import com.springboot.domain.CommentFormDto;
import com.springboot.domain.Member;
import com.springboot.service.CommentService;
import com.springboot.service.MemberService;
import com.springboot.validator.UnicodeTrimEditor;

import jakarta.validation.Valid;

// 게시글 댓글 등록/삭제(로그인 필요: SecurityConfig 의 /comments/**)
@Controller
@RequestMapping("/comments")
public class CommentController {

	@Autowired
	private CommentService commentService;

	@Autowired
	private MemberService memberService;

	// 내용 앞뒤의 모든 공백(NBSP, 전각 공백 포함) 제거 → 공백만 입력하면 @NotBlank 로 막힘
	@InitBinder
	public void initBinder(WebDataBinder binder) {
		binder.registerCustomEditor(String.class, "content", new UnicodeTrimEditor());
		binder.setAllowedFields("content");
	}

	@PostMapping("/add/{boardId}")
	public String addComment(@PathVariable(name = "boardId") Long boardId,
			@Valid CommentFormDto commentFormDto, BindingResult bindingResult,
			Authentication authentication, RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			// 상세보기로 돌아가 오류 메시지와 입력했던 내용을 다시 보여줌
			redirectAttributes.addFlashAttribute("commentError", bindingResult.getFieldError("content").getDefaultMessage());
			redirectAttributes.addFlashAttribute("commentContent", commentFormDto.getContent());
			return "redirect:/board/view/" + boardId + "#comments";
		}
		String loginId = authentication.getName();
		Member member = memberService.getMemberById(loginId);
		String writer = (member != null) ? member.getName() : loginId;   // 작성자 이름은 로그인한 회원 이름
		commentService.addComment(boardId, loginId, writer, commentFormDto.getContent());
		return "redirect:/board/view/" + boardId + "#comments";
	}

	@PostMapping("/delete/{id}")   // 삭제는 CSRF 토큰이 담긴 POST 요청으로만
	public String deleteComment(@PathVariable(name = "id") Long id, Authentication authentication) {
		Comment comment = commentService.getCommentById(id);
		// 본인 댓글 또는 관리자만 삭제 가능
		boolean admin = authentication.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
		if (!comment.getWriterid().equals(authentication.getName()) && !admin)
			throw new AccessDeniedException("error.comment.notOwner.delete");
		Long boardId = comment.getBoard().getId();
		commentService.deleteComment(id);
		return "redirect:/board/view/" + boardId + "#comments";
	}
}
