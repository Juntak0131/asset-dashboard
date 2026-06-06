package com.dongyang.assetmanager.controller;

import com.dongyang.assetmanager.dto.UserResponse;
import com.dongyang.assetmanager.entity.User;
import com.dongyang.assetmanager.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// 사용자/권한 관리 컨트롤러.
// SecurityConfig에서 "/api/users/**" 는 ADMIN 권한만 접근 가능하도록 막아두었습니다.
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // 사용자 목록 + 각자의 보유 자산 수.
    // 학교 basicProject처럼 스트림 대신 전통적인 for문으로 응답 리스트를 조립했습니다.
    @GetMapping
    public List<UserResponse> index() {
        List<User> users = userService.index();
        List<UserResponse> result = new ArrayList<>();

        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            long held = userService.countHeldAssets(u.getId());
            UserResponse dto = new UserResponse(
                    u.getId(),
                    u.getLoginId(),
                    u.getNickname(),
                    u.getRole().name(),
                    held
            );
            result.add(dto);
        }
        return result;
    }

    // 권한 변경. 요청 본문 예: { "role": "ADMIN" }
    @PatchMapping("/{id}/role")
    public ResponseEntity<String> changeRole(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String newRole = body.get("role");
        userService.changeRole(id, newRole);
        return ResponseEntity.ok("권한 변경 성공");
    }
}
