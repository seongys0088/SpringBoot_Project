package com.springboot.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// 댓글 입력 폼: 내용만 받음(작성자·게시글은 서버에서 정함)
@Getter
@Setter
@NoArgsConstructor
public class CommentFormDto {

	// 메시지는 언어별 messages 파일의 키(화면에서 #{...} 로 표시)
	@NotBlank(message = "error.comment.blank")
	@Size(max = 500, message = "error.comment.size")
	private String content;
}
