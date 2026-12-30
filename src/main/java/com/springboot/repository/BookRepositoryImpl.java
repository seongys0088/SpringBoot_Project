package com.springboot.repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.springboot.domain.Book;
import com.springboot.exception.BookIdException;

@Repository
public class BookRepositoryImpl implements BookRepository {
	
	
	@Autowired 
	private JdbcTemplate jdbcTemplate; 	
	
	
	public List<Book> getAllBookList() {
		String sql = "SELECT * FROM book"; 
	    List<Book> listOfBooks = jdbcTemplate.query(sql, new BookRowMapper());
			
		/*List<Book> listOfBooks = new ArrayList<>();
		List<Map<String, Object>> rows = this.jdbcTemplate.queryForList(sql);			
		for (Map<String, Object> row : rows) {
		   Book book = new Book();
		   book.setBookId((String)row.get("b_bookId"));
		   book.setName((String)row.get("b_name"));
		   book.setUnitPrice(new BigDecimal((Integer)row.get("b_unitPrice")));
		   book.setAuthor((String)row.get("b_author"));
		   book.setDescription((String)row.get("b_description"));
		   book.setPublisher((String)row.get("b_publisher"));
		   book.setCategory((String)row.get("b_category"));
		   book.setUnitsInStock(new Long((String)row.get("b_unitsInStock")));   
		   book.setReleaseDate((String)row.get("b_releaseDate"));
		   book.setCondition((String)row.get("b_condition"));
		   book.setFileName((String)row.get("b_fileName"));
		   listOfBooks.add(book);	    
		}  
			*/
		return listOfBooks;
	
	}
	
	
	
	public List<Book> getBookListByCategory(String category) { 
	      List<Book> booksByCategory = new ArrayList<Book>(); 
	      // 입력값을 SQL에 직접 붙이면 SQL 인젝션이 가능하므로 ? 파라미터로 전달
	      String sql = "SELECT * FROM book where b_category LIKE ?"; 
	      booksByCategory = jdbcTemplate.query(sql, new BookRowMapper(), "%" + category + "%");
	      
	    /*  List<Map<String, Object>> rows = this.jdbcTemplate.queryForList(sql);	
	      for (Map<String, Object> row : rows) {
	         Book book = new Book();
	         book.setBookId((String)row.get("b_bookId"));
	         book.setName((String)row.get("b_name"));
	         book.setUnitPrice(new BigDecimal((Integer)row.get("b_unitPrice")));
	         book.setAuthor((String)row.get("b_author"));
	         book.setDescription((String)row.get("b_description"));
	         book.setPublisher((String)row.get("b_publisher"));
	         book.setCategory((String)row.get("b_category"));
	         book.setUnitsInStock(new Long((String)row.get("b_unitsInStock")));
	     
	         book.setReleaseDate((String)row.get("b_releaseDate"));
	         book.setCondition((String)row.get("b_condition"));
	         book.setFileName((String)row.get("b_fileName"));
	         booksByCategory.add(book);	    
	      }
	      */
	      return booksByCategory;
	}
	
	
	public Set<Book> getBookListByFilter(Map<String, List<String>> filter) {
		Set<Book> booksByPublisher = new HashSet<Book>();
		Set<Book> booksByCategory = new HashSet<Book>();

		Set<String> booksByFilter = filter.keySet();

		if (booksByFilter.contains("publisher")) {
			for (int j = 0; j < filter.get("publisher").size(); j++) { 
				 String pubisherName = filter.get("publisher").get(j); 
				 String sql = "SELECT * FROM book where b_publisher LIKE ?"; 
				 List<Book> book = jdbcTemplate.query(sql, new BookRowMapper(), "%" + pubisherName + "%");
			     booksByPublisher.addAll(book);
			}
		}

		if (booksByFilter.contains("category")) { 
			for (int i = 0; i < filter.get("category").size(); i++) { 
				String category = filter.get("category").get(i); 
				String sql = "SELECT * FROM book where b_category LIKE ?"; 				
				List<Book> list = jdbcTemplate.query(sql, new BookRowMapper(), "%" + category + "%");
				booksByCategory.addAll(list); 
			}
		} 

		booksByCategory.retainAll(booksByPublisher); 
		return booksByCategory; 
	   }
	
	
	
	// 검색 종류별 검색할 컬럼(목록에 있는 값만 SQL에 넣으므로 SQL 인젝션 불가, 키워드는 ? 파라미터로 전달)
	private static final Map<String, String[]> SEARCH_COLUMNS = Map.of(
			"name", new String[] {"b_name"},
			"author", new String[] {"b_author"},
			"publisher", new String[] {"b_publisher"},
			"all", new String[] {"b_name", "b_author", "b_publisher", "b_description"});

	// 검색 조건(WHERE 절)을 sql 에 붙이고 ? 에 넣을 값을 params 에 담음(키워드가 비어 있으면 조건 없음 = 전체)
	private void appendSearchWhere(StringBuilder sql, List<Object> params, String searchType, String keyword) {
		if (keyword == null || keyword.isBlank()) return;
		String[] columns = SEARCH_COLUMNS.getOrDefault(searchType, SEARCH_COLUMNS.get("all"));
		// % _ \ 는 LIKE 특수문자이므로 글자 그대로 검색되도록 이스케이프
		String pattern = "%" + keyword.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
		sql.append(" WHERE ");
		for (int i = 0; i < columns.length; i++) {
			if (i > 0) sql.append(" OR ");
			sql.append(columns[i]).append(" LIKE ?");
			params.add(pattern);
		}
	}

