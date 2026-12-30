package com.springboot.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.util.Map;
import java.util.HashMap;


import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import lombok.Data;


@Entity
@Table(name = "orders")
@Data
public class Order{	
	
	@Id @GeneratedValue//(strategy = GenerationType.IDENTITY)
	private Long orderId;                   //주문ID		
			
	@OneToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "customer_id")
	private Customer customer;            //고객 객체	
	
	@Valid   // 관리자 주문 수정(/order/save)에서 배송 정보 검사
	@OneToOne(cascade = CascadeType.ALL)	
	@JoinColumn(name = "shipping_id")
	private Shipping shipping;             //배송지 객체	
	
	
	
	@OneToMany(cascade = CascadeType.ALL)
	@JoinColumn(name = "order_order_id")
	private Map<String,OrderItem> orderItems =new HashMap<>();
	
	private BigDecimal grandTotal; //주문 총 금액	

	// 주문 상태(새 주문은 접수). 상태가 추가되기 전에 저장된 주문은 DB 값이 비어 있으므로 getStatus() 에서 접수로 봄
	@Enumerated(EnumType.STRING)
	@Column(length = 20)
	private OrderStatus status = OrderStatus.RECEIVED;

	// 주문 일시(주문 확정 시 OrderServiceImpl.placeOrder 에서 기록, 이전 주문은 비어 있을 수 있음)
	private LocalDateTime orderDate;

	public OrderStatus getStatus() {
		return status == null ? OrderStatus.RECEIVED : status;
	}

	// 회원이 직접 취소할 수 있는 상태인지(접수 상태일 때만)
	public boolean isCancelable() {
		return getStatus() == OrderStatus.RECEIVED;
	}
	
	

}
