package com.springboot.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import com.springboot.service.LoginAttemptService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.web.firewall.HttpFirewall;
import org.springframework.security.web.firewall.StrictHttpFirewall;


import lombok.AllArgsConstructor;


@Configuration
@EnableWebSecurity
@AllArgsConstructor
public class SecurityConfig{

	 
	
	@Bean
	protected PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
		//return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

	// 5장 매트릭스 변수(/books/filter/bookFilter;publisher=..;category=..)는 URL에 세미콜론(;)을 사용하는데,
	// 스프링 시큐리티 기본 방화벽(StrictHttpFirewall)은 ';'가 포함된 요청을 400으로 거부하므로 세미콜론만 허용
	@Bean
	public HttpFirewall httpFirewall() {
		StrictHttpFirewall firewall = new StrictHttpFirewall();
		firewall.setAllowSemicolon(true);
		return firewall;
	}
	

	/*@Bean
	protected UserDetailsService users() {		
		UserDetails admin = User.builder()
			.username("Admin")
			.password(passwordEncoder().encode("Admin1234"))
			.roles("ADMIN")
			.build();
		return new InMemoryUserDetailsManager(admin);
	}
	*/

	
/*	 @Bean
	    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
	        return authenticationConfiguration.getAuthenticationManager();
	    }
	 
	*/
	
  @Bean
    protected SecurityFilterChain filterChain(HttpSecurity http, LoginAttemptService loginAttemptService) throws Exception {	
    	
    	http
    	// CSRF 보호 사용(기본값). 이전에는 .csrf(AbstractHttpConfigurer::disable) 로 꺼져 있어
    	// 로그인한 관리자가 다른 사이트의 링크·이미지만 열어도 삭제 등이 실행될 수 있었음
    	// → 모든 POST/PUT/DELETE 폼에 _csrf 토큰을 넣고(th:action 사용 시 자동), 삭제는 POST로만 처리

		// 특정 URL에 대한 권한 설정.
        .authorizeHttpRequests(
        		authorizeRequests -> authorizeRequests            
        		.requestMatchers("/books/add").hasRole("ADMIN" )
        		.requestMatchers("/books/update", "/books/delete").hasRole("ADMIN" )   // 도서 수정/삭제는 관리자만
        		.requestMatchers("/order/list").hasRole("ADMIN" )
        		.requestMatchers("/order/page", "/order/view/**", "/order/edit/**",
        		                 "/order/delete/**", "/order/deleteAll", "/order/save",
        		                 "/order/status/**").hasRole("ADMIN" ) // 주문 관리는 관리자만
        		.requestMatchers("/board/write", "/board/edit/**", "/board/update", "/board/delete/**", "/comments/**",
        		                 "/members/update/**", "/members/update",
        		                 "/members/delete/**",
        		                 "/mypage/**", "/reviews/**").authenticated()   // 글쓰기·수정·삭제, 회원 수정·탈퇴는 로그인 필요
        		//.requestMatchers("/members").hasRole("USER" ) 
        		//.requestMatchers("/order/**").hasAnyRole("USER", "ADMIN" )   
        		.anyRequest().permitAll()
        )
        //.formLogin(Customizer.withDefaults());  
       .formLogin(
        	formLogin->formLogin    
		    
		    .loginPage("/login") // 사용자 정의 로그인 페이지
		    .loginProcessingUrl("/login")
		    .defaultSuccessUrl("/books/add")// 로그인 성공 후 이동 페이지
		    .defaultSuccessUrl("/order/list")// 로그인 성공 후 이동 페이지
		    .defaultSuccessUrl("/")
		    // 로그인 실패 횟수 제한: 실패를 기록하고, 잠긴 아이디면 잠금 안내로 이동
		    .failureHandler((request, response, exception) -> {
		    	String username = request.getParameter("username");
		    	boolean locked = exception instanceof LockedException
		    			|| loginAttemptService.loginFailed(username);
		    	response.sendRedirect(request.getContextPath() + (locked ? "/loginfailed?locked" : "/loginfailed"));
		    })
		    // 로그인 성공: 실패 기록 초기화 후 기존처럼 이동(로그인 전에 가려던 페이지, 없으면 /)
		    .successHandler(new SavedRequestAwareAuthenticationSuccessHandler() {
		    	{ setDefaultTargetUrl("/"); }
		    	@Override
		    	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
		    			Authentication authentication) throws ServletException, IOException {
		    		loginAttemptService.loginSucceeded(authentication.getName());
		    		super.onAuthenticationSuccess(request, response, authentication);
		    	}
		    })
 			.usernameParameter("username")
		    //.usernameParameter("email")
 			.passwordParameter("password")
 			
        )
        
    	.logout(
    			logout -> logout
    			.logoutUrl("/logout")             		
		      .logoutSuccessUrl("/login")
		    //  .deleteCookies("JSESSIONID") // 로그아웃 시 JSESSIONID 제거
			//  .invalidateHttpSession(true) // 로그아웃 시 세션 종료
			 // .clearAuthentication(true) // 로그아웃 시 권한 제거
	    );
		
        return http.build();
        
    }
    
   

	
	

}
