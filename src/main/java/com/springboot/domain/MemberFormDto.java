package com.springboot.domain;


import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Getter @Setter
public class MemberFormDto {

	@NotBlank(message = "아이디는 필수 입력 값입니다.")
	@Size(max = 20, message = "아이디는 20자 이하로 입력해주세요.")   // 게시판 writerid 컬럼 길이(20)와 동일
	@Pattern(regexp = "^[A-Za-z0-9]+$", message = "아이디는 영문과 숫자만 입력할 수 있습니다.")
	 private String memberId;
	 
	
	 @NotEmpty(message = "비밀번호는 필수 입력 값입니다.")
    @Length(min=8, max=16, message = "비밀번호는 8자 이상, 16자 이하로 입력해주세요")
    // 영문과 숫자를 각각 1개 이상 포함하고, 영문·숫자만 사용(특수문자 불가)
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*[0-9])[A-Za-z0-9]+$",
             message = "비밀번호는 영문과 숫자를 모두 포함해야 하며, 영문과 숫자만 사용할 수 있습니다.")
    private String password;
	
	
	@NotBlank(message = "이름은 필수 입력 값입니다.")
	@Size(max = 20, message = "이름은 20자 이하로 입력해주세요.")   // 게시판 작성자(writer) 길이(20)와 동일
    private String name;

	@NotBlank(message = "연락처는 필수 입력 값입니다.")
	@Pattern(regexp = "^[0-9]*$", message = "연락처는 숫자만 입력해주세요(하이픈 - 제외).")
    private String phone;
	
    @NotEmpty(message = "이메일은 필수 입력 값입니다.")
    // 기본 @Email은 user@example(최상위 도메인 없음), 한글 아이디 등도 통과시키므로 정규식을 함께 적용
    // 아이디: 영문·숫자·. _ % + -, 도메인: 영문·숫자·-, 끝은 2자 이상의 영문(.com, .kr 등)
    // 빈 값(^$)은 형식 검사에서 제외하고 @NotEmpty의 필수 입력 메시지만 표시
    @Email(regexp = "^$|^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$",
           message = "이메일 형식으로 입력해주세요. (예: user@example.com)")
    private String email;

   
    @NotBlank(message = "주소는 필수 입력 값입니다.")          // 공백만 입력한 경우도 막음
    @Size(max = 100, message = "주소는 100자 이하로 입력해주세요.")
    private String address;

    // 비밀번호 확인: 컨트롤러에서 password와 같은지 검사(DB에는 저장하지 않음)
    private String passwordConfirm;
}