package com.springboot.controller;

import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import com.springboot.domain.Board;
import com.springboot.domain.Book;
import com.springboot.service.BoardService;
import com.springboot.service.BookService;
import com.springboot.service.CommentService;

@Controller
public class HomeController {

	private static final int NEW_BOOK_COUNT = 4;   // 메인 화면 "새로 나온 도서" 개수

	@Autowired
	private BookService bookService;

	@Autowired
	private BoardService boardService;

	@Autowired
	private CommentService commentService;

	@Autowired
	private com.springboot.service.OrderProService orderProService;

	@Autowired
	private com.springboot.service.ReviewService reviewService;

	private static final int BEST_SELLER_COUNT = 4;   // 메인 화면 "베스트셀러" 개수

	// 환영 페이지(메인 화면): 새로 나온 도서 + 베스트셀러 + 최근 게시글(최근 본 도서는 브라우저에서 표시).
	// 이전에는 접속할 때마다 회원 정보를 DB에서 읽어 세션(userLoginInfo)에 넣었지만
	// 쓰는 곳이 없어 제거(로그인 정보는 스프링 시큐리티의 Authentication 으로 확인)
	@RequestMapping("/")
	public String welcome(Model model) {
		// 출판일(yyyy/mm/dd 문자열이라 글자 순서 = 날짜 순서)이 최근인 도서부터
		List<Book> newBooks = bookService.getAllBookList().stream()
				.sorted(Comparator.comparing(Book::getReleaseDate, Comparator.nullsLast(Comparator.reverseOrder())))
				.limit(NEW_BOOK_COUNT)
				.toList();
		model.addAttribute("newBooks", newBooks);

		// 베스트셀러: 취소되지 않은 주문의 판매 수량이 많은 순(삭제된 도서는 건너뜀). 주문이 없으면 빈 목록 → 화면에서 섹션 숨김
		java.util.Map<String, Long> soldCounts = orderProService.getBestSellers(BEST_SELLER_COUNT);
		List<Book> bestSellers = new java.util.ArrayList<>();
		for (String bookId : soldCounts.keySet()) {
			try {
				bestSellers.add(bookService.getBookById(bookId));
			} catch (com.springboot.exception.BookIdException e) {
				// 삭제된 도서
			}
		}
		model.addAttribute("bestSellers", bestSellers);
		model.addAttribute("soldCounts", soldCounts);

		// 카드에 표시할 평균 별점(새로 나온 도서 + 베스트셀러)
		java.util.Set<String> ids = new java.util.HashSet<>();
		newBooks.forEach(b -> ids.add(b.getBookId()));
		bestSellers.forEach(b -> ids.add(b.getBookId()));
		model.addAttribute("ratings", reviewService.summarize(ids));

		// 최근 게시글: 게시판 첫 페이지(5개, 최신순)와 같은 목록
		List<Board> recentPosts = boardService.listAll(1, "id", "desc").getContent();
		model.addAttribute("recentPosts", recentPosts);
		model.addAttribute("commentCounts", commentService.countByBoardIds(recentPosts.stream().map(Board::getId).toList()));
		return "welcome";
	}
}
