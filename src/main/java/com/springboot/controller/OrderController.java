package com.springboot.controller;


import java.util.ArrayList;

import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.security.access.AccessDeniedException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.security.core.Authentication;
import java.math.BigDecimal;
import java.math.RoundingMode;
import com.springboot.exception.BookIdException;
import com.springboot.exception.OutOfStockException;
import com.springboot.validator.UnicodeTrimEditor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;


import com.springboot.domain.Address;
import com.springboot.domain.Book;
import com.springboot.domain.Cart;
import com.springboot.domain.CartItem;
import com.springboot.domain.Customer;
import com.springboot.service.BookService;
import com.springboot.service.CartService;
import com.springboot.service.OrderProService;
import com.springboot.service.OrderService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import com.springboot.domain.Order;
import com.springboot.domain.OrderItem;
import com.springboot.domain.Shipping;

@Controller
@RequestMapping(value = "/order")
public class OrderController {
	
	
	
	@Autowired
	private OrderService orderService;	   
	 
	@Autowired
	private CartService cartService;		 
	
	@Autowired
	private OrderProService orderProService;	
	
	@Autowired
   private BookService bookService;

	@Autowired
	private com.springboot.service.MemberService memberService;
	
	// 주문 진행 정보는 사용자마다 달라야 하므로 컨트롤러 필드가 아닌 세션에 저장
	// (컨트롤러는 싱글톤이라 필드에 저장하면 모든 사용자가 같은 주문 객체를 공유함)
	private static final String ORDER = "order";
	private static final String ORDER_BOOKS = "orderBookList";

	private Order getOrder(HttpSession session) {
		return (Order) session.getAttribute(ORDER);
	}

	@SuppressWarnings("unchecked")
	private List<Book> getOrderBooks(HttpSession session) {
		return (List<Book>) session.getAttribute(ORDER_BOOKS);
	}
	
	// 고객정보·배송정보 입력값 앞뒤의 모든 공백(NBSP, 전각 공백 포함)을 검사 전에 제거
	// → 공백만 입력하면 빈 값이 되어 필수 입력 검사에서 막힘
	@InitBinder
	public void initBinder(WebDataBinder binder) {
		String[] fields = {"customerId", "name", "phone", "date",
				"address.country", "address.zipcode", "address.addressname", "address.detailname",
				"shipping.name", "shipping.date", "shipping.address.country", "shipping.address.zipcode",
				"shipping.address.addressname", "shipping.address.detailname"};
		for (String field : fields)
			binder.registerCustomEditor(String.class, field, new UnicodeTrimEditor());
		// DB 키(id)와 폼에 없는 값은 요청으로 받지 않음
		// (예: 고객정보 폼에 id=1 을 끼워 넣으면 다른 주문의 고객 행을 덮어쓸 수 있었음)
		binder.setDisallowedFields("id", "address.id", "shipping.id", "shipping.address.id",
				"customer.*", "orderItems*", "grandTotal");
	}

	@Autowired(required = false)
	private MessageSource messageSource;

	// 주문 항목의 도서 정보 목록. 도서가 삭제되어 없으면 오류 대신 "(삭제된 도서)"로 표시
	// (가격은 주문 당시 금액 ÷ 수량)
	private List<Book> booksOf(Order order) {
		List<Book> listofBooks = new ArrayList<Book>();
		for (OrderItem item : order.getOrderItems().values()) {
			try {
				listofBooks.add(bookService.getBookById(item.getBookId()));
			} catch (BookIdException e) {
				Book deleted = new Book();
				deleted.setBookId(item.getBookId());
				deleted.setName(messageSource != null   // 현재 언어의 문구(단위 테스트처럼 없으면 기본 문구)
						? messageSource.getMessage("order.deletedBook", null, "(삭제된 도서)", LocaleContextHolder.getLocale())
						: "(삭제된 도서)");
				if (item.getTotalPrice() != null && item.getQuantity() > 0)
					deleted.setUnitPrice(item.getTotalPrice()
							.divide(BigDecimal.valueOf(item.getQuantity()), 0, RoundingMode.HALF_UP));
				listofBooks.add(deleted);
			}
		}
		return listofBooks;
	}

