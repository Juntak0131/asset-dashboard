package com.dongyang.assetmanager.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

// 컴퓨팅 자산 엔티티. 자산 CRUD의 핵심 대상.
@Entity
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Table(name = "Asset")
public class Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;        // 자산명 (예: web-server-01)

    @Enumerated(EnumType.STRING)
    private AssetType type;      // 자산 종류 (SERVER/LAPTOP/...)

    @Enumerated(EnumType.STRING)
    private AssetStatus status;  // 자산 상태 (AVAILABLE/IN_USE/...)

    private String manager;      // 담당자 이름 (없을 수 있음)

    private LocalDate registeredDate; // 등록일

    // 학교 basicProject의 ArticleEntity.patch()와 동일한 "부분 수정" 패턴.
    // 넘어온 값(updateData) 중 null이 아닌 필드만 골라서 현재 객체에 덮어씁니다.
    // 이렇게 하면 "수정하려는 항목만" 보내도 나머지는 유지됩니다.
    public void patch(Asset updateData) {
        if (updateData.name != null) {
            this.name = updateData.name;
        }
        if (updateData.type != null) {
            this.type = updateData.type;
        }
        if (updateData.status != null) {
            this.status = updateData.status;
        }
        if (updateData.manager != null) {
            this.manager = updateData.manager;
        }
    }

    // 할당/반납 시 상태와 담당자를 함께 바꾸는 편의 메서드
    public void assignTo(String managerName) {
        this.manager = managerName;
        this.status = AssetStatus.IN_USE;
    }

    public void release() {
        this.manager = null;
        this.status = AssetStatus.AVAILABLE;
    }
}