	// 정렬 종류별 ORDER BY(목록에 있는 값만 SQL에 넣음). 같은 값이면 도서ID 순으로 순서를 고정
	private static final Map<String, String> SORT_ORDERS = Map.of(
			"default", "b_bookId",
			"latest", "b_releaseDate DESC, b_bookId",
			"priceAsc", "b_unitPrice ASC, b_bookId",
			"priceDesc", "b_unitPrice DESC, b_bookId",
			"name", "b_name ASC, b_bookId");

	// 검색 결과(또는 전체) 중 한 페이지 분량만 조회: 도서ID 순으로 offset 번째부터 limit 개
	public List<Book> getBookPage(String searchType, String keyword, int offset, int limit) {
		return getBookPage(searchType, keyword, "default", offset, limit);
	}

	// 정렬(sort: default/latest/priceAsc/priceDesc/name, 그 외는 default)을 지정해 한 페이지 조회
	public List<Book> getBookPage(String searchType, String keyword, String sort, int offset, int limit) {
		StringBuilder sql = new StringBuilder("SELECT * FROM book");
		List<Object> params = new ArrayList<>();
		appendSearchWhere(sql, params, searchType, keyword);
		sql.append(" ORDER BY ").append(SORT_ORDERS.getOrDefault(sort, SORT_ORDERS.get("default"))).append(" LIMIT ? OFFSET ?");
		params.add(limit);
		params.add(offset);
		return jdbcTemplate.query(sql.toString(), new BookRowMapper(), params.toArray());
	}

	// 검색 결과(또는 전체) 도서 수: 전체 페이지 수 계산용
	public int countBooks(String searchType, String keyword) {
		StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM book");
		List<Object> params = new ArrayList<>();
		appendSearchWhere(sql, params, searchType, keyword);
		Integer count = jdbcTemplate.queryForObject(sql.toString(), Integer.class, params.toArray());
		return count == null ? 0 : count;
	}

	public Book getBookById(String bookId) {
		Book bookInfo = null;
		String sql = "SELECT count(*) FROM book where b_bookId=?"; 
		int rowCount = jdbcTemplate.queryForObject(sql, Integer.class, bookId);
		if (rowCount != 0) {
		    sql = "SELECT * FROM book where b_bookId=?";  
		    bookInfo = jdbcTemplate.queryForObject(sql, new BookRowMapper(),bookId ); 
		}
		if (bookInfo== null)
			throw new BookIdException(bookId);
	
	     return bookInfo;
	  }	 
	
	
	
	public void setNewBook(Book book) { 
		String SQL = "INSERT INTO book (b_bookId, b_name, b_unitPrice, b_author, b_description, b_publisher, b_category, b_unitsInStock, b_releaseDate,b_condition, b_fileName) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

		jdbcTemplate.update(SQL, book.getBookId(), book.getName(), book.getUnitPrice(), book.getAuthor(),
			book.getDescription(), book.getPublisher(), book.getCategory(), book.getUnitsInStock(),
			book.getReleaseDate(), book.getCondition(), book.getFileName());		
	} 
	
	public void setUpdateBook(Book book) { 
		if (book.getFileName() != null) {
			String SQL = "UPDATE Book SET b_name = ?, b_unitPrice = ?, b_author = ?, b_description = ?, b_publisher = ?, b_category = ?, b_unitsInStock = ?,b_releaseDate = ?, b_condition = ?, b_fileName = ?  where b_bookId = ? ";
			jdbcTemplate.update(SQL, book.getName(), book.getUnitPrice(), book.getAuthor(), book.getDescription(),
				book.getPublisher(), book.getCategory(), book.getUnitsInStock(), book.getReleaseDate(),
				book.getCondition(), book.getFileName(), book.getBookId());
			} else if (book.getFileName() == null) {
			String SQL = "UPDATE Book SET b_name = ?, b_unitPrice = ?, b_author = ?, b_description = ?, b_publisher = ?, b_category = ?, b_unitsInStock = ?, b_releaseDate = ?, b_condition = ?  where b_bookId = ? ";
			jdbcTemplate.update(SQL, book.getName(), book.getUnitPrice(), book.getAuthor(), book.getDescription(),
				book.getPublisher(), book.getCategory(), book.getUnitsInStock(), book.getReleaseDate(),
				book.getCondition(), book.getBookId());
			}
		} 
	
	 // 재고가 주문 수량 이상일 때만 차감: 확인과 차감을 하나의 UPDATE로 처리해 동시 주문에도 음수 재고 방지
	 public int decreaseStock(String bookId, long quantity) {
		 String SQL = "UPDATE book SET b_unitsInStock = b_unitsInStock - ? WHERE b_bookId = ? AND b_unitsInStock >= ?";
		 return jdbcTemplate.update(SQL, quantity, bookId, quantity);
	 }

	 // 주문 취소 시 재고 되돌리기(되돌린 행 수 반환, 도서가 없으면 0)
	 public int increaseStock(String bookId, long quantity) {
		 return jdbcTemplate.update("UPDATE book SET b_unitsInStock = b_unitsInStock + ? WHERE b_bookId = ?", quantity, bookId);
	 }

	 // 주문 항목(order_item)에 이 도서가 있는지: 있으면 삭제하지 않음(주문 상세에서 도서 정보를 보여줘야 하므로)
	 public boolean isOrdered(String bookId) {
		 Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM order_item WHERE book_id = ?", Integer.class, bookId);
		 return count != null && count > 0;
	 }

	 public void setDeleteBook(String bookID) { 
	      jdbcTemplate.update("DELETE FROM review WHERE book_id = ?", bookID);   // 그 도서의 리뷰 먼저 삭제
	      String SQL = "DELETE from Book where b_bookId = ? "; 
	     jdbcTemplate.update(SQL, bookID);
	   }

}
