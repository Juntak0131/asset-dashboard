package com.dongyang.assetmanager.config;

import com.dongyang.assetmanager.dto.JoinDTO;
import com.dongyang.assetmanager.entity.Asset;
import com.dongyang.assetmanager.entity.AssetStatus;
import com.dongyang.assetmanager.entity.AssetType;
import com.dongyang.assetmanager.repository.AssetRepository;
import com.dongyang.assetmanager.repository.UserRepository;
import com.dongyang.assetmanager.service.JoinService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

// 앱이 처음 켜질 때 기본 관리자 계정과 샘플 자산을 자동으로 넣어주는 초기화 클래스.
// CommandLineRunner : 스프링 부트 실행이 끝난 "직후" run() 메서드를 한 번 자동 실행하는 인터페이스.
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AssetRepository assetRepository;
    private final JoinService joinService;

    @Override
    public void run(String... args) {
        // 이미 데이터가 있으면(=재실행) 다시 넣지 않음
        if (userRepository.count() > 0) {
            return;
        }

        // 1. 관리자 계정 생성 (아이디: admin / 비번: 1234)
        JoinDTO admin = new JoinDTO();
        admin.setLoginId("admin");
        admin.setPassword("1234");
        admin.setNickname("관리자");
        admin.setRole("ADMIN");
        joinService.joinProcess(admin);

        // 2. 일반 사용자 계정 생성 (아이디: user / 비번: 1234)
        JoinDTO user = new JoinDTO();
        user.setLoginId("user");
        user.setPassword("1234");
        user.setNickname("김개발");
        user.setRole("USER");
        joinService.joinProcess(user);

        // 3. 샘플 자산 몇 개 등록
        saveAsset("web-server-01", AssetType.SERVER, AssetStatus.IN_USE, "김개발");
        saveAsset("dev-laptop-22", AssetType.LAPTOP, AssetStatus.AVAILABLE, null);
        saveAsset("monitor-4k-07", AssetType.MONITOR, AssetStatus.REPAIR, "이엔지");
        saveAsset("switch-core-01", AssetType.NETWORK, AssetStatus.IN_USE, "박운영");
        saveAsset("old-server-99", AssetType.SERVER, AssetStatus.DISPOSED, null);
    }

    private void saveAsset(String name, AssetType type, AssetStatus status, String manager) {
        Asset asset = Asset.builder()
                .name(name)
                .type(type)
                .status(status)
                .manager(manager)
                .registeredDate(LocalDate.now())
                .build();
        assetRepository.save(asset);
    }
}
