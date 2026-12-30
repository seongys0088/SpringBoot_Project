package com.springboot.domain;


import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;

import jakarta.persistence.OneToOne;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;


@Getter @Setter
@Entity
@Data			// Getter Setter
//@Builder		// DTO -> Entity화
//@AllArgsConstructor	// 모든 컬럼 생성자 생성
//@NoArgsConstructor	// 기본 생성자
public class Shipping{
	
	 @Id 
	 @GeneratedValue(strategy = GenerationType.IDENTITY)
	 private Long id;
	 

	@NotBlank(message = "성명은 필수 입력 값입니다.")
	@Size(max = 20, message = "성명은 20자 이하로 입력해주세요.")
	private String name;        //배송고객명	
	
	@DateTimeFormat(pattern = "yyyy/MM/dd")
	@NotBlank(message = "배송일은 필수 입력 값입니다.")
	@Pattern(regexp = "^$|^[0-9]{4}/(0[1-9]|1[0-2])/(0[1-9]|[12][0-9]|3[01])$",
	         message = "배송일은 yyyy/mm/dd 형식으로 입력해주세요(예: 2026/12/31).")
	private String date;          //배송일
	// @CreatedDate
	// private LocalDateTime date;
	 
	@Valid                                   // 배송 주소의 각 항목도 함께 검사
	@NotNull(message = "배송 주소를 입력해주세요.")
	@OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id")
	private Address address;   //배송 주소 객체
	
	/*public Shipping() {
		this.address = new Address();
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public Date getDate() {
		return date;
	}
	public void setDate(Date date) {
		this.date = date;
	}
	public Address getAddress() {
		return address;
	}
	public void setAddress(Address address) {
		this.address = address;
	}
	*/
	
}
