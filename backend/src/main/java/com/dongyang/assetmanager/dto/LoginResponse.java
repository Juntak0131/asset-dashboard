package com.dongyang.assetmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

// 로그인 성공 시 프론트엔드로 돌려줄 응답.
// 토큰 외에 role/nickname을 함께 주면, 프론트가 관리자 메뉴 노출 여부 등을 바로 판단할 수 있습니다.
@Getter
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String role;
    private String nickname;
}
