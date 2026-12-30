package com.springboot.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

/**
 * 로그인 실패 횟수 제한.
 * 같은 아이디로 연속 MAX_FAILURES 번 실패하면 LOCK_TIME 동안 로그인할 수 없다(성공하면 횟수 초기화).
 * 이전에는 제한이 없어 비밀번호를 계속 대입해 볼 수 있었음.
 * (서버 메모리에 저장하므로 서버를 다시 시작하면 초기화됨)
 */
@Service
public class LoginAttemptService {

	public static final int MAX_FAILURES = 5;
	public static final Duration LOCK_TIME = Duration.ofMinutes(5);

	private record Attempt(int failures, Instant lockedUntil) {}

	private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();
	private final Clock clock;

	public LoginAttemptService() {
		this(Clock.systemUTC());
	}

	LoginAttemptService(Clock clock) {   // 테스트에서 시간을 바꿔 보기 위한 생성자
		this.clock = clock;
	}

	private static String key(String username) {
		return username == null ? "" : username.trim().toLowerCase();
	}

	/** 실패 1회 기록. 이번 실패로 잠기면(또는 이미 잠겨 있으면) true */
	public boolean loginFailed(String username) {
		Instant now = clock.instant();
		Attempt a = attempts.compute(key(username), (k, old) -> {
			if (old != null && old.lockedUntil() != null && now.isBefore(old.lockedUntil()))
				return old;                                   // 잠긴 동안의 시도는 횟수에 넣지 않음
			int failures = (old == null || old.lockedUntil() != null) ? 1 : old.failures() + 1;
			return new Attempt(failures, failures >= MAX_FAILURES ? now.plus(LOCK_TIME) : null);
		});
		return a.lockedUntil() != null && now.isBefore(a.lockedUntil());
	}

	/** 로그인 성공: 실패 기록 삭제 */
	public void loginSucceeded(String username) {
		attempts.remove(key(username));
	}

	/** 지금 잠겨 있는지 */
	public boolean isLocked(String username) {
		Attempt a = attempts.get(key(username));
		if (a == null || a.lockedUntil() == null) return false;
		if (clock.instant().isBefore(a.lockedUntil())) return true;
		attempts.remove(key(username), a);   // 잠금 시간이 지나면 기록 삭제
		return false;
	}
}
