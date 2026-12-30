package com.springboot.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.springboot.domain.Book;

public interface BookService {

	List<Book> getAllBookList();
	List<Book> getBookListByCategory(String category);
	Set<Book> getBookListByFilter(Map<String, List<String>> filter);
	List<Book> getBookPage(String searchType, String keyword, int offset, int limit);
	List<Book> getBookPage(String searchType, String keyword, String sort, int offset, int limit);
	int countBooks(String searchType, String keyword);
	Book getBookById(String bookId);
	void setNewBook(Book book);

	void setUpdateBook(Book book);
	void setDeleteBook(String bookID);
	boolean isOrdered(String bookId);
}
