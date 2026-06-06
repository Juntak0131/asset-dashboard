package com.dongyang.assetmanager.service;

import com.dongyang.assetmanager.entity.User;
import com.dongyang.assetmanager.entity.UserRole;
import com.dongyang.assetmanager.repository.AssignmentRepository;
import com.dongyang.assetmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

// 사용자/권한 관리 서비스 (ADMIN 전용 화면에서 사용).
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final AssignmentRepository assignmentRepository;

    // 전체 사용자 목록
    public List<User> index() {
        return userRepository.findAll();
    }

    // 특정 사용자가 현재 보유(반납 전)한 자산 개수
    public long countHeldAssets(Long userId) {
        return assignmentRepository.countByUserIdAndReturnedDateIsNull(userId);
    }

    // 권한 변경 (USER <-> ADMIN). changeRole로 시작 → AOP가 감사 로그 기록.
    public void changeRole(Long userId, String newRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        // 문자열 "ADMIN"이면 ADMIN, 아니면 USER (학교 회원가입 로직과 동일한 판단)
        UserRole role = UserRole.USER;
        if ("ADMIN".equals(newRole)) {
            role = UserRole.ADMIN;
        }
        user.changeRole(role);
        userRepository.save(user);
    }
}
