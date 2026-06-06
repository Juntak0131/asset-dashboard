package com.dongyang.assetmanager.service;

import com.dongyang.assetmanager.config.JwtUtil;
import com.dongyang.assetmanager.dto.JoinDTO;
import com.dongyang.assetmanager.dto.LoginResponse;
import com.dongyang.assetmanager.entity.User;
import com.dongyang.assetmanager.entity.UserRole;
import com.dongyang.assetmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 회원가입 + 로그인(JWT 발급) 서비스 — 학교 example2의 JoinService와 동일.
// @RequiredArgsConstructor : final 필드를 받는 생성자를 롬복이 자동 생성 → 생성자 주입(DI).
@Service
@RequiredArgsConstructor
public class JoinService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder; // SecurityConfig에서 등록한 Bean
    private final JwtUtil jwtUtil;

    // 로그인: ID/비밀번호 검증 후 성공하면 JWT 토큰 + 권한/닉네임을 함께 반환.
    public LoginResponse login(String loginId, String password) {
        // 1. ID로 회원 조회 (없으면 예외)
        //    .orElseThrow(() -> ...) 는 학교 코드에서도 쓴 표현으로,
        //    "값이 없으면 화살표 뒤의 예외를 던지라"는 의미입니다(람다식).
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(() -> new RuntimeException("가입되지 않은 아이디입니다."));

        // 2. 입력 비밀번호 vs DB의 암호화된 비밀번호 비교
        if (!bCryptPasswordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("비밀번호가 일치하지 않습니다.");
        }

        // 3. 토큰 발급 (loginId, role을 토큰에 담음) 후 응답 객체로 포장
        String token = jwtUtil.createToken(user.getLoginId(), user.getRole().name());
        return new LoginResponse(token, user.getRole().name(), user.getNickname());
    }

    // 회원가입 — 학교 코드와 동일한 로직.
    @Transactional
    public void joinProcess(JoinDTO joinDTO) {
        // 1. 중복 ID 검증
        if (userRepository.existsByLoginId(joinDTO.getLoginId())) {
            return; // 이미 존재하면 종료
        }

        // 2. 비밀번호 암호화 (시큐리티 로그인을 위해 필수)
        String rawPassword = joinDTO.getPassword();
        String encPassword = bCryptPasswordEncoder.encode(rawPassword);

        // 3. 권한 처리: "ADMIN" 문자열이면 ADMIN, 아니면 USER
        UserRole role = UserRole.USER;
        if ("ADMIN".equals(joinDTO.getRole())) {
            role = UserRole.ADMIN;
        }

        // 4. 엔티티 생성 및 저장 (빌더 패턴 — 학교 코드와 동일)
        User user = User.builder()
                .loginId(joinDTO.getLoginId())
                .password(encPassword)
                .nickname(joinDTO.getNickname())
                .role(role)
                .build();

        userRepository.save(user);
    }
}
