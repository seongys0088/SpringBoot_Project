package com.springboot.domain;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// 리뷰 입력 폼: 별점과 내용만 받음(도서·작성자는 서버에서 정함)
@Getter
@Setter
@NoArgsConstructor
public class ReviewFormDto {

	// 메시지는 언어별 messages 파일의 키(화면에서 #{...} 로 표시)
	@NotNull(message = "error.review.rating")
	@Min(value = 1, message = "error.review.rating")
	@Max(value = 5, message = "error.review.rating")
	private Integer rating;

	@NotBlank(message = "error.review.blank")
	@Size(max = 500, message = "error.review.size")
	private String content;
}
