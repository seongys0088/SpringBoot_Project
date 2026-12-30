package com.springboot.validator;

import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.Errors;
import org.springframework.validation.SmartValidator;
import org.springframework.validation.Validator;
import com.springboot.domain.Book;
import jakarta.validation.ConstraintViolation;

// SmartValidator: @Validated에 지정한 검사 그룹(OnCreate 등)을 전달받아 해당 그룹만 검사
public class BookValidator implements SmartValidator {

	@Autowired
	private jakarta.validation.Validator  beanValidator;	
	
	public Set<Validator> springValidators;	

	public BookValidator() { 
	      springValidators = new HashSet<Validator>();		      
	 }
	
	public void setSpringValidators(Set<Validator> springValidators) {
		
	      this.springValidators = springValidators;
	   } 
	
	@Override
	public boolean supports(Class<?> clazz) {
		// TODO Auto-generated method stub
		return Book.class.isAssignableFrom(clazz);
	}

	@Override
	public void validate(Object target, Errors errors) {
		validate(target, errors, new Object[0]);   // 그룹 지정이 없으면 기본(Default) 그룹
	}

	@Override
	public void validate(Object target, Errors errors, Object... validationHints) {
		Class<?>[] groups = java.util.Arrays.stream(validationHints)
				.filter(Class.class::isInstance).map(Class.class::cast).toArray(Class<?>[]::new);
		Set<ConstraintViolation<Object>> violations = beanValidator.validate(target, groups);

		for (ConstraintViolation<Object> violation : violations) {
			String propertyPath = violation.getPropertyPath().toString();
			String message = violation.getMessage();
			errors.rejectValue(propertyPath, "", message);
			
			
		}
		// 재고 규칙(UnitsInStockValidator: "가격 10000원 이상은 99개 이상 등록 불가")은 등록 전용
		// → 수정에도 적용하면 book.sql 기본 도서(가격 25000~30000, 재고 1000)를 재고를 줄이지 않고는 수정할 수 없음
		if (java.util.Arrays.asList(groups).contains(OnCreate.class)) {
			for (Validator validator : springValidators) {
					validator.validate(target, errors);
			}
		}		
	}	
}


