package com.springboot.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.springboot.domain.Book;
import com.springboot.domain.Order;
import com.springboot.domain.OrderItem;
import com.springboot.exception.BookIdException;
import com.springboot.service.BookService;
import com.springboot.service.MemberService;
import com.springboot.service.OrderProService;
import com.springboot.service.OrderService;

/**
 * 마이페이지(로그인 필요: SecurityConfig 의 /mypage/**)
 * - /mypage            : 내 정보 요약 + 내 주문 목록
 * - /mypage/orders/{id}: 내 주문 상세(접수 상태면 취소 가능)
 * 주문의 고객 ID(customer.customerId)가 로그인 아이디와 같은 주문만 "내 주문"으로 봄
 */
@Controller
@RequestMapping("/mypage")
public class MypageController {

	@Autowired
	private OrderProService orderProService;

	@Autowired
	private OrderService orderService;

	@Autowired
	private BookService bookService;

	@Autowired
	private MemberService memberService;

	@Autowired(required = false)
	private MessageSource messageSource;

	@GetMapping
	public String mypage(Authentication authentication, Model model) {
		String loginId = authentication.getName();
		List<Order> orders = orderProService.getOrdersByCustomer(loginId);

		// 목록에 보여줄 도서명(도서ID → 이름): 주문마다 "첫 도서명 외 n권"으로 요약
		Map<String, String> bookNames = new HashMap<>();
		for (Book book : bookService.getAllBookList()) bookNames.put(book.getBookId(), book.getName());

		model.addAttribute("member", memberService.getMemberById(loginId));
		model.addAttribute("orders", orders);
		model.addAttribute("bookNames", bookNames);
		model.addAttribute("deletedBook", deletedBookName());
		return "member/mypage";
	}

	@GetMapping("/orders/{id}")
	public String orderDetail(@PathVariable(name = "id") Long id, Authentication authentication, Model model) {
		Order order = myOrder(id, authentication);
		model.addAttribute("order", order);
		model.addAttribute("bookList", booksOf(order));
		return "member/myOrder";
	}

	// 내 주문 취소: 접수 상태일 때만(재고는 OrderService.cancelOrder 에서 되돌림)
	@PostMapping("/orders/{id}/cancel")
	public String cancel(@PathVariable(name = "id") Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
		Order order = myOrder(id, authentication);
		if (!order.isCancelable())
			throw new IllegalStateException("error.order.notCancelable");
		orderService.cancelOrder(id);
		redirectAttributes.addFlashAttribute("message", "order.cancel.done");
		return "redirect:/mypage/orders/" + id;
	}

	// 본인 주문만(다른 회원의 주문 번호를 넣으면 403)
	private Order myOrder(Long id, Authentication authentication) {
		Order order = orderProService.get(id);
		String customerId = (order.getCustomer() == null) ? null : order.getCustomer().getCustomerId();
		if (!authentication.getName().equals(customerId))
			throw new AccessDeniedException("error.order.notOwner");
		return order;
	}

	private String deletedBookName() {
		return messageSource != null
				? messageSource.getMessage("order.deletedBook", null, "(삭제된 도서)", LocaleContextHolder.getLocale())
				: "(삭제된 도서)";
	}

	// 주문 항목의 도서 정보(삭제된 도서는 "(삭제된 도서)", 가격은 주문 당시 금액 ÷ 수량) - OrderController.booksOf 와 같은 방식
	private List<Book> booksOf(Order order) {
		List<Book> books = new ArrayList<>();
		for (OrderItem item : order.getOrderItems().values()) {
			try {
				books.add(bookService.getBookById(item.getBookId()));
			} catch (BookIdException e) {
				Book deleted = new Book();
				deleted.setBookId(item.getBookId());
				deleted.setName(deletedBookName());
				if (item.getTotalPrice() != null && item.getQuantity() > 0)
					deleted.setUnitPrice(item.getTotalPrice().divide(BigDecimal.valueOf(item.getQuantity()), 0, RoundingMode.HALF_UP));
				books.add(deleted);
			}
		}
		return books;
	}
}
