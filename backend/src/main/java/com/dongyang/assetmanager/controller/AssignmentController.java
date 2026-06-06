package com.dongyang.assetmanager.controller;

import com.dongyang.assetmanager.dto.AssignmentForm;
import com.dongyang.assetmanager.dto.AssignmentResponse;
import com.dongyang.assetmanager.service.AssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 할당/대여 이력 컨트롤러.
@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    // 전체 이력 (최신순)
    @GetMapping
    public List<AssignmentResponse> index() {
        return assignmentService.index();
    }

    // 신규 할당
    @PostMapping
    public ResponseEntity<String> assign(@RequestBody AssignmentForm form) {
        assignmentService.assign(form);
        return ResponseEntity.ok("할당 성공");
    }

    // 반납 처리
    @PatchMapping("/{id}/return")
    public ResponseEntity<String> returnAsset(@PathVariable Long id) {
        assignmentService.returnAsset(id);
        return ResponseEntity.ok("반납 성공");
    }
}
