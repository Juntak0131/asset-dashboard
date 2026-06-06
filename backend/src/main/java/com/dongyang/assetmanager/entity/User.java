package com.dongyang.assetmanager.entity;

import jakarta.persistence.*;
import lombok.*;

// 사용자 엔티티 — 학교 example1/example2의 User.java와 동일한 설계를 따릅니다.
@Entity
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // 기본 생성자를 protected로 막아 무분별한 객체 생성 방지
@AllArgsConstructor
@Table(name = "UserMember") // user는 일부 DB의 예약어라 학교 코드처럼 테이블명을 따로 지정
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL의 AUTO_INCREMENT 방식
    private Long id;

    @Column(unique = true, nullable = false) // 로그인 ID는 중복 불가 + 필수
    private String loginId;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String nickname;

    @Enumerated(EnumType.STRING) // Enum을 숫자(0,1)가 아닌 문자열("USER")로 저장 — 가독성/안정성
    private UserRole role;

    // 권한 변경 메서드 (사용자/권한 관리 화면에서 사용)
    public void changeRole(UserRole newRole) {
        this.role = newRole;
    }
}
