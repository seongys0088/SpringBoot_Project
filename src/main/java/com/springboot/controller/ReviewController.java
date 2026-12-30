package com.springboot.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriUtils;

import com.springboot.domain.Member;
import com.springboot.domain.Review;
import com.springboot.domain.ReviewFormDto;
import com.springboot.service.BookService;
import com.springboot.service.MemberService;
import com.springboot.service.ReviewService;
import com.springboot.validator.UnicodeTrimEditor;

import jakarta.validation.Valid;

// 도서 리뷰 등록/삭제(로그인 필요: SecurityConfig 의 /reviews/**)
@Controller
@RequestMapping("/reviews")
public class ReviewController {

	@Autowired
	private ReviewService reviewService;

	@Autowired
	private BookService bookService;

	@Autowired
	private MemberService memberService;

	// 내용 앞뒤의 모든 공백 제거(공백만 입력하면 @NotBlank 로 막힘), 별점·내용만 받음
	@InitBinder
	public void initBinder(WebDataBinder binder) {
		binder.registerCustomEditor(String.class, "content", new UnicodeTrimEditor());
		binder.setAllowedFields("rating", "content");
	}

	// 도서 상세 화면의 리뷰 영역으로 돌아가는 주소
	private static String back(String bookId) {
		return "redirect:/books/book?id=" + UriUtils.encodeQueryParam(bookId, "UTF-8") + "#reviews";
	}

	@PostMapping("/add/{bookId}")
	public String addReview(@PathVariable(name = "bookId") String bookId,
			@Valid ReviewFormDto reviewFormDto, BindingResult bindingResult,
			Authentication authentication, RedirectAttributes redirectAttributes) {
		bookService.getBookById(bookId);   // 없는 도서면 예외(없는 도서 오류 화면)
		String loginId = authentication.getName();
		if (bindingResult.hasErrors()) {
			// 상세 화면으로 돌아가 첫 오류 메시지와 입력했던 값을 다시 보여줌
			FieldError error = bindingResult.getFieldErrors().get(0);
			redirectAttributes.addFlashAttribute("reviewError", error.getDefaultMessage());
			redirectAttributes.addFlashAttribute("reviewContent", reviewFormDto.getContent());
			redirectAttributes.addFlashAttribute("reviewRating", reviewFormDto.getRating());
			return back(bookId);
		}
		if (reviewService.hasReviewed(bookId, loginId)) {
			redirectAttributes.addFlashAttribute("reviewError", "error.review.duplicate");
			return back(bookId);
		}
		Member member = memberService.getMemberById(loginId);
		String writer = (member != null) ? member.getName() : loginId;   // 작성자 이름은 로그인한 회원 이름
		reviewService.addReview(bookId, loginId, writer, reviewFormDto.getRating(), reviewFormDto.getContent());
		return back(bookId);
	}

	@PostMapping("/delete/{id}")   // 삭제는 CSRF 토큰이 담긴 POST 요청으로만
	public String deleteReview(@PathVariable(name = "id") Long id, Authentication authentication) {
		Review review = reviewService.getReviewById(id);
		// 본인 리뷰 또는 관리자만 삭제 가능
		boolean admin = authentication.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
		if (!review.getWriterid().equals(authentication.getName()) && !admin)
			throw new AccessDeniedException("error.review.notOwner");
		reviewService.deleteReview(id);
		return back(review.getBookId());
	}
}
