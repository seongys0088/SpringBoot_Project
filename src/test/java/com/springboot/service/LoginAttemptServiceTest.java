package com.springboot.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

/** 로그인 실패 횟수 제한 테스트(시간을 직접 움직이는 시계 사용) */
class LoginAttemptServiceTest {

	/** 테스트용 시계: plus()로 시간을 앞으로 보냄 */
	static class TestClock extends Clock {
		Instant now = Instant.parse("2026-12-09T00:00:00Z");
		void plus(Duration d) { now = now.plus(d); }
		@Override public Instant instant() { return now; }
		@Override public ZoneId getZone() { return ZoneOffset.UTC; }
		@Override public Clock withZone(ZoneId zone) { return this; }
	}

	@Test
	void 다섯_번_연속_실패하면_잠김() {
		LoginAttemptService s = new LoginAttemptService(new TestClock());
		for (int i = 1; i <= 4; i++) assertFalse(s.loginFailed("user1"), "실패 " + i + "회");
		assertTrue(s.loginFailed("user1"));          // 5회째 실패에서 잠김
		assertTrue(s.isLocked("user1"));
		assertTrue(s.isLocked("USER1"));             // 대소문자 구분 없이
		assertFalse(s.isLocked("user2"));            // 다른 아이디는 영향 없음
	}

	@Test
	void 성공하면_실패_횟수_초기화() {
		LoginAttemptService s = new LoginAttemptService(new TestClock());
		for (int i = 0; i < 4; i++) s.loginFailed("user1");
		s.loginSucceeded("user1");
		for (int i = 0; i < 4; i++) assertFalse(s.loginFailed("user1"));
		assertFalse(s.isLocked("user1"));
	}

	@Test
	void 오분이_지나면_다시_로그인_가능() {
		TestClock clock = new TestClock();
		LoginAttemptService s = new LoginAttemptService(clock);
		for (int i = 0; i < 5; i++) s.loginFailed("user1");
		clock.plus(Duration.ofMinutes(4));
		assertTrue(s.isLocked("user1"));
		assertTrue(s.loginFailed("user1"));          // 잠긴 동안의 시도는 잠금 시간을 늘리지 않음
		clock.plus(Duration.ofMinutes(1));
		assertFalse(s.isLocked("user1"));
		assertFalse(s.loginFailed("user1"));         // 잠금이 풀린 뒤에는 1회부터 다시 셈
	}
}
