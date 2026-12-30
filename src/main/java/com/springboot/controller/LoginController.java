package com.springboot.controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class LoginController {


	@GetMapping("/login")
	public String login(HttpServletRequest request) {   
	//	String sessionid = request.getSession(true).getId();
	//	System.out.println(sessionid);
      return "login";        
   }
 
   
	@GetMapping("/loginfailed")
	public String loginerror(Model model, HttpServletRequest request) { 
      model.addAttribute("error", "true");   
      // 연속 실패로 잠긴 경우 잠금 안내 문구 표시
      if (request.getParameter("locked") != null)
    	  model.addAttribute("locked", true);
      return "login";                      
   }   
	
	// GET /logout 은 제거: 주소만 열어도(다른 사이트의 <img src=".../logout"> 등) 로그아웃되었음
	// 로그아웃은 스프링 시큐리티의 POST /logout(CSRF 토큰 필요, header 의 로그아웃 버튼)만 사용
	
	
}
