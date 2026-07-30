package com.portfolio.fundoffice.domain.fund;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name = "fund")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Fund {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fund_id") private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "company_id")
    private FundCompany company;

    @Column(name = "fund_code") private String fundCode;      // 펀드표준코드
    @Column(name = "fund_name") private String fundName;
    @Column(name = "fund_type_code") private String fundTypeCode;           // FUND_TYPE
    @Column(name = "structure_type_code") private String structureTypeCode; // STRUCTURE_TYPE → MaturityPolicy 분기
    @Column(name = "risk_grade_code") private String riskGradeCode;         // RISK_GRADE
    @Column(name = "maturity_date") private LocalDate maturityDate;         // 상품 만기(개방형 NULL)
    @Column(name = "buy_settle_days") private int buySettleDays;            // 매수 T+n
    @Column(name = "redeem_settle_days") private int redeemSettleDays;      // 환매 T+n
    private String status;
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}