	@GetMapping( "/{cartId}")
	public String requestCartList(@PathVariable(value = "cartId") String cartId, HttpSession session) {
		// 본인 세션의 장바구니 ID(CartController.currentCartId)와 같을 때만 주문 가능
		if(!cartId.equals(CartController.currentCartId(session)))
			throw new AccessDeniedException("error.order.notOwnCart");

		Cart cart =  cartService.validateCart(cartId); 		
		Order order = new Order();
		List<Book> listofBooks = new ArrayList<Book>();
		 
		for(CartItem item : cart.getCartItems().values()){
			
			OrderItem  orderItem = new  OrderItem();
			
			Book book =item.getBook();		
			
			 listofBooks.add(book);		
			
			 orderItem.setBookId(book.getBookId());
			 orderItem.setQuantity(item.getQuantity());
			 orderItem.setTotalPrice(item.getTotalPrice());			
			 
			 order.getOrderItems().put(book.getBookId(), orderItem);
		}
		
		order.setCustomer(new Customer());
		order.setShipping(new Shipping());
		order.setGrandTotal(cart.getGrandTotal());		

		session.setAttribute(ORDER, order);
		session.setAttribute(ORDER_BOOKS, listofBooks);
		
		return "redirect:/order/orderCustomerInfo";
	 } 
	
	@GetMapping( "/orderCustomerInfo")
	public String requestCustomerInfoForm(Model model, HttpSession session, Authentication authentication) {		
		Order order = getOrder(session);
		if(order == null) return "redirect:/cart";   // 진행 중인 주문이 없으면 장바구니로 이동
		
		Customer customer = order.getCustomer();
		// 로그인한 경우 처음 열 때(아직 입력 전) 회원 정보로 미리 채움: 고객 ID·성명·전화번호·주소
		if(customer.getCustomerId() == null && authentication != null && authentication.isAuthenticated()
				&& !"anonymousUser".equals(authentication.getName())) {
			customer.setCustomerId(authentication.getName());
			fillFromMember(customer, authentication.getName());
		}
		 model.addAttribute("customer", customer);			
		return "orderCustomerInfo";
	 } 
	
	
	// 회원 정보로 고객 정보 기본값 채우기(비어 있는 항목만). 회원 주소는 한 줄이라 "주소"에 넣고 국가는 대한민국
	void fillFromMember(Customer customer, String memberId) {
		com.springboot.domain.Member member = (memberService == null) ? null : memberService.getMemberById(memberId);
		if (member == null) return;
		if (isBlank(customer.getName())) customer.setName(member.getName());
		if (isBlank(customer.getPhone()) && member.getPhone() != null)
			customer.setPhone(member.getPhone().replaceAll("[^0-9]", ""));   // 하이픈 등은 빼고 숫자만(입력 검사와 같게)
		if (!isBlank(member.getAddress())) {
			Address address = customer.getAddress();
			if (address == null) { address = new Address(); customer.setAddress(address); }
			if (isBlank(address.getAddressname())) address.setAddressname(member.getAddress());
			if (isBlank(address.getCountry())) address.setCountry("대한민국");
		}
	}

	private static boolean isBlank(String s) { return s == null || s.isBlank(); }

	 @PostMapping("/orderCustomerInfo")
	public String requestCustomerInfo(@Valid @ModelAttribute Customer  customer, BindingResult bindingResult, HttpSession session) {			
		Order order = getOrder(session);
		if(order == null) return "redirect:/cart";

		// 고객 ID·성명·전화번호·주소 검사(빈 값으로 주문이 저장되지 않도록)
		if(bindingResult.hasErrors())
			return "orderCustomerInfo";
		 
		   order.setCustomer(customer);			
		 return "redirect:/order/orderShippingInfo";
		}
	 
	
	@GetMapping("/orderShippingInfo")
	public String requestShippingInfoForm(Model model, HttpSession session) {		
		Order order = getOrder(session);
		if(order == null) return "redirect:/cart";

		 model.addAttribute("shipping", order.getShipping());		
		return "orderShippingInfo";
	}	
	 
	  
	 @PostMapping("/orderShippingInfo")
	public String requestShippingInfo(@Valid @ModelAttribute Shipping  shipping, BindingResult bindingResult, HttpSession session) {
		
		 if(bindingResult.hasErrors())				
			 return "orderShippingInfo";	 

		 Order order = getOrder(session);
		 if(order == null) return "redirect:/cart";
		 
		 order.setShipping(shipping);			 
		 return "redirect:/order/orderConfirmation";
	}
	 
		 
	 @GetMapping("/orderConfirmation")
		public String requestConfirmation( Model model, HttpSession session ) {
		 Order order = getOrder(session);
		 if(order == null) return "redirect:/cart";
		
		 model.addAttribute("bookList", getOrderBooks(session));		
		 model.addAttribute("order",order);
	   
	    return "orderConfirmation";
	}
	
