package com.dongyang.assetmanager.entity;

// 자산의 현재 상태. 대시보드 도넛 차트의 분류 기준이 됩니다.
// AVAILABLE : 사용가능 (할당 대기)
// IN_USE    : 사용중 (누군가에게 할당됨)
// REPAIR    : 수리중
// DISPOSED  : 폐기
public enum AssetStatus {
    AVAILABLE, IN_USE, REPAIR, DISPOSED;
}
