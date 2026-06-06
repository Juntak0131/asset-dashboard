package com.dongyang.assetmanager.dto;

import lombok.Data;

// 로그인 요청 데이터 — 학교 example2의 LoginDTO와 동일.
// @Data = @Getter + @Setter + @ToString + @EqualsAndHashCode 를 한 번에 적용하는 롬복 어노테이션.
@Data
public class LoginDTO {
    private String loginId;
    private String password;
}
