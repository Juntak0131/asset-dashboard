package com.dongyang.assetmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

// 할당/대여 이력 화면에 보낼 응답 DTO.
// Assignment 엔티티는 asset/user를 지연로딩(LAZY)으로 참조하므로,
// 그대로 JSON으로 내보내면 직렬화 시점에 오류가 날 수 있습니다.
// 그래서 화면에 필요한 값(자산명, 사용자명 등)만 미리 꺼내 평탄한 형태로 담습니다.
@Getter
@AllArgsConstructor
public class AssignmentResponse {
    private Long id;
    private String assetName;     // 자산명
    private String userNickname;  // 사용자 닉네임
    private LocalDate assignedDate;
    private LocalDate returnedDate;
    private String status;        // "대여중" 또는 "반납완료" (반납일 유무로 판단)
}
