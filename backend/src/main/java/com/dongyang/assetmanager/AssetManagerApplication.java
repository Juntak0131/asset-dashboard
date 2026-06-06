package com.dongyang.assetmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

// @EnableScheduling : @Scheduled 어노테이션이 동작하도록 스케줄링 기능을 켜는 설정.
//                     (실시간 리소스 메트릭을 주기적으로 생성하기 위해 사용 — MetricScheduler 참고)
@EnableScheduling
@SpringBootApplication
public class AssetManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(AssetManagerApplication.class, args);
    }

}
