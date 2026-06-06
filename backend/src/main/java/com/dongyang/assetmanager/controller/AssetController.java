package com.dongyang.assetmanager.controller;

import com.dongyang.assetmanager.dto.AssetForm;
import com.dongyang.assetmanager.entity.Asset;
import com.dongyang.assetmanager.service.AssetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 자산 CRUD 컨트롤러 — 학교 basicProject의 ArticleApiController와 동일한 매핑 구조.
@RestController
@RequestMapping("/api/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;

    // 목록 조회 (검색어 keyword가 있으면 검색, 없으면 전체)
    // @RequestParam(required = false) : 쿼리스트링 ?keyword=... 를 선택적으로 받음
    @GetMapping
    public List<Asset> index(@RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return assetService.search(keyword);
        }
        return assetService.index();
    }

    // 상세 조회
    @GetMapping("/{id}")
    public Asset show(@PathVariable Long id) {
        return assetService.show(id);
    }

    // 등록
    @PostMapping
    public ResponseEntity<String> create(@RequestBody AssetForm form) {
        assetService.create(form);
        return ResponseEntity.status(HttpStatus.OK).body("등록 성공");
    }

    // 수정 (부분 수정 → PATCH, 학교 basicProject와 동일)
    @PatchMapping("/{id}")
    public ResponseEntity<String> update(@PathVariable Long id, @RequestBody AssetForm form) {
        assetService.update(id, form);
        return ResponseEntity.status(HttpStatus.OK).body("수정 성공");
    }

    // 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        assetService.delete(id);
        return ResponseEntity.status(HttpStatus.OK).body("삭제 성공");
    }
}
