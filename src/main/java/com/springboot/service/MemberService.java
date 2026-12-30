package com.springboot.service;


import lombok.RequiredArgsConstructor;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import com.springboot.domain.Member;
import com.springboot.repository.MemberRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class MemberService implements UserDetailsService {


    private final MemberRepository memberRepository;
    private final LoginAttemptService loginAttemptService;

    public Member saveMember(Member member){
        validateDuplicateMember(member);
        return memberRepository.save(member);
    }

    public Member getMemberById(String memberId){
    	Member member = memberRepository.findByMemberId(memberId);
        return member;
    }

    // 회원 정보 수정: saveMember()는 아이디 중복 검사로 항상 예외가 발생하므로
    // 기존 회원을 조회해 기본 키(num)와 역할(role)은 유지하고 나머지 정보만 갱신
    public Member updateMember(Member member){
    	Member findMember = memberRepository.findByMemberId(member.getMemberId());
    	if(findMember == null){
    		throw new IllegalStateException("error.member.notFound");
    	}
    	findMember.setName(member.getName());
    	findMember.setPhone(member.getPhone());
    	findMember.setEmail(member.getEmail());
    	findMember.setAddress(member.getAddress());
    	findMember.setPassword(member.getPassword());
        return memberRepository.save(findMember);
    }
   
    public void deleteMember(String memberId){
    	Member member = memberRepository.findByMemberId(memberId);
    	if(member == null)   // 없는 회원이면 NullPointerException 대신 알 수 있는 오류로
    		throw new IllegalArgumentException("error.member.notFound");
    	memberRepository.deleteById(member.getNum());
    	 
        
    }    
  
     private void validateDuplicateMember(Member member){
    	 Member findMember = memberRepository.findByMemberId(member.getMemberId());
    	 if(findMember != null){
    		 throw new IllegalStateException("error.member.duplicate");
    	}
     }
     
     @Override
     public UserDetails loadUserByUsername(String id) throws UsernameNotFoundException {

    	 Member member = memberRepository.findByMemberId(id);
    	 if(member == null){
    		 throw new UsernameNotFoundException(id);
    	 }

    	 return User.builder()
    			 .username(member.getMemberId())
    			 .password(member.getPassword())
    			 .roles(member.getRole().toString())
    			 // 로그인 실패가 계속되어 잠긴 아이디면 비밀번호가 맞아도 로그인 거부(LockedException)
    			 .accountLocked(loginAttemptService.isLocked(id))
    			 .build();
     }

}