package com.portfolio.fundoffice.domain.contract;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 잔고 마스터 — 계약(불변)과 잔고(변동) 분리(v0.5) */
@Entity @Table(name = "fund_balance")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FundBalance {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "balance_id") private Long id;

    @OneToOne(fetch = FetchType.LAZY) @JoinColumn(name = "contract_id")
    private FundContract contract;

    @Column(name = "total_units") private BigDecimal totalUnits;
    @Column(name = "hold_units") private BigDecimal holdUnits;   // 환매 진행분 홀드
    @Column(name = "updated_at") private LocalDateTime updatedAt;

    /** 환매 접수 시 홀드 — 이중 청구 방지 */
    public void hold(BigDecimal units) {
        if (holdUnits.add(units).compareTo(totalUnits) > 0)
            throw new IllegalStateException("보유 좌수를 초과해 홀드할 수 없습니다");
        this.holdUnits = this.holdUnits.add(units);
        this.updatedAt = LocalDateTime.now();
    }
}
