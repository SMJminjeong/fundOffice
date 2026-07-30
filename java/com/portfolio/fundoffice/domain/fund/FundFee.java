package com.portfolio.fundoffice.domain.fund;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** 수수료 마스터 — 계산 로직은 strategy.fee.FeeCalculator가 fee_base_code로 분기(v0.6) */
@Entity @Table(name = "fund_fee")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FundFee {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fee_id") private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "fund_id")
    private Fund fund;

    @Column(name = "fee_type_code") private String feeTypeCode;   // FEE_TYPE
    @Column(name = "fee_rate") private BigDecimal feeRate;
    @Column(name = "fee_base_code") private String feeBaseCode;   // FEE_BASE: AMOUNT/PROFIT (v0.6)
    @Column(name = "min_holding_days") private Integer minHoldingDays; // 최소 보유일 조건 (v0.6)
    @Column(name = "apply_condition") private String applyCondition;   // 비정형 비고
    @Column(name = "effective_date") private LocalDate effectiveDate;

    /** 보유일 조건 충족 시에만 적용되는 수수료인가 */
    public boolean appliesTo(long holdingDays) {
        return minHoldingDays == null || holdingDays < minHoldingDays;
    }
}
