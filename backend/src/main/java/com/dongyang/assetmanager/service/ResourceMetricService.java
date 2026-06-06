package com.dongyang.assetmanager.service;

import com.dongyang.assetmanager.entity.ResourceMetric;
import com.dongyang.assetmanager.repository.ResourceMetricRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// 실시간 리소스 메트릭 서비스.
// MetricScheduler가 주기적으로 saveMetric()을 호출해 측정값을 쌓고,
// 대시보드 차트는 recent()로 최근 데이터를 읽어 갑니다.
@Service
@RequiredArgsConstructor
public class ResourceMetricService {

    private final ResourceMetricRepository resourceMetricRepository;

    // 측정값 1건 저장
    public void saveMetric(int cpu, int memory, int disk) {
        ResourceMetric metric = ResourceMetric.builder()
                .cpuUsage(cpu)
                .memoryUsage(memory)
                .diskUsage(disk)
                .measuredAt(LocalDateTime.now())
                .build();
        resourceMetricRepository.save(metric);
    }

    // 최근 14개 측정값을 "오래된 → 최신" 순서로 정렬해 반환.
    // 차트는 왼쪽(과거)부터 오른쪽(현재)으로 그려야 하므로 순서를 뒤집습니다.
    // (학교 basicProject처럼 스트림 대신 전통적인 for문으로 뒤집어 가독성을 높였습니다.)
    public List<ResourceMetric> recent() {
        List<ResourceMetric> desc = resourceMetricRepository.findTop14ByOrderByMeasuredAtDesc();

        List<ResourceMetric> asc = new ArrayList<>();
        for (int i = desc.size() - 1; i >= 0; i--) {
            asc.add(desc.get(i));
        }
        return asc;
    }
}
