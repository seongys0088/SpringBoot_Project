package com.springboot.repository;


import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.springboot.domain.Order;

@Repository
public interface OrderProRepository extends JpaRepository<Order, Long> {

	// 마이페이지: 한 회원(고객 ID = 회원 아이디)의 주문, 최근 주문부터
	List<Order> findByCustomer_CustomerIdOrderByOrderIdDesc(String customerId);

	// 메인 화면 베스트셀러: 취소되지 않은 주문의 도서별 판매 수량 합계, 많이 팔린 순 [도서ID, 수량 합계]
	// (상태가 추가되기 전 주문은 status 가 비어 있으므로 IS NULL 도 포함)
	@Query("SELECT i.bookId, SUM(i.quantity) FROM Order o JOIN o.orderItems i"
			+ " WHERE o.status IS NULL OR o.status <> com.springboot.domain.OrderStatus.CANCELLED"
			+ " GROUP BY i.bookId ORDER BY SUM(i.quantity) DESC, i.bookId")
	List<Object[]> findBestSellers(Pageable pageable);
}
