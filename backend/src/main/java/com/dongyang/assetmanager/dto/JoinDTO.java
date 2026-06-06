package com.dongyang.assetmanager.dto;

import lombok.Getter;
import lombok.Setter;

// 회원가입 요청 데이터 — 학교 example1/example2의 JoinDTO와 동일.
@Getter
@Setter
public class JoinDTO {
    private String loginId;
    private String password;
    private String nickname;
    private String role; // "ADMIN" 또는 그 외(USER) — 문자열로 받아 서비스에서 Enum 변환
}
