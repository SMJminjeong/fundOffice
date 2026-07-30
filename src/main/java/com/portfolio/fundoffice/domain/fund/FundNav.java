package com.portfolio.fundoffice.domain.fund;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 기준가 마스터 — NavProvider(Mock/PublicApi)가 적재, NAV_FIX 배치가 확정 */
@Entity @Table(name = "fund_nav")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FundNav {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nav_id") private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "fund_id")
    private Fund fund;

    @Column(name = "base_date") private LocalDate baseDate;
    @Column(name = "nav_price") private BigDecimal navPrice;      // 1,000좌당
    @Column(name = "source_code") private String sourceCode;      // NAV_SOURCE
    @Column(name = "fixed_yn") private boolean fixedYn;
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    private FundNav(Fund fund, LocalDate baseDate, BigDecimal navPrice, String sourceCode, boolean fixedYn) {
        this.fund = fund; this.baseDate = baseDate; this.navPrice = navPrice;
        this.sourceCode = sourceCode; this.fixedYn = fixedYn;
    }

    public void fix() { this.fixedYn = true; }   // NAV_FIX 배치
}
