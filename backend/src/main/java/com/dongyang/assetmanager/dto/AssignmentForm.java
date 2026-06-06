package com.dongyang.assetmanager.dto;

import lombok.Getter;
import lombok.Setter;

// 신규 할당 요청 데이터. "어떤 자산을 어떤 사용자에게 할당할지"의 id만 받습니다.
@Getter
@Setter
public class AssignmentForm {
    private Long assetId;
    private Long userId;
}
