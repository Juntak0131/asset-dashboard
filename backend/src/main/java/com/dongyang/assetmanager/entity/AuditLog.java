package com.dongyang.assetmanager.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

// 감사 로그(로그 리포트) 엔티티 — Genian NAC 벤치마크의 "로그 리포트"에 해당.
// "누가(actor), 언제(createdAt), 어떤 작업(action)을 했는지"를 남깁니다.
// 이 로그는 AOP(LogAspect)가 서비스의 쓰기 작업을 가로채 자동으로 기록합니다.
@Entity
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Table(name = "AuditLog")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String actor;    // 작업을 수행한 사용자 (로그인 ID). 비로그인은 "anonymous"

    private String action;   // 수행한 메서드명 (예: AssetService.create)

    @Column(length = 500)
    private String detail;   // 작업 상세 (전달된 인자 요약)

    private boolean success; // 성공 여부

    private LocalDateTime createdAt; // 기록 시각
}
