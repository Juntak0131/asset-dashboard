package com.dongyang.assetmanager.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

// 할당/대여 이력 엔티티.
// "어떤 자산을, 어떤 사용자가, 언제 빌려서, 언제 반납했는지"를 한 줄(레코드)로 기록합니다.
@Entity
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Table(name = "Assignment")
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 이력은 자산/사용자를 "참조"하므로 다대일(N:1) 연관관계로 설계합니다.
    // 여러 이력(N)이 하나의 자산(1)을 가리킬 수 있기 때문입니다.
    // fetch = LAZY : 이력을 조회할 때 연결된 자산을 항상 즉시 불러오지 않고,
    //                실제로 필요할 때만 조회하도록 지연 로딩 설정 (성능 최적화).
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id")
    private Asset asset;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private LocalDate assignedDate;  // 할당일
    private LocalDate returnedDate;   // 반납일 (대여중이면 null)

    // 반납 처리: 반납일을 오늘 날짜로 채웁니다.
    public void markReturned() {
        this.returnedDate = LocalDate.now();
    }
}
