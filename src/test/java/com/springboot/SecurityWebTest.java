package com.springboot;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.hamcrest.Matchers.containsString;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 보안 동작 테스트(실제 앱 설정 + 실제 DB 연결).
 * DB 데이터가 바뀌지 않도록 "거부되는 요청"과 "없는 ID"만 사용한다.
 * (MockMvc는 context-path(/BookMarket) 없이 주소를 사용)
 */
@SpringBootTest
@AutoConfigureMockMvc
class SecurityWebTest {

	@Autowired
	private MockMvc mockMvc;

	// ---------- CSRF ----------

	@Test
	void 토큰_없는_로그인은_거부() throws Exception {
		mockMvc.perform(post("/login").param("username", "Admin").param("password", "wrong"))
				.andExpect(status().isForbidden());
	}

	@Test
	void 토큰_없는_도서_삭제는_거부() throws Exception {
		mockMvc.perform(post("/books/delete").param("id", "NO_SUCH_TEST_BOOK")
				.with(user("Admin").roles("ADMIN")))
				.andExpect(status().isForbidden());
	}

	@Test
	void 토큰_없는_주문_삭제는_거부() throws Exception {
		mockMvc.perform(post("/order/delete/999999999").with(user("Admin").roles("ADMIN")))
				.andExpect(status().isForbidden());
	}

	// ---------- GET 으로는 삭제 불가 ----------

	@Test
	void GET_주문_삭제는_405() throws Exception {
		mockMvc.perform(get("/order/delete/999999999").with(user("Admin").roles("ADMIN")))
				.andExpect(status().isMethodNotAllowed());
	}

	@Test
	void GET_게시글_삭제는_405() throws Exception {
		mockMvc.perform(get("/board/delete/999999999").with(user("Admin").roles("ADMIN")))
				.andExpect(status().isMethodNotAllowed());
	}

	// ---------- 권한 ----------

