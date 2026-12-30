package com.springboot.repository;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.springboot.domain.Book;

public interface BookRepository {

	List<Book> getAllBookList();
	List<Book> getBookListByCategory(String category); 
	Set<Book> getBookListByFilter(Map<String, List<String>> filter); 
	List<Book> getBookPage(String searchType, String keyword, int offset, int limit);   // 검색(키워드 없으면 전체) 결과 한 페이지
	List<Book> getBookPage(String searchType, String keyword, String sort, int offset, int limit);   // 정렬 지정(default/latest/priceAsc/priceDesc/name)
	int countBooks(String searchType, String keyword);   // 검색(키워드 없으면 전체) 결과 수
	Book getBookById(String bookId);
	void setNewBook(Book book);
	void setUpdateBook(Book book);	
	void setDeleteBook(String bookID); 
	boolean isOrdered(String bookId);   // 주문 내역에 쓰인 도서인지
	int decreaseStock(String bookId, long quantity);   // 주문 시 재고 차감(차감된 행 수 반환)
	int increaseStock(String bookId, long quantity);   // 주문 취소 시 재고 되돌리기
}
