package com.springboot.exception;

/**
 * 주문 확정 시 재고 부족.
 * 화면 문구는 언어별 messages 파일의 error.order.outOfStock 키({0}=도서명, {1}=주문 가능한 재고 수)로 만든다.
 * (이전에는 한국어 문장을 예외 메시지로 바로 만들어 영어·일본어 화면에서도 한국어로 표시됨)
 */
public class OutOfStockException extends IllegalArgumentException {

	private static final long serialVersionUID = 1L;

	public static final String MESSAGE_KEY = "error.order.outOfStock";

	private final String bookName;
	private final long unitsInStock;

	public OutOfStockException(String bookName, long unitsInStock) {
		// 로그 등에서 보이는 기본 메시지(한국어)
		super("[" + bookName + "] 재고가 부족합니다. 주문 가능한 재고 수 : " + unitsInStock);
		this.bookName = bookName;
		this.unitsInStock = unitsInStock;
	}

	public String getBookName() {
		return bookName;
	}

	public long getUnitsInStock() {
		return unitsInStock;
	}

	/** 메시지 인자: 재고 수는 1,000 처럼 자릿수 구분 없이 그대로 표시되도록 문자열로 전달 */
	public Object[] getMessageArgs() {
		return new Object[] { bookName, String.valueOf(unitsInStock) };
	}
}
