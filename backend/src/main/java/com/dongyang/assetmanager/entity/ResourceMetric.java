package com.dongyang.assetmanager.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

// 실시간 리소스 측정값 엔티티.
// 일정 주기마다 측정한 전체 시스템의 CPU/메모리/디스크 사용률(%)을 한 시점(레코드)으로 저장합니다.
// 대시보드의 실시간 차트가 이 데이터를 읽어서 그립니다.
@Entity
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Table(name = "ResourceMetric")
public class ResourceMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int cpuUsage;     // CPU 사용률 (%)
    private int memoryUsage;  // 메모리 사용률 (%)
    private int diskUsage;    // 디스크 사용률 (%)

    private LocalDateTime measuredAt; // 측정 시각
}
