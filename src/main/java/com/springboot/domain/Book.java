package com.springboot.domain;

import java.math.BigDecimal;

import org.springframework.web.multipart.MultipartFile;

import com.springboot.validator.BookId;
import com.springboot.validator.OnCreate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

@Data 
public class Book  implements Serializable {
	
	private static final long serialVersionUID = -7715651009026349175L;
	@BookId(groups = OnCreate.class)   // 도서ID 중복 검사는 등록할 때만(수정 시 자기 자신이 걸리지 않도록)
	@Size(max=10, message="{Size.book.bookId}")   // DB b_bookId VARCHAR(10)
	@Pattern(regexp="ISBN[1-9]+", message="{Pattern.book.bookId}")	
	
	private String bookId; //도서ID
	
	@Size(min=4, max=50, message="{Size.book.name}")	
	private String name; // 도서명
	
	@Min(value=0, message="{Min.book.unitPrice}")	
	@Digits(integer=8, fraction=0, message="{Digits.book.unitPrice}")   // DB b_unitPrice INTEGER: 소수점 없이 정수만	
	@NotNull(message="{NotNull.book.unitPrice}")	
	
	private BigDecimal unitPrice; // 가격	
	
	@NotBlank(message="{NotBlank.book.author}")
	@Size(max=50, message="{Size.book.author}")   // DB b_author VARCHAR(50)
	private String author; // 저자	

	
	private String description; // 설명	
	
	@NotBlank(message="{NotBlank.book.publisher}")
	@Size(max=20, message="{Size.book.publisher}")   // DB b_publisher VARCHAR(20)
	private String publisher; // 출판사	
	
	@NotBlank(message="{NotBlank.book.category}")
	@Size(max=20, message="{Size.book.category}")   // DB b_category VARCHAR(20)
	private String category; // 분류	
	
	private long unitsInStock; // 재고수	
	
	@Size(max=20, message="{Size.book.releaseDate}")   // DB b_releaseDate VARCHAR(20)
	private String releaseDate; // 출판일	
	
	private String condition; // 상태 : 신규도서/E-Book/중고도서	

	private String fileName; //도서 이미지 파일	
	
	private MultipartFile bookImage;  //도서 이미지
/*
	public Book() {
		super();
	}

	
	public String getBookId() {
		return bookId;
	}

	public void setBookId(String bookId) {
		this.bookId = bookId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(int unitPrice) {
		this.unitPrice = unitPrice;
	}

	public String getAuthor() {
		return author;
	}

	public void setAuthor(String author) {
		this.author = author;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getPublisher() {
		return publisher;
	}

	public void setPublisher(String publisher) {
		this.publisher = publisher;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public long getUnitsInStock() {
		return unitsInStock;
	}

	public void setUnitsInStock(long unitsInStock) {
		this.unitsInStock = unitsInStock;
	}

	public String getReleaseDate() {
		return releaseDate;
	}

	public void setReleaseDate(String releaseDate) {
		this.releaseDate = releaseDate;
	}

	public String getCondition() {
		return condition;
	}

	public void setCondition(String condition) {
		this.condition = condition;
	}
*/
}
