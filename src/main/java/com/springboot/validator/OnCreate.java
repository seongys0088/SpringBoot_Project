package com.springboot.validator;

/**
 * 등록할 때만 적용하는 유효성 검사 그룹.
 *
 * 도서ID 중복 검사(@BookId)는 신규 등록에서만 의미가 있고,
 * 도서 수정에서는 수정 대상 도서 자신이 "이미 존재"로 걸리므로 이 그룹으로 분리한다.
 *  - 등록: @Validated({Default.class, OnCreate.class}) → 모든 검사
 *  - 수정: @Valid → 기본(Default) 그룹만 검사(중복 검사 제외)
 */
public interface OnCreate {
}
