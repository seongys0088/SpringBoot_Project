package com.springboot.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

/**
 * 도메인/폼 객체의 입력값 검사 규칙 테스트(스프링·DB 없이 Bean Validation만 사용).
 * 결과는 "오류가 난 항목 이름" 집합으로 비교한다.
 */
class DomainValidationTest {

	private static ValidatorFactory factory;
	private static Validator validator;

	@BeforeAll
	static void setUp() {
		factory = Validation.buildDefaultValidatorFactory();
		validator = factory.getValidator();
	}

	@AfterAll
	static void tearDown() {
		factory.close();
	}

	private Set<String> errorFields(Object target) {
		return validator.validate(target).stream()
				.map(v -> v.getPropertyPath().toString())
				.collect(Collectors.toSet());
	}

	// ---------- 회원 ----------

	private MemberFormDto validMember() {
		MemberFormDto m = new MemberFormDto();
		m.setMemberId("tester01");
		m.setPassword("abcd1234");
		m.setName("홍길동");
		m.setPhone("01012345678");
		m.setEmail("user@example.com");
		m.setAddress("서울시 강남구");
		return m;
	}

	@Test
	void 회원_정상값은_통과() {
		assertTrue(errorFields(validMember()).isEmpty());
	}

	@Test
	void 회원_아이디는_영문_숫자만_20자_이하() {
		MemberFormDto m = validMember();
		m.setMemberId("홍길동!");
		assertEquals(Set.of("memberId"), errorFields(m));
		m.setMemberId("a".repeat(21));
		assertEquals(Set.of("memberId"), errorFields(m));
	}

	@Test
	void 회원_비밀번호는_영문과_숫자를_모두_포함() {
		MemberFormDto m = validMember();
		m.setPassword("abcdefgh");          // 숫자 없음
		assertEquals(Set.of("password"), errorFields(m));
		m.setPassword("12345678");          // 영문 없음
		assertEquals(Set.of("password"), errorFields(m));
	}

	@Test
	void 회원_전화번호는_숫자만() {
		MemberFormDto m = validMember();
		m.setPhone("010-1234-5678");
		assertEquals(Set.of("phone"), errorFields(m));
	}

	@Test
	void 회원_이메일은_최상위_도메인까지() {
		MemberFormDto m = validMember();
		m.setEmail("user@example");
		assertEquals(Set.of("email"), errorFields(m));
	}

	@Test
	void 회원_주소는_100자_이하() {
		MemberFormDto m = validMember();
		m.setAddress("가".repeat(101));
		assertEquals(Set.of("address"), errorFields(m));
	}

	// ---------- 주문 고객정보 / 배송정보 ----------

	private Address validAddress() {
		Address a = new Address();
		a.setCountry("Korea");
		a.setZipcode("06234");
		a.setAddressname("서울시 강남구");
		return a;
	}

	@Test
	void 고객정보_정상값은_통과() {
		Customer c = new Customer();
		c.setCustomerId("Admin");
		c.setName("홍길동");
		c.setPhone("01012345678");
		c.setAddress(validAddress());
		assertTrue(errorFields(c).isEmpty());
	}

	@Test
	void 고객정보_빈_값은_모두_오류() {
		Customer c = new Customer();
		c.setAddress(new Address());
		assertEquals(Set.of("customerId", "name", "phone",
				"address.country", "address.zipcode", "address.addressname"), errorFields(c));
	}

	@Test
	void 배송일은_yyyy_mm_dd_형식() {
		Shipping s = new Shipping();
		s.setName("홍길동");
		s.setAddress(validAddress());
		s.setDate("2026/12/31");
		assertTrue(errorFields(s).isEmpty());
		s.setDate("2026-12-31");
		assertEquals(Set.of("date"), errorFields(s));
		s.setDate("2026/13/40");
		assertEquals(Set.of("date"), errorFields(s));
	}

	// ---------- 도서 ----------

	private Book validBook() {
		Book b = new Book();
		b.setBookId("ISBN9999");
		b.setName("Java Web");
		b.setUnitPrice(new BigDecimal("12000"));
		b.setAuthor("홍길동");
		b.setPublisher("출판사");
		b.setCategory("IT전문서");
		return b;
	}

	@Test
	void 도서_정상값은_통과() {
		assertTrue(errorFields(validBook()).isEmpty());
	}

	@Test
	void 도서_가격은_소수점_없는_정수() {
		Book b = validBook();
		b.setUnitPrice(new BigDecimal("12000.55"));
		assertEquals(Set.of("unitPrice"), errorFields(b));
	}

	@Test
	void 도서_항목_길이는_DB_칸_길이와_같음() {
		Book b = validBook();
		b.setBookId("ISBN1234567");          // 11자 > 10
		b.setPublisher("가".repeat(21));      // > 20
		b.setCategory("가".repeat(21));       // > 20
		assertEquals(Set.of("bookId", "publisher", "category"), errorFields(b));
	}

	@Test
	void 도서_저자_출판사_분류는_필수() {
		Book b = validBook();
		b.setAuthor("");
		b.setPublisher(null);
		b.setCategory(" ");
		assertEquals(Set.of("author", "publisher", "category"), errorFields(b));
	}
}
