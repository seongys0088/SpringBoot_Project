package com.springboot.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.springboot.domain.Book;
import com.springboot.domain.Cart;
import com.springboot.domain.CartItem;
import com.springboot.service.BookService;
import com.springboot.service.CartService;
import com.springboot.exception.BookIdException;
import org.springframework.security.access.AccessDeniedException;
import jakarta.servlet.http.HttpSession;
import java.util.UUID;
import jakarta.servlet.http.HttpServletRequest;


@Controller
@RequestMapping(value = "/cart")
public class CartController {

	@Autowired
	private CartService cartService;

	@Autowired
	private BookService bookService;

	// 세션에 저장하는 장바구니 ID 이름
	public static final String CART_ID = "cartId";

	/*
	 * 현재 사용자의 장바구니 ID.
	 * 이전에는 세션 ID(JSESSIONID)를 그대로 장바구니 ID로 사용해 /cart/{세션ID} 주소에 노출되었고,
	 * 그 값만 알면 로그인한 세션을 가로챌 수 있었음. 또 로그인 시 스프링 시큐리티가 세션 ID를 바꾸므로 장바구니가 사라졌음.
	 * → 세션과 무관한 무작위 ID(UUID)를 만들어 세션 속성에 저장.
	 *   (로그인 시 세션 ID가 바뀌어도 세션 속성은 그대로 옮겨지므로 장바구니가 유지됨)
	 */
	public static String currentCartId(HttpSession session) {
		String cartId = (String) session.getAttribute(CART_ID);
		if (cartId == null) {
			cartId = UUID.randomUUID().toString();
			session.setAttribute(CART_ID, cartId);
		}
		return cartId;
	}

	// 주소로 받은 장바구니 ID가 본인 것인지 확인(다른 사람의 장바구니 조회·삭제 방지)
	private void checkOwnCart(String cartId, HttpSession session) {
		if (!currentCartId(session).equals(cartId))
			throw new AccessDeniedException("error.cart.notOwner");
	}

	// 현재 사용자의 장바구니(없으면 새로 생성)
	private Cart currentCart(HttpSession session) {
		String cartId = currentCartId(session);
		Cart cart = cartService.read(cartId);
		if (cart == null)
			cart = cartService.create(new Cart(cartId));
		return cart;
	}

	@GetMapping
	public String requestCartId(HttpServletRequest request) {
		return "redirect:/cart/" + currentCartId(request.getSession(true));
	}

	@PostMapping
	public @ResponseBody Cart create(@RequestBody Cart cart ) {	
		return  cartService.create(cart);
	}
	
	@GetMapping( "/{cartId}")
	public String requestCartList(@PathVariable(value = "cartId") String cartId, HttpSession session, Model model) {
		checkOwnCart(cartId, session);
		Cart cart = cartService.read(cartId);
		model.addAttribute("cart",cart);
		model.addAttribute("cartId", cartId);   // cart.html의 [주문하기], [삭제] 링크에서 사용
		return "cart";
	}

	
	@PutMapping("/{cartId}")
	public @ResponseBody Cart read(@PathVariable(value = "cartId") String cartId, HttpSession session) {	
		checkOwnCart(cartId, session);
		return cartService.read(cartId);
	}

	@PutMapping("/book/{bookId}")   
	@ResponseStatus(value = HttpStatus.NO_CONTENT)
	public void addCartByNewItem(@PathVariable("bookId") String bookId, HttpServletRequest request) {
		HttpSession session = request.getSession(true);
		Cart cart = currentCart(session);
		
		Book book = bookService.getBookById(bookId);
		if(book == null) 
	         throw new IllegalArgumentException(new BookIdException(bookId));
		
		// 같은 도서를 여러 번 담아 재고 수보다 많아지지 않게(이전에는 제한 없음)
		CartItem inCart = cart.getCartItems().get(bookId);
		int next = (inCart == null ? 0 : inCart.getQuantity()) + 1;
		if (next > book.getUnitsInStock())
			throw new IllegalArgumentException("error.cart.overStock");

		cart.addCartItem(new CartItem(book));
		cartService.update(cart.getCartId(), cart);
	}   

	// 장바구니 화면에서 수량 변경: 1 이상, 현재 재고 수 이하만 허용
	// 잘못된 값이면 바꾸지 않고 장바구니 화면에 안내 문구 표시
	@PostMapping("/book/{bookId}/quantity")
	public String updateQuantity(@PathVariable("bookId") String bookId,
			@RequestParam(name = "quantity", required = false) String quantity,
			HttpSession session, RedirectAttributes redirect) {
		Cart cart = currentCart(session);
		String back = "redirect:/cart/" + cart.getCartId();
		if (!cart.getCartItems().containsKey(bookId))
			return back;                                   // 장바구니에 없는 도서(이미 삭제 등)

		int value;
		try {
			value = Integer.parseInt(quantity == null ? "" : quantity.trim());
		} catch (NumberFormatException e) {
			value = 0;                                     // 빈 값·문자·너무 큰 수
		}
		long stock = bookService.getBookById(bookId).getUnitsInStock();   // 담을 때가 아닌 지금의 재고
		if (value < 1) {
			redirect.addFlashAttribute("cartError", "cart.quantity.invalid");
		} else if (value > stock) {
			redirect.addFlashAttribute("cartError", "cart.quantity.overStock");
			redirect.addFlashAttribute("cartErrorArg", String.valueOf(stock));
		} else {
			cart.updateQuantity(bookId, value);
			cartService.update(cart.getCartId(), cart);
		}
		return back;
	}
	
	 @DeleteMapping("/book/{bookId}")  
	  @ResponseStatus(value = HttpStatus.NO_CONTENT)
	   public void removeCartByItem(@PathVariable("bookId") String bookId, HttpServletRequest request) {
		  HttpSession session = request.getSession(true);
	      Cart cart = currentCart(session);
	      
	      Book book = bookService.getBookById(bookId);
	      if(book == null)
	         throw new IllegalArgumentException(new BookIdException(bookId));
	    
	      cart.removeCartItem(new CartItem(book));
	      cartService.update(cart.getCartId(), cart);
	   } 
	
	  @DeleteMapping("/{cartId}") 
	  @ResponseStatus(value = HttpStatus.NO_CONTENT)
	   public void deleteCartList(@PathVariable("cartId") String cartId, HttpSession session) {
		  checkOwnCart(cartId, session);
		  if (cartService.read(cartId) != null)   // 비어 있는(생성 전) 장바구니를 비워도 오류가 나지 않도록
			  cartService.delete(cartId);
	   }

}
