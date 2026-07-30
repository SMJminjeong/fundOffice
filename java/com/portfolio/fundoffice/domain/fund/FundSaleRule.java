package com.portfolio.fundoffice.domain.fund;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** 판매조건 마스터 — 접수 시 검증, 위반은 RULE_VIOLATION 거절(v0.5) */
@Entity @Table(name = "fund_sale_rule")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FundSaleRule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rule_id") private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "fund_id")
    private Fund fund;

    @Column(name = "qualification_code") private String qualificationCode; // QUALIFICATION
    @Column(name = "min_first_amount") private BigDecimal minFirstAmount;
    @Column(name = "min_add_amount") private BigDecimal minAddAmount;
    @Column(name = "max_amount_per_person") private BigDecimal maxAmountPerPerson;
    @Column(name = "max_customer_cnt") private Integer maxCustomerCnt;
    @Column(name = "allow_add_buy") private boolean allowAddBuy;
    @Column(name = "allow_partial_redeem") private boolean allowPartialRedeem;
    @Column(name = "effective_date") private LocalDate effectiveDate;
}
