package com.springboot.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.ui.ExtendedModelMap;

import com.springboot.domain.Address;
import com.springboot.domain.Book;
import com.springboot.domain.Order;
import com.springboot.domain.OrderItem;
import com.springboot.domain.Shipping;
import com.springboot.exception.BookIdException;
import com.springboot.service.BookService;

/**
 * 컨트롤러 로직 테스트(DB 없이 서비스는 Mockito 가짜 객체로 대체).
 * 실제 DB로는 데이터를 지워야만 확인할 수 있는 동작을 여기서 확인한다.
 */
class ControllerLogicTest {

	// ---------- 주문 화면: 삭제된 도서 ----------

	@Test
	@SuppressWarnings("unchecked")
	void 주문_항목의_도서가_삭제되었으면_삭제된_도서로_표시() {
		BookService bookService = mock(BookService.class);
		Book existing = new Book();
		existing.setBookId("ISBN1234");
		existing.setName("있는 도서");
		when(bookService.getBookById("ISBN1234")).thenReturn(existing);
		when(bookService.getBookById("GONE1")).thenThrow(new BookIdException("GONE1"));

		OrderController controller = new OrderController();
		ReflectionTestUtils.setField(controller, "bookService", bookService);

		Order order = new Order();
		order.getOrderItems().put("ISBN1234", item("ISBN1234", 1, "30000"));
		order.getOrderItems().put("GONE1", item("GONE1", 2, "50000"));   // 2권에 50000원 → 단가 25000

		List<Book> books = (List<Book>) ReflectionTestUtils.invokeMethod(controller, "booksOf", order);

		assertEquals(2, books.size());
		Book deleted = books.stream().filter(b -> "GONE1".equals(b.getBookId())).findFirst().orElseThrow();
		assertEquals("(삭제된 도서)", deleted.getName());
		assertEquals(new BigDecimal("25000"), deleted.getUnitPrice());
		assertSame(existing, books.stream().filter(b -> "ISBN1234".equals(b.getBookId())).findFirst().orElseThrow());
	}

	private OrderItem item(String bookId, int quantity, String totalPrice) {
		OrderItem item = new OrderItem();
		item.setBookId(bookId);
		item.setQuantity(quantity);
		item.setTotalPrice(new BigDecimal(totalPrice));
		return item;
	}

	// ---------- 관리자 주문 수정: 기존 배송·주소 행 유지 ----------

	@Test
	void 주문_수정은_기존_배송_주소_엔티티에_값만_복사() {
		Address savedAddress = new Address();
		savedAddress.setId(20L);
		savedAddress.setCountry("Korea");
		Shipping savedShipping = new Shipping();
		savedShipping.setId(10L);
		savedShipping.setName("이전 이름");
		savedShipping.setAddress(savedAddress);
		Order saved = new Order();
		saved.setShipping(savedShipping);

		// 폼에서 들어온 값(id를 다른 번호로 바꿔 보내도 무시되어야 함)
		Address inputAddress = new Address();
		inputAddress.setId(999L);
		inputAddress.setCountry("Japan");
		inputAddress.setZipcode("100-0001");
		inputAddress.setAddressname("Tokyo");
		inputAddress.setDetailname("1-1");
		Shipping input = new Shipping();
		input.setId(999L);
		input.setName("새 이름");
		input.setDate("2026/12/31");
		input.setAddress(inputAddress);

		new OrderController().copyShipping(input, saved);

		assertSame(savedShipping, saved.getShipping());               // 배송 엔티티 그대로(새 행 아님)
		assertEquals(10L, saved.getShipping().getId());
		assertSame(savedAddress, saved.getShipping().getAddress());   // 주소 엔티티 그대로(새 행 아님)
		assertEquals(20L, saved.getShipping().getAddress().getId());
		assertEquals("새 이름", savedShipping.getName());
		assertEquals("2026/12/31", savedShipping.getDate());
		assertEquals("Japan", savedAddress.getCountry());
		assertEquals("100-0001", savedAddress.getZipcode());
		assertEquals("Tokyo", savedAddress.getAddressname());
		assertEquals("1-1", savedAddress.getDetailname());
	}

