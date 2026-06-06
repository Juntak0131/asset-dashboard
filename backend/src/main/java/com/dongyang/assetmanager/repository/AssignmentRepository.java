package com.dongyang.assetmanager.repository;

import com.dongyang.assetmanager.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    // 최신 이력이 위로 오도록 id 내림차순 정렬 조회
    List<Assignment> findAllByOrderByIdDesc();

    // 특정 사용자가 보유(반납하지 않은)한 자산 개수 — 사용자 화면의 "보유 자산" 컬럼
    long countByUserIdAndReturnedDateIsNull(Long userId);
}
