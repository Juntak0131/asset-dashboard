package com.dongyang.assetmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

// 사용자/권한 화면에 보낼 응답. User 엔티티 정보 + 보유 자산 수를 합쳐서 내려줍니다.
// (비밀번호 같은 민감 정보는 빼고 필요한 것만 담는 것도 DTO를 쓰는 이유입니다.)
@Getter
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String loginId;
    private String nickname;
    private String role;
    private long heldAssets; // 현재 보유(반납 전) 자산 수
}