	// ---------- 도서 삭제: 주문된 도서는 삭제 불가 ----------

	@Test
	void 주문_내역이_있는_도서는_삭제하지_않음() {
		BookService bookService = mock(BookService.class);
		when(bookService.isOrdered("ISBN1234")).thenReturn(true);
		BookController controller = new BookController();
		ReflectionTestUtils.setField(controller, "bookService", bookService);

		IllegalStateException e = assertThrows(IllegalStateException.class,
				() -> controller.getDeleteBookForm(new ExtendedModelMap(), "ISBN1234"));
		assertEquals("error.book.ordered", e.getMessage());   // 메시지 키(화면에는 언어별 문구)
		verify(bookService, never()).setDeleteBook(anyString());
	}

	@Test
	void 주문_내역이_없는_도서는_삭제() {
		BookService bookService = mock(BookService.class);
		when(bookService.isOrdered("ISBN1235")).thenReturn(false);
		BookController controller = new BookController();
		ReflectionTestUtils.setField(controller, "bookService", bookService);

		assertEquals("redirect:/books", controller.getDeleteBookForm(new ExtendedModelMap(), "ISBN1235"));
		verify(bookService).setDeleteBook("ISBN1235");
	}

	// ---------- 재고 부족 메시지: 언어별 ----------

	@Test
	void 재고_부족_메시지는_현재_언어로() {
		org.springframework.context.support.ResourceBundleMessageSource ms =
				new org.springframework.context.support.ResourceBundleMessageSource();
		ms.setBasename("messages/messages");          // application.properties 와 같은 설정
		ms.setDefaultEncoding("UTF-8");
		ms.setFallbackToSystemLocale(false);
		ms.setAlwaysUseMessageFormat(true);
		OrderController controller = new OrderController();
		ReflectionTestUtils.setField(controller, "messageSource", ms);
		com.springboot.exception.OutOfStockException e = new com.springboot.exception.OutOfStockException("Java Web", 1000);
		try {
			org.springframework.context.i18n.LocaleContextHolder.setLocale(java.util.Locale.KOREA);
			assertEquals("[Java Web] 재고가 부족합니다. 주문 가능한 재고 수 : 1000", controller.stockErrorMessage(e));
			org.springframework.context.i18n.LocaleContextHolder.setLocale(java.util.Locale.ENGLISH);
			assertEquals("Not enough stock for [Java Web]. Available quantity: 1000", controller.stockErrorMessage(e));
			org.springframework.context.i18n.LocaleContextHolder.setLocale(java.util.Locale.JAPANESE);
			assertEquals("[Java Web]の在庫が不足しています。注文可能な在庫数: 1000", controller.stockErrorMessage(e));
		} finally {
			org.springframework.context.i18n.LocaleContextHolder.resetLocaleContext();
		}
	}

	@Test
	void 재고가_부족하면_도서명과_재고_수를_담은_예외() {
		com.springboot.repository.BookRepository repo = mock(com.springboot.repository.BookRepository.class);
		Book book = new Book();
		book.setName("Java Web");
		book.setUnitsInStock(3);
		when(repo.decreaseStock("ISBN1234", 5L)).thenReturn(0);
		when(repo.getBookById("ISBN1234")).thenReturn(book);
		com.springboot.service.OrderServiceImpl service = new com.springboot.service.OrderServiceImpl();
		ReflectionTestUtils.setField(service, "bookRepository", repo);

		com.springboot.exception.OutOfStockException e = assertThrows(com.springboot.exception.OutOfStockException.class,
				() -> service.confirmOrder("ISBN1234", 5L));
		assertEquals("Java Web", e.getBookName());
		assertEquals(3L, e.getUnitsInStock());
	}
}
