package com.springboot.service;

import com.springboot.domain.Order;

public interface  OrderService {
	
	 void confirmOrder(String  bookId, long quantity);
	 void saveOrder(Order order);
	 void placeOrder(Order order);   // 재고 차감 + 주문 저장(트랜잭션)
	 void cancelOrder(Long orderId);   // 주문 취소(재고 복구)
	 void changeStatus(Long orderId, com.springboot.domain.OrderStatus status);   // 관리자 상태 변경

}
