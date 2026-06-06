package com.dongyang.assetmanager.scheduler;

import com.dongyang.assetmanager.service.ResourceMetricService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Random;

// 실시간 리소스 메트릭 생성 스케줄러.
// 실제 물리 서버가 없는 미니 프로젝트이므로, 5초마다 그럴듯한 CPU/메모리/디스크 사용률을
// 무작위로 생성해 저장합니다. 대시보드는 이 데이터를 3초마다 폴링해 실시간 차트를 그립니다.
@Component
@RequiredArgsConstructor
public class MetricScheduler {

    private final ResourceMetricService resourceMetricService;
    private final Random random = new Random();

    // @Scheduled(fixedRate = 5000) : 5000ms(5초)마다 이 메서드를 자동 실행.
    //   (이 어노테이션이 동작하려면 메인 클래스에 @EnableScheduling이 있어야 합니다.)
    @Scheduled(fixedRate = 5000)
    public void generateMetric() {
        // 30~85% 범위의 자연스러운 사용률 생성
        int cpu = 30 + random.nextInt(56);    // 30 ~ 85
        int memory = 40 + random.nextInt(50); // 40 ~ 89
        int disk = 55 + random.nextInt(25);   // 55 ~ 79

        resourceMetricService.saveMetric(cpu, memory, disk);
    }
}
