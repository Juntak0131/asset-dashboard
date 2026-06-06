package com.dongyang.assetmanager.service;

import com.dongyang.assetmanager.dto.AssignmentForm;
import com.dongyang.assetmanager.dto.AssignmentResponse;
import com.dongyang.assetmanager.entity.Assignment;
import com.dongyang.assetmanager.entity.Asset;
import com.dongyang.assetmanager.entity.User;
import com.dongyang.assetmanager.repository.AssignmentRepository;
import com.dongyang.assetmanager.repository.AssetRepository;
import com.dongyang.assetmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// 할당/대여 이력 서비스.
// 자산을 사용자에게 "할당"하거나 "반납" 처리하고, 그 이력을 남깁니다.
@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final AssetRepository assetRepository;
    private final UserRepository userRepository;

    // 전체 이력 (최신순) → 화면용 응답 DTO로 변환해서 반환.
    // @Transactional(readOnly = true) : 이 메서드가 끝날 때까지 DB 세션을 열어두어,
    //   지연로딩(LAZY)된 asset/user 값을 안전하게 꺼낼 수 있게 합니다. (readOnly=조회 전용 최적화)
    @Transactional(readOnly = true)
    public List<AssignmentResponse> index() {
        List<Assignment> list = assignmentRepository.findAllByOrderByIdDesc();

        // 학교 basicProject처럼 스트림 대신 전통적인 for문으로 변환합니다.
        List<AssignmentResponse> result = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            Assignment a = list.get(i);
            String status = (a.getReturnedDate() == null) ? "대여중" : "반납완료";
            AssignmentResponse dto = new AssignmentResponse(
                    a.getId(),
                    a.getAsset().getName(),
                    a.getUser().getNickname(),
                    a.getAssignedDate(),
                    a.getReturnedDate(),
                    status
            );
            result.add(dto);
        }
        return result;
    }

    // 자산 할당:
    //   1) 자산/사용자를 조회하고
    //   2) 자산 상태를 "사용중(IN_USE)"으로 바꾸고 담당자를 채우고
    //   3) 이력(Assignment) 한 건을 생성합니다.
    // @Transactional : 위 1~3 과정이 "전부 성공" 또는 "전부 취소"되도록 하나로 묶습니다.
    //                  중간에 실패하면 앞서 바뀐 자산 상태도 롤백됩니다.
    @Transactional
    public void assign(AssignmentForm form) {
        Asset asset = assetRepository.findById(form.getAssetId())
                .orElseThrow(() -> new RuntimeException("자산을 찾을 수 없습니다."));
        User user = userRepository.findById(form.getUserId())
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        // 자산 상태 변경 (Asset 엔티티의 편의 메서드 사용)
        asset.assignTo(user.getNickname());
        assetRepository.save(asset);

        // 이력 생성
        Assignment assignment = Assignment.builder()
                .asset(asset)
                .user(user)
                .assignedDate(LocalDate.now())
                .returnedDate(null) // 아직 대여중
                .build();
        assignmentRepository.save(assignment);
    }

    // 자산 반납:
    //   1) 이력을 찾아 반납일을 채우고
    //   2) 자산을 "사용가능(AVAILABLE)"으로 되돌립니다.
    @Transactional
    public void returnAsset(Long assignmentId) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("이력을 찾을 수 없습니다."));

        assignment.markReturned();        // 반납일 = 오늘
        assignmentRepository.save(assignment);

        Asset asset = assignment.getAsset();
        asset.release();                  // 자산 상태를 사용가능으로
        assetRepository.save(asset);
    }
}