	// 재고 부족 메시지를 현재 언어로(도서명·재고 수를 messages 파일의 문장에 넣음)
	String stockErrorMessage(IllegalArgumentException e) {
		if (e instanceof OutOfStockException stock && messageSource != null)
			return messageSource.getMessage(OutOfStockException.MESSAGE_KEY, stock.getMessageArgs(),
					e.getMessage(), LocaleContextHolder.getLocale());
		return e.getMessage();
	}

	 @PostMapping("/orderConfirmation")
	public String requestConfirmationFinished( HttpSession session, Model model ) {			 
		 Order order = getOrder(session);
		 if(order == null) return "redirect:/cart";
		 if(order.getOrderId() != null) return "redirect:/order/orderFinished";   // 이미 저장된 주문(중복 제출) 방지

		 try {
			 orderService.placeOrder(order);   // 재고 차감 + 주문 저장(하나의 트랜잭션)
		 } catch (IllegalArgumentException e) {
			 // 재고 부족: 주문 확인 화면에 메시지 표시
			 model.addAttribute("errorMessage", stockErrorMessage(e));
			 model.addAttribute("bookList", getOrderBooks(session));
			 model.addAttribute("order", order);
			 return "orderConfirmation";
		 }
	    return "redirect:/order/orderFinished";
	}
	 
	 
	  @GetMapping("/orderFinished")
		public String requestFinished( HttpServletRequest request, Model model ) {
		HttpSession session = request.getSession(false); 
		Order order = (session == null) ? null : getOrder(session);
		if(order == null) return "redirect:/books";   // 새로고침 등으로 주문 정보가 없으면 도서 목록으로

		// 주문은 주문 확정(placeOrder) 단계에서 이미 DB에 저장됨.
		// 이전에는 여기서 orderService.saveOrder(order)로 메모리 Map에도 넣었는데, 쓰는 곳이 없이 계속 쌓이기만 해서 제거
	     model.addAttribute("order",order);
	    
		clearOrder(request);
		  
		 return "orderFinished";
		}
		 
	  
	// 주문 완료·취소 시 주문 정보와 장바구니만 정리
	// (이전에는 session.invalidate()로 세션 전체를 끝내서 로그인과 선택한 언어까지 사라졌음)
	private void clearOrder(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session == null) return;
		session.removeAttribute(ORDER);
		session.removeAttribute(ORDER_BOOKS);
		Object cartId = session.getAttribute(CartController.CART_ID);
		if (cartId instanceof String id && cartService.read(id) != null)
			cartService.delete(id);
		session.removeAttribute(CartController.CART_ID);   // 다음 장바구니는 새 번호로
	}

	@GetMapping("/orderCancelled")
	public String requestCancelled(HttpServletRequest request ) {	
		  clearOrder(request);
		  		
			return "orderCancelled";
		}
	
	  //관리자모드
	  /*@GetMapping("/list2")
		public String requestOrderList(Model model ) {		 		
		   return "orderList";
		}
	   */
	    @GetMapping("/list")
	    public String viewHomePage(Model model) {
			return viewPage(1, "orderId", "asc", model);
		}
	  
	    @GetMapping("/page")
		public String viewPage(@RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
			@RequestParam(value = "sortField", defaultValue = "orderId") String sortField,
			@RequestParam(value = "sortDir", defaultValue = "asc") String sortDir, Model model) {
		// 주소만 입력해도 열리도록 기본값 사용, 정렬 링크에 있는 항목만 허용(없는 항목 이름이면 예외 발생하므로 기본값으로)
		if (pageNum < 1) pageNum = 1;
		if (!java.util.Set.of("orderId", "customer.id", "shipping.id", "grandTotal").contains(sortField)) sortField = "orderId";
		if (!sortDir.equals("asc") && !sortDir.equals("desc")) sortDir = "asc";
		     
			
			
			Page<Order> page = orderProService.listAll(pageNum, sortField, sortDir);
			
			List<Order> listOrders = page.getContent();
			
			model.addAttribute("currentPage", pageNum);		
			model.addAttribute("totalPages", page.getTotalPages());
			model.addAttribute("totalItems", page.getTotalElements());
			
			model.addAttribute("sortField", sortField);
			model.addAttribute("sortDir", sortDir);
			model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
			
			model.addAttribute("orderList", listOrders);
		    
		    return "orderList";
		}
		
	  
	    
		@GetMapping("/view/{id}")
		public ModelAndView viewOrder(@PathVariable(name = "id") Long id) {
			
			Order order = orderProService.get(id);
			
			List<Book> listofBooks = booksOf(order);   // 삭제된 도서가 있어도 화면이 열리도록
			ModelAndView mav = new ModelAndView("orderView");
			
			
			mav.addObject("order", order);
			mav.addObject("bookList", listofBooks);
		
			
			return mav;
		}	
		
		@GetMapping("/edit/{id}")
		public ModelAndView showEditOrder(@PathVariable(name = "id") Long id) {
			
				Order order = orderProService.get(id);
			
			List<Book> listofBooks = booksOf(order);   // 삭제된 도서가 있어도 화면이 열리도록
			
			ModelAndView mav = new ModelAndView("orderEdit");
			
			
			mav.addObject("order", order);
			mav.addObject("bookList", listofBooks);
			return mav;
		}	
		
		// 관리자 주문 상태 변경(취소로 바꾸면 재고 복구, 취소된 주문은 변경 불가). 돌아갈 화면은 back(list/view)
		@PostMapping("/status/{id}")
		public String changeStatus(@PathVariable(name = "id") Long id,
				@RequestParam("status") com.springboot.domain.OrderStatus status,
				@RequestParam(value = "back", defaultValue = "view") String back) {
			orderService.changeStatus(id, status);
			return "list".equals(back) ? "redirect:/order/list" : "redirect:/order/view/" + id;
		}

		@PostMapping("/delete/{id}")   // 삭제는 CSRF 토큰이 담긴 POST 요청으로만
		public String deleteOrder(@PathVariable(name = "id") Long id) {
			orderProService.delete(id);
			
			return "redirect:/order/list";
		}
		
		@PostMapping("/deleteAll")   // 전체 삭제도 POST 로만
		public String deleteAllOrder() {
			orderProService.deleteAll();
			
			return "redirect:/order/list";
		}
		// 관리자 주문 수정: 입력한 배송 정보를 저장된 주문의 배송·주소 엔티티에 복사
		void copyShipping(Shipping input, Order target) {
			if (input == null) return;
			Shipping shipping = target.getShipping();
			if (shipping == null) {
				shipping = new Shipping();
				target.setShipping(shipping);
			}
			shipping.setName(input.getName());
			shipping.setDate(input.getDate());
			if (input.getAddress() != null) {
				Address address = shipping.getAddress();
				if (address == null) {
					address = new Address();
					shipping.setAddress(address);
				}
				address.setCountry(input.getAddress().getCountry());
				address.setZipcode(input.getAddress().getZipcode());
				address.setAddressname(input.getAddress().getAddressname());
				address.setDetailname(input.getAddress().getDetailname());
			}
		}

		@PostMapping("/save")
		public String saveProduct(@Valid @ModelAttribute("order") Order order, BindingResult bindingResult, Model model) {
			Order save_order = orderProService.get(order.getOrderId());

			// 배송 정보 검사 실패 시 수정 화면으로(폼에 없는 고객·주문 항목은 저장된 주문 값으로 채워 다시 표시)
			if(bindingResult.hasErrors()) {
				order.setCustomer(save_order.getCustomer());
				order.setOrderItems(save_order.getOrderItems());
				order.setGrandTotal(save_order.getGrandTotal());
				model.addAttribute("bookList", booksOf(save_order));
				return "orderEdit";
			}

			// 기존 배송·주소 엔티티(같은 id)에 값만 옮겨 저장
			// (이전에는 폼의 배송 객체로 통째로 바꿔서 저장할 때마다 주소 행이 새로 생기고 이전 행이 남았음)
			copyShipping(order.getShipping(), save_order);
		
			orderProService.save(save_order);
			
			return "redirect:/order/list";
		}
		
	
}
