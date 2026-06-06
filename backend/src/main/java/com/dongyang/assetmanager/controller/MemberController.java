package com.dongyang.assetmanager.controller;

import com.dongyang.assetmanager.dto.JoinDTO;
import com.dongyang.assetmanager.dto.LoginDTO;
import com.dongyang.assetmanager.dto.LoginResponse;
import com.dongyang.assetmanager.service.JoinService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// 회원가입/로그인 컨트롤러 — 학교 example2의 MemberController와 동일한 형태.
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MemberController {

    private final JoinService joinService;

    // 회원가입 (SecurityConfig에서 permitAll로 열어둠)
    @PostMapping("/join")
    public ResponseEntity<String> join(@RequestBody JoinDTO joinDTO) {
        joinService.joinProcess(joinDTO);
        return ResponseEntity.ok("회원가입 성공");
    }

    // 로그인 → JWT + 권한/닉네임 반환
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginDTO loginDTO) {
        LoginResponse response = joinService.login(loginDTO.getLoginId(), loginDTO.getPassword());
        return ResponseEntity.ok(response);
    }
}
