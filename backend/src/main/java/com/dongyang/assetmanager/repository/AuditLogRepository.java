package com.dongyang.assetmanager.repository;

import com.dongyang.assetmanager.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    // 최신 로그가 위로 오도록 id 내림차순 정렬 — 로그 리포트 화면
    List<AuditLog> findAllByOrderByIdDesc();
}
