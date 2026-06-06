package com.dongyang.assetmanager.controller;

import com.dongyang.assetmanager.entity.AuditLog;
import com.dongyang.assetmanager.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// 감사 로그(로그 리포트) 컨트롤러. AOP가 자동으로 쌓은 로그를 조회합니다.
@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    public List<AuditLog> index() {
        return auditLogService.index();
    }
}
