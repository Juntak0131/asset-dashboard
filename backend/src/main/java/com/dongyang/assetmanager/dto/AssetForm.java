package com.dongyang.assetmanager.dto;

import com.dongyang.assetmanager.entity.Asset;
import com.dongyang.assetmanager.entity.AssetStatus;
import com.dongyang.assetmanager.entity.AssetType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

// 자산 등록/수정 요청 데이터 — 학교 basicProject의 ArticleForm과 동일하게 toEntity()를 가집니다.
@Getter
@Setter
public class AssetForm {
    private Long id;
    private String name;
    private AssetType type;
    private AssetStatus status;
    private String manager;

    // DTO(폼 데이터) -> Entity 변환. 학교 ArticleForm.toEntity()와 같은 역할.
    public Asset toEntity() {
        // 등록 시 상태가 비어있으면 기본값 AVAILABLE(사용가능)로 설정
        AssetStatus s = (status != null) ? status : AssetStatus.AVAILABLE;
        return Asset.builder()
                .id(id)
                .name(name)
                .type(type)
                .status(s)
                .manager(manager)
                .registeredDate(LocalDate.now())
                .build();
    }
}
