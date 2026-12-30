package com.springboot.validator;

import java.beans.PropertyEditorSupport;

/**
 * 입력값 앞뒤의 모든 공백 문자를 제거하는 프로퍼티 에디터.
 *
 * @NotBlank는 일반 공백·탭·전각 공백은 공백으로 보지만 NBSP(줄바꿈 없는 공백,
 * 웹 페이지 등에서 복사해 붙여넣을 때 섞임)는 공백으로 보지 않아 NBSP만 입력해도 통과한다.
 * 검사 전에 유니코드 공백(\p{Z})까지 앞뒤에서 지워 공백만 입력한 값이 빈 값이 되도록 한다.
 * (가운데에 있는 공백은 그대로 둠)
 *
 * 사용: 컨트롤러의 @InitBinder에서 필요한 필드에만 등록
 *   binder.registerCustomEditor(String.class, "name", new UnicodeTrimEditor());
 */
public class UnicodeTrimEditor extends PropertyEditorSupport {

	@Override
	public void setAsText(String text) {
		setValue(text == null ? null : text.replaceAll("^[\\s\\p{Z}]+|[\\s\\p{Z}]+$", ""));
	}
}
