package com.springboot.controller;

import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.springboot.domain.Member;
import com.springboot.domain.Role;
import com.springboot.domain.MemberFormDto;
import com.springboot.service.MemberService;
import com.springboot.validator.UnicodeTrimEditor;

import jakarta.validation.Valid;

@Controller
@RequestMapping(value = "/members")
public class MemberController {

	
	@Autowired
    MemberService memberService;

    @Autowired
    PasswordEncoder passwordEncoder;

    // 이름·주소 앞뒤의 모든 공백(NBSP, 전각 공백 포함)을 검사 전에 제거
    // → 공백만 입력하면 빈 값이 되어 @NotBlank로 막힘(비밀번호 등 다른 필드는 그대로)
    @InitBinder
    public void initBinder(WebDataBinder binder) {
    	binder.registerCustomEditor(String.class, "name", new UnicodeTrimEditor());
    	binder.registerCustomEditor(String.class, "address", new UnicodeTrimEditor());
    }
    
    
    @GetMapping(value = "/add")
    public String requestAddMemberForm(Model model){
    	
        model.addAttribute("memberFormDto", new MemberFormDto());
        return "member/addMember";
    }
    
    @PostMapping(value = "/add")
    public String submitAddNewMember(@Valid MemberFormDto memberFormDto, BindingResult bindingResult, Model model){

        checkPasswordConfirm(memberFormDto, bindingResult);
        if(bindingResult.hasErrors()){
            return "member/addMember";
        }

        try {
            Member member = Member.createMember(memberFormDto, passwordEncoder);
            memberService.saveMember(member);
        } catch (IllegalStateException e){
            model.addAttribute("errorMessage", e.getMessage());
       
            return "member/addMember";
        }

        return "redirect:/members";
    }

    
    @GetMapping(value = "/update/{memberId}")
    public String requestUpdateMemberForm(@PathVariable(name = "memberId") String memberId, Model model,
    		                              Authentication authentication){
    	checkOwner(memberId, authentication);
    	Member member = memberService.getMemberById(memberId);    	
    	// 엔티티(암호화된 비밀번호 포함) 대신 화면에 필요한 정보만 담은 MemberFormDto로 전달
    	MemberFormDto memberFormDto = new MemberFormDto();
    	memberFormDto.setMemberId(member.getMemberId());
    	memberFormDto.setName(member.getName());
    	memberFormDto.setPhone(member.getPhone());
    	memberFormDto.setEmail(member.getEmail());
    	memberFormDto.setAddress(member.getAddress());
        model.addAttribute("memberFormDto", memberFormDto);
        return "member/updateMember";
    }
    
    @PostMapping(value = "/update")
    public String submitUpdateMember(@Valid MemberFormDto memberFormDto, BindingResult bindingResult, Model model,
    		                         Authentication authentication){

    	// 폼으로 넘어온 memberId는 조작될 수 있으므로 로그인한 사용자 ID로 고정
    	memberFormDto.setMemberId(authentication.getName());

        checkPasswordConfirm(memberFormDto, bindingResult);
        if(bindingResult.hasErrors()){
            return "member/updateMember";
        }

        try {
            Member member = Member.createMember(memberFormDto, passwordEncoder);
            memberService.updateMember(member);   // saveMember()는 중복 아이디 예외 발생
        } catch (IllegalStateException e){
            model.addAttribute("errorMessage", e.getMessage());
            return "member/updateMember";
        }

        return "redirect:/members";
    }

    @PostMapping("/delete/{memberId}")   // 탈퇴는 CSRF 토큰이 담긴 POST 요청으로만
  	public String deleteMember(@PathVariable(name = "memberId") String memberId, Authentication authentication,
  			HttpServletRequest request, HttpServletResponse response) {
    	checkOwner(memberId, authentication);
    	Member member = memberService.getMemberById(memberId);
    	if(member == null)
    		throw new IllegalArgumentException("error.member.notFound");
    	// 관리자 계정을 지우면 관리 기능을 쓸 수 없으므로 탈퇴 불가
    	if(member.getRole() == Role.ADMIN)
    		throw new AccessDeniedException("error.member.adminDelete");
    	memberService.deleteMember(memberId);

    	// 탈퇴 후 서버에서 바로 로그아웃(세션·로그인 정보 정리). 이전에는 GET /logout 으로 이동해 처리
    	new SecurityContextLogoutHandler().logout(request, response, authentication);
    	return "redirect:/login";
  	}
    
    @GetMapping
    public String requestMain(){
    	return "redirect:/";
    }

    // 본인 계정만 조회/수정/탈퇴 가능
    private void checkOwner(String memberId, Authentication authentication) {
    	if(authentication == null || !authentication.getName().equals(memberId))
    		throw new AccessDeniedException("error.member.notOwner");
    }

    // 비밀번호 확인 불일치 검사(자바스크립트 검사를 거치지 않은 요청도 서버에서 막음)
    // 비밀번호를 입력하지 않은 경우는 필수 입력 오류가 이미 표시되므로 생략
    private void checkPasswordConfirm(MemberFormDto memberFormDto, BindingResult bindingResult) {
    	String password = memberFormDto.getPassword();
    	if(password != null && !password.isEmpty() && !password.equals(memberFormDto.getPasswordConfirm())) {
    		bindingResult.rejectValue("passwordConfirm", "passwordConfirm.mismatch", "비밀번호가 일치하지 않습니다.");
    	}
    }
}
