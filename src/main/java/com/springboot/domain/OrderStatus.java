package com.springboot.domain;

// 주문 상태: 접수 → 배송 중 → 배송 완료, 또는 취소
// DB 에는 이름(RECEIVED 등) 그대로 저장, 화면 문구는 messages 파일의 order.status.이름
public enum OrderStatus {
	RECEIVED,    // 접수(주문 직후): 회원이 직접 취소할 수 있음
	SHIPPING,    // 배송 중
	DELIVERED,   // 배송 완료
	CANCELLED;   // 취소(재고를 되돌림, 다시 바꿀 수 없음)

	// 화면 문구의 messages 키
	public String getMessageKey() {
		return "order.status." + name();
	}
}
