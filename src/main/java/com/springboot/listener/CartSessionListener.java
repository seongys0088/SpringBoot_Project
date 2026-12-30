package com.springboot.listener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.springboot.controller.CartController;
import com.springboot.service.CartService;

import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

/**
 * 세션이 끝날 때(로그아웃, 주문 완료·취소, 세션 만료) 그 세션의 장바구니를 메모리에서 삭제.
 *
 * 장바구니는 메모리 저장소(CartRepositoryImpl)에 보관되는데, 세션이 끝난 뒤에는 다시 쓸 방법이 없는데도
 * 지워지지 않고 서버가 켜져 있는 동안 계속 쌓였음.
 * (로그인 시 세션 ID만 바뀌는 경우는 세션이 끝나는 것이 아니므로 장바구니가 유지됨)
 */
@Component
public class CartSessionListener implements HttpSessionListener {

	@Autowired
	private CartService cartService;

	@Override
	public void sessionDestroyed(HttpSessionEvent event) {
		Object cartId = event.getSession().getAttribute(CartController.CART_ID);
		if (cartId instanceof String id && cartService.read(id) != null) {
			cartService.delete(id);
		}
	}
}
