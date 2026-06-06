package com.dongyang.assetmanager.repository;

import com.dongyang.assetmanager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// 학교 example1/example2의 UserRepository와 동일한 패턴.
// JpaRepository<엔티티, 기본키타입>을 상속하면 기본 CRUD 메서드가 자동 제공됩니다.
public interface UserRepository extends JpaRepository<User, Long> {
    // 메서드 이름만으로 쿼리가 자동 생성되는 "쿼리 메서드" 방식 (학교에서 배운 문법)
    boolean existsByLoginId(String loginId);          // 로그인 ID 중복 검사
    boolean existsByNickname(String nickname);        // 닉네임 중복 검사
    Optional<User> findByLoginId(String loginId);     // 로그인 ID로 회원 조회
}
