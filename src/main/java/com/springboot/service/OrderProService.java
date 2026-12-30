package com.springboot.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.springboot.domain.Order;
import com.springboot.repository.OrderProRepository;



@Service
public class OrderProService {
	
	@Autowired
	private OrderProRepository orderProRepository;
	
	public void save(Order order) {
		orderProRepository.save(order);
    }
	
	
	
		
	public Page<Order> listAll(int pageNum, String sortField, String sortDir) {
		 int pageSize = 5;
		 
		Pageable pageable = PageRequest.of(pageNum - 1, pageSize, 
				sortDir.equals("asc") ? Sort.by(sortField).ascending()  : Sort.by(sortField).descending()
		);
	
	
		return orderProRepository.findAll(pageable);
	}
	
	
	

	public Order get(Long id) {
		// 없는 주문이면 "No value present" 대신 알 수 있는 메시지로(공통 오류 처리에서 404)
		return orderProRepository.findById(id)
				.orElseThrow(() -> new java.util.NoSuchElementException("error.order.notFound"));
	}
	
	// 마이페이지: 회원(고객 ID)의 주문, 최근 주문부터
	public java.util.List<Order> getOrdersByCustomer(String customerId) {
		return orderProRepository.findByCustomer_CustomerIdOrderByOrderIdDesc(customerId);
	}

	// 베스트셀러: 도서ID → 판매 수량(많이 팔린 순, 최대 limit 권)
	public java.util.LinkedHashMap<String, Long> getBestSellers(int limit) {
		java.util.LinkedHashMap<String, Long> result = new java.util.LinkedHashMap<>();
		for (Object[] row : orderProRepository.findBestSellers(PageRequest.of(0, limit)))
			result.put((String) row[0], ((Number) row[1]).longValue());
		return result;
	}

	public void delete(Long id) {
		orderProRepository.deleteById(id);
	}

	public void deleteAll() {
		orderProRepository.deleteAll();
	}

}
