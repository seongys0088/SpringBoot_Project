package com.springboot.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * /home 환영 페이지.
 * 1장에서는 @RestController 로 HTML 문자열을 직접 반환했지만,
 * 그 방식은 템플릿의 header/footer 모듈을 쓸 수 없어 메뉴가 없는 화면이 되었다.
 * 지금은 메인 화면(/)으로 이동한다(새 도서·최근 게시글을 HomeController 에서 준비하므로).
 */
@Controller
public class WelcomeController {

	@RequestMapping(value = "/home", method = RequestMethod.GET)
	public String welcomeMethod() {
		return "redirect:/";
	}
}
