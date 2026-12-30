package com.springboot.repository;

import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Repository;
import com.springboot.domain.Cart;

@Repository
public class CartRepositoryImpl implements CartRepository{
	
	private Map<String, Cart> listOfCarts;
	

	public CartRepositoryImpl() {
		listOfCarts = new java.util.concurrent.ConcurrentHashMap<String,Cart>();   // 여러 사용자가 동시에 사용해도 안전하도록		
	}
	
	
	public Cart create(Cart cart) {
		if(listOfCarts.keySet().contains(cart.getCartId())) {
			throw new IllegalArgumentException(String.format("장바구니를 생성할 수 없습니다. 장바구니 id(%s)가 존재합니다",	cart.getCartId()));			
		}

		listOfCarts.put(cart.getCartId(), cart);
		return cart;
	}
	
	
	public Cart read(String cartId) {
		return listOfCarts.get(cartId);
	}
	
	public void update(String cartId, Cart cart) {
		if(!listOfCarts.keySet().contains(cartId)) {
			throw new IllegalArgumentException(String.format("장바구니 목록을 갱신할 수 없습니다. 장바구니 id(%s)가 존재하지 않습니다",cartId));
		}
		listOfCarts.put(cartId, cart);
		System.out.println("장바구니  "+  cart);
	}    
	
	 public void delete(String cartId) {
	       if(!listOfCarts.keySet().contains(cartId)) {
	         throw new IllegalArgumentException(String.format("장바구니 목록을 삭제할 수 없습니다. 장바구니 id(%s)가 존재하지 않습니다",cartId));
	       }
	       listOfCarts.remove(cartId);
	   }

}
