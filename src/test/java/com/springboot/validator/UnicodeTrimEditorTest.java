package com.springboot.validator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

/** 입력값 앞뒤 공백 제거(UnicodeTrimEditor) 테스트 */
class UnicodeTrimEditorTest {

	private String trim(String text) {
		UnicodeTrimEditor editor = new UnicodeTrimEditor();
		editor.setAsText(text);
		return (String) editor.getValue();
	}

	@Test
	void 일반_공백_탭_줄바꿈을_앞뒤에서_제거() {
		assertEquals("홍길동", trim("  \t홍길동\n "));
	}

	@Test
	void NBSP와_전각_공백도_제거() {
		assertEquals("홍길동", trim(" 　홍길동 "));
	}

	@Test
	void 공백만_입력하면_빈_값() {
		assertEquals("", trim("  　\t"));
	}

	@Test
	void 가운데_공백과_줄바꿈은_유지() {
		assertEquals("홍 길동\n  둘째 줄", trim(" 홍 길동\n  둘째 줄 "));
	}

	@Test
	void null은_null() {
		assertNull(trim(null));
	}
}
