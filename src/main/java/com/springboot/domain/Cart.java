package com.springboot.domain;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import lombok.Data;
import lombok.ToString;
import java.io.Serializable;
@Data 
@ToString
//@Entity
public class Cart implements Serializable {	
	
	private static final long serialVersionUID = 2155125089108199199L;
	
	
   	private String cartId;
   
	
	private Map<String,CartItem> cartItems;
    
	private BigDecimal grandTotal;
	
	
	public Cart() {
		cartItems = new HashMap<String, CartItem>();
		grandTotal = new BigDecimal(0);
	}

	public Cart(String cartId) {
		this();
		this.cartId = cartId;
	}
/*
	public String getCartId() {
		return cartId;
	}

	public void setCartId(String cartId) {
		this.cartId = cartId;
	}

	public Map<String, CartItem> getCartItems() {
		return cartItems;
	}

	public void setCartItems(Map<String, CartItem> cartItems) {
		this.cartItems = cartItems;
	}

	public BigDecimal getGrandTotal() {
		return grandTotal;
	}
	*/
	
	public void addCartItem(CartItem item) {
	     String bookId = item.getBook().getBookId(); 

		 if(cartItems.containsKey(bookId)) {   
			 CartItem cartItem = cartItems.get(bookId);
			 cartItem.setQuantity(cartItem.getQuantity()+item.getQuantity()); 
			 cartItems.put(bookId, cartItem); 
		 } else {
			 cartItems.put(bookId, item);  
		 }
		 updateGrandTotal(); 
	}
	
	public void removeCartItem(CartItem item) {
		String bookId = item.getBook().getBookId();
		cartItems.remove(bookId);
		updateGrandTotal();
	}
	
	// 장바구니 화면에서 수량 변경(검사는 컨트롤러에서). 담겨 있지 않은 도서면 false
	public boolean updateQuantity(String bookId, int quantity) {
		CartItem item = cartItems.get(bookId);
		if (item == null) return false;
		item.setQuantity(quantity);
		updateGrandTotal();
		return true;
	}

	public void updateGrandTotal() {
		grandTotal= new BigDecimal(0);
		for(CartItem item : cartItems.values()){
			grandTotal = grandTotal.add(item.getTotalPrice());
		}
	}
}
