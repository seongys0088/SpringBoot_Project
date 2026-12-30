package com.springboot.domain;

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
public class Customer {	
	
	@Id 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "고객 ID는 필수 입력 값입니다.")
	@Size(max = 20, message = "고객 ID는 20자 이하로 입력해주세요.")
	@Pattern(regexp = "^[A-Za-z0-9]*$", message = "고객 ID는 영문과 숫자만 입력할 수 있습니다.")
	private String customerId;
	
	@NotBlank(message = "성명은 필수 입력 값입니다.")
	@Size(max = 20, message = "성명은 20자 이하로 입력해주세요.")
	private String name;              //고객명
	    
	@NotBlank(message = "전화번호는 필수 입력 값입니다.")
	@Size(max = 15, message = "전화번호는 15자리 이하로 입력해주세요.")
	@Pattern(regexp = "^[0-9]*$", message = "전화번호는 숫자만 입력해주세요(하이픈 - 제외).")
	private String phone;             //고객전화번호
	
	
	
	@Valid                                   // 주소의 각 항목도 함께 검사
	@NotNull(message = "주소를 입력해주세요.")
	@OneToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "address_id")
	private Address address;
	
	
}
