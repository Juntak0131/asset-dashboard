package com.dongyang.assetmanager.service;

import com.dongyang.assetmanager.entity.AuditLog;
import com.dongyang.assetmanager.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

// 감사 로그(로그 리포트) 조회 서비스.
// 로그를 "기록"하는 일은 AOP(LogAspect)가 담당하고, 여기서는 "조회"만 합니다.
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    // 전체 로그 (최신순)
    public List<AuditLog> index() {
        return auditLogRepository.findAllByOrderByIdDesc();
    }
}
