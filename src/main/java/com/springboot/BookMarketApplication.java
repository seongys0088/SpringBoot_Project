package com.springboot;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.springboot.domain.Member;
import com.springboot.domain.Role;
import com.springboot.repository.MemberRepository;
import com.springboot.service.MemberService;


@EnableJpaAuditing   // Board 엔티티의 @CreatedDate, @LastModifiedDate 자동 입력
@SpringBootApplication
public class BookMarketApplication {

	public static void main(String[] args) {
		SpringApplication.run(BookMarketApplication.class, args);
	}

	// 15장: 관리자 정보를 Member 엔티티에 등록
	// 이미 등록된 경우 다시 저장하면 "이미 가입된 회원입니다." 예외로 서버가 시작되지 않으므로 존재 여부를 먼저 확인
	@Bean
	public CommandLineRunner run(MemberService memberService, MemberRepository memberRepository) throws Exception {
		return (String[] args) -> {
			if (memberRepository.findByMemberId("Admin") != null)
				return;

			Member member = new Member();
			member.setMemberId("Admin");
			member.setName("관리자");
			member.setPhone("");
			member.setEmail("");
			member.setAddress("");
			String password = new BCryptPasswordEncoder().encode("Admin1234");
			member.setPassword(password);
			member.setRole(Role.ADMIN);

			memberService.saveMember(member);
		};
	}
}
