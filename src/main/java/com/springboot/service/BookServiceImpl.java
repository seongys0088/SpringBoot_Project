package com.springboot.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.springboot.domain.Book;
import com.springboot.repository.BookRepository;


@Service
public class BookServiceImpl implements BookService {

	@Autowired
	private BookRepository bookRepository;

	public List<Book> getAllBookList() {
		return bookRepository.getAllBookList();
	}
	
	public List<Book> getBookListByCategory(String category) { 
	      List<Book> booksByCategory = bookRepository.getBookListByCategory(category); 
	      return booksByCategory;  
	}	
	
	public Set<Book> getBookListByFilter(Map<String, List<String>> filter) {
	      Set<Book> booksByFilter = bookRepository.getBookListByFilter(filter); 
	      return booksByFilter;
	}
	
	public List<Book> getBookPage(String searchType, String keyword, int offset, int limit) {
		return bookRepository.getBookPage(searchType, keyword, offset, limit);
	}

	public List<Book> getBookPage(String searchType, String keyword, String sort, int offset, int limit) {
		return bookRepository.getBookPage(searchType, keyword, sort, offset, limit);
	}

	public int countBooks(String searchType, String keyword) {
		return bookRepository.countBooks(searchType, keyword);
	}

	public Book getBookById(String bookId) {
	     Book bookById = bookRepository.getBookById(bookId);
	     return bookById;
	}	
	 public void setNewBook(Book book) { 
		    bookRepository.setNewBook(book); 
		 }

	 public void setUpdateBook(Book book) {
	      bookRepository.setUpdateBook(book);
	 }
	 
	 public boolean isOrdered(String bookId) {
		 return bookRepository.isOrdered(bookId);
	 }

	 public void setDeleteBook(String bookID) {
	      bookRepository.setDeleteBook(bookID);
	   }
}
