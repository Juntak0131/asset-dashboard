package com.dongyang.assetmanager.service;

import com.dongyang.assetmanager.dto.AssetForm;
import com.dongyang.assetmanager.entity.Asset;
import com.dongyang.assetmanager.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

// 자산 CRUD 서비스 — 학교 basicProject의 ArticleService와 동일한 구조(create/index/show/update/delete).
@Service
@RequiredArgsConstructor
public class AssetService {

    private final AssetRepository assetRepository;

    // 전체 자산 목록 (학교 ArticleService.index()와 동일한 역할)
    public List<Asset> index() {
        return assetRepository.findAll();
    }

    // 자산 1건 상세
    public Asset show(Long id) {
        return assetRepository.findById(id).orElse(null);
    }

    // 자산 등록 (create로 시작 → AOP가 감사 로그 기록)
    public void create(AssetForm form) {
        Asset asset = form.toEntity();
        assetRepository.save(asset);
    }

    // 자산 수정 — 학교 ArticleService.update()의 patch 패턴을 그대로 사용.
    public void update(Long id, AssetForm form) {
        Asset updateData = form.toEntity();
        Asset target = assetRepository.findById(id).orElse(null);
        if (target == null) {
            return; // 대상이 없으면 종료
        }
        target.patch(updateData);     // null이 아닌 필드만 덮어쓰기
        assetRepository.save(target);
    }

    // 자산 삭제
    public void delete(Long id) {
        assetRepository.deleteById(id);
    }

    // 자산명 키워드 검색 (검색 기능)
    public List<Asset> search(String keyword) {
        return assetRepository.findByNameContainingIgnoreCase(keyword);
    }
}
