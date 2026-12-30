package com.springboot.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.domain.Book;
import com.springboot.domain.Order;
import com.springboot.domain.OrderItem;
import com.springboot.repository.BookRepository;
import com.springboot.repository.OrderRepository;
@Service
public class OrderServiceImpl implements OrderService{


	@Autowired
	private BookRepository bookRepository;

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private OrderProService orderProService;


	// 도서 재고 차감: 이전에는 메모리의 Book 객체만 바꿔서 DB 재고가 줄지 않았음
	public void confirmOrder(String bookId, long quantity) {
		int updated = bookRepository.decreaseStock(bookId, quantity);
		if(updated == 0) {   // 재고 부족(또는 도서 없음)
			Book bookById = bookRepository.getBookById(bookId);
			// 도서명과 재고 수를 담아 던지고, 화면 문구는 컨트롤러에서 현재 언어로 만듦
			throw new com.springboot.exception.OutOfStockException(bookById.getName(), bookById.getUnitsInStock());
		}
	}

	// 주문 확정: 모든 도서의 재고 차감 + 주문 저장을 하나의 트랜잭션으로 처리
	// 한 권이라도 재고가 부족하면 예외가 발생해 앞서 차감한 재고와 주문 저장이 모두 취소(롤백)됨
	@Transactional
	public void placeOrder(Order order) {
		for(OrderItem item : order.getOrderItems().values()) {
			confirmOrder(item.getBookId(), item.getQuantity());
		}
		order.setStatus(com.springboot.domain.OrderStatus.RECEIVED);   // 새 주문은 접수 상태
		order.setOrderDate(java.time.LocalDateTime.now());
		orderProService.save(order);
	}

	// 주문 취소: 주문한 수량만큼 재고를 되돌리고 상태를 취소로(이미 취소된 주문은 그대로)
	@Transactional
	public void cancelOrder(Long orderId) {
		Order order = orderProService.get(orderId);
		if (order.getStatus() == com.springboot.domain.OrderStatus.CANCELLED) return;
		for (OrderItem item : order.getOrderItems().values()) {
			bookRepository.increaseStock(item.getBookId(), item.getQuantity());
		}
		order.setStatus(com.springboot.domain.OrderStatus.CANCELLED);
		orderProService.save(order);
	}

	// 관리자 상태 변경: 취소로 바꾸면 cancelOrder(재고 복구), 취소된 주문은 다시 바꿀 수 없음
	@Transactional
	public void changeStatus(Long orderId, com.springboot.domain.OrderStatus status) {
		Order order = orderProService.get(orderId);
		if (order.getStatus() == com.springboot.domain.OrderStatus.CANCELLED)
			throw new IllegalStateException("error.order.alreadyCancelled");
		if (status == com.springboot.domain.OrderStatus.CANCELLED) {
			cancelOrder(orderId);
			return;
		}
		order.setStatus(status);
		orderProService.save(order);
	}

	public void saveOrder(Order order) {
		orderRepository.saveOrder(order);
	  // Long orderId = orderRepository.saveOrder(order);
	  // return orderId;
	}

}