	@Test
	void 비로그인은_주문_목록을_볼_수_없음() throws Exception {
		mockMvc.perform(get("/order/list"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login"));
	}

	@Test
	void 일반_회원은_도서_등록_화면을_볼_수_없음() throws Exception {
		mockMvc.perform(get("/books/add").with(user("someone").roles("USER")))
				.andExpect(status().isForbidden());
	}

	@Test
	void 다른_회원의_정보_수정_화면은_거부() throws Exception {
		mockMvc.perform(get("/members/update/Admin").with(user("someone").roles("USER")))
				.andExpect(status().isForbidden());
	}

	// ---------- 장바구니 ----------

	@Test
	void 장바구니_번호는_세션_ID와_다름() throws Exception {
		MockHttpSession session = new MockHttpSession();
		String location = mockMvc.perform(get("/cart").session(session))
				.andExpect(status().is3xxRedirection())
				.andReturn().getResponse().getRedirectedUrl();
		assertTrue(location.startsWith("/cart/"));
		assertNotEquals("/cart/" + session.getId(), location);
	}

	@Test
	void 남의_장바구니는_볼_수_없음() throws Exception {
		mockMvc.perform(get("/cart/not-my-cart")).andExpect(status().isForbidden());
	}

	@Test
	void 남의_장바구니는_비울_수_없음() throws Exception {
		mockMvc.perform(post("/cart/not-my-cart").param("_method", "delete").with(csrf()))
				.andExpect(status().isForbidden());
	}

	// ---------- 목록 페이지 ----------

	@Test
	void 게시판_페이지는_정렬값_없이도_열림() throws Exception {
		mockMvc.perform(get("/board/page")).andExpect(status().isOk());
		mockMvc.perform(get("/board/page").param("sortField", "bogus").param("pageNum", "-1"))
				.andExpect(status().isOk());
	}

	// ---------- 없는 대상 / 다국어 ----------

	@Test
	void 없는_게시글_주문_도서는_404() throws Exception {
		mockMvc.perform(get("/board/view/999999999")).andExpect(status().isNotFound())
				.andExpect(content().string(containsString("게시글을 찾을 수 없습니다.")));
		mockMvc.perform(get("/order/view/999999999").with(user("Admin").roles("ADMIN")))
				.andExpect(status().isNotFound())
				.andExpect(content().string(containsString("주문을 찾을 수 없습니다.")));
		mockMvc.perform(get("/books/book").param("id", "NO_SUCH_TEST_BOOK")).andExpect(status().isNotFound());
	}

	@Test
	void 영어_화면에서는_도서_검사_메시지도_영어() throws Exception {
		mockMvc.perform(post("/books/add").param("lang", "en")
				.param("bookId", "BAD").param("name", "ab").param("unitPrice", "abc")
				.with(user("Admin").roles("ADMIN")).with(csrf()))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Invalid book ID")))
				.andExpect(content().string(containsString("Invalid book name")))
				.andExpect(content().string(containsString("Please enter the price as a number.")));
	}

	// ---------- 로그인 유지 / 로그아웃 / 로그인 실패 제한 (실제 회원 Admin 으로 로그인, 데이터 변경 없음) ----------

	private MockHttpSession loginAsAdmin() throws Exception {
		return (MockHttpSession) mockMvc.perform(
				org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders
						.formLogin("/login").user("Admin").password("Admin1234"))
				.andExpect(redirectedUrl("/"))
				.andReturn().getRequest().getSession();
	}

	@Test
	void 주문_취소_후에도_로그인과_언어_유지() throws Exception {
		MockHttpSession session = loginAsAdmin();
		mockMvc.perform(get("/books").param("lang", "en").session(session)).andExpect(status().isOk());
		mockMvc.perform(get("/order/orderCancelled").session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Order Cancelled")));
		mockMvc.perform(get("/order/list").session(session)).andExpect(status().isOk());   // 로그인 유지
	}

	@Test
	void GET_로그아웃으로는_로그아웃되지_않음() throws Exception {
		MockHttpSession session = loginAsAdmin();
		mockMvc.perform(get("/logout").session(session));
		mockMvc.perform(get("/order/list").session(session)).andExpect(status().isOk());
	}

	@Test
	void POST_로그아웃은_로그아웃() throws Exception {
		MockHttpSession session = loginAsAdmin();
		mockMvc.perform(post("/logout").with(csrf()).session(session)).andExpect(redirectedUrl("/login"));
		mockMvc.perform(get("/order/list").session(session)).andExpect(redirectedUrl("/login"));
	}

	@Test
	void 다섯_번_연속_실패하면_잠금_안내() throws Exception {
		for (int i = 1; i <= 4; i++)
			mockMvc.perform(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders
					.formLogin("/login").user("lock_test_user").password("wrong" + i))
					.andExpect(redirectedUrl("/loginfailed"));
		mockMvc.perform(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders
				.formLogin("/login").user("lock_test_user").password("wrong5"))
				.andExpect(redirectedUrl("/loginfailed?locked"));
		mockMvc.perform(get("/loginfailed").param("locked", ""))
				.andExpect(content().string(containsString("5번 연속 실패")));
	}

	// ---------- 장바구니 수량 변경 (장바구니는 메모리에만 있어 DB 변경 없음) ----------

	@Test
	void 빈_장바구니도_열림() throws Exception {
		MockHttpSession session = new MockHttpSession();
		String cartUrl = mockMvc.perform(get("/cart").session(session)).andReturn().getResponse().getRedirectedUrl();
		mockMvc.perform(get(cartUrl).session(session)).andExpect(status().isOk());
	}

	@Test
	void 장바구니_수량_변경과_검사() throws Exception {
		MockHttpSession session = new MockHttpSession();
		mockMvc.perform(post("/cart/book/ISBN1235").param("_method", "put").with(csrf()).session(session))
				.andExpect(status().isNoContent());
		String cartUrl = mockMvc.perform(get("/cart").session(session)).andReturn().getResponse().getRedirectedUrl();

		// 정상 변경: 3권
		mockMvc.perform(post("/cart/book/ISBN1235/quantity").param("quantity", "3").with(csrf()).session(session))
				.andExpect(redirectedUrl(cartUrl));
		mockMvc.perform(get(cartUrl).session(session))
				.andExpect(content().string(containsString("name=\"quantity\" class=\"form-control form-control-sm cart-qty\"")))
				.andExpect(content().string(containsString("value=\"3\"")));

		// 0, 문자, 재고(1000)보다 많은 수는 바꾸지 않고 안내(브라우저처럼 POST 후 장바구니 화면을 다시 열어 확인)
		for (String bad : new String[] { "0", "abc", "-2" }) {
			mockMvc.perform(post("/cart/book/ISBN1235/quantity").param("quantity", bad).with(csrf()).session(session))
					.andExpect(flash().attribute("cartError", "cart.quantity.invalid"));
			mockMvc.perform(get(cartUrl).session(session))
					.andExpect(content().string(containsString("수량은 1 이상의 숫자로 입력하세요.")))
					.andExpect(content().string(containsString("value=\"3\"")));   // 그대로 3권
		}
		mockMvc.perform(post("/cart/book/ISBN1235/quantity").param("quantity", "1001").with(csrf()).session(session))
				.andExpect(flash().attribute("cartError", "cart.quantity.overStock"))
				.andExpect(flash().attribute("cartErrorArg", "1000"));
		mockMvc.perform(get(cartUrl).session(session))
				.andExpect(content().string(containsString("주문 가능한 재고 수는 1000권입니다.")))
				.andExpect(content().string(containsString("value=\"3\"")));

		// 토큰 없는 수량 변경은 거부
		mockMvc.perform(post("/cart/book/ISBN1235/quantity").param("quantity", "2").session(session))
				.andExpect(status().isForbidden());
	}
}
