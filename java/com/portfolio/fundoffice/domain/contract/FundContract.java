package com.portfolio.fundoffice.domain.contract;

import com.portfolio.fundoffice.domain.customer.Customer;
import com.portfolio.fundoffice.domain.fund.Fund;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

/** 계좌(계약) 마스터 — 펀드 가입 1건 = 계약 1건 = 계좌(v0.4), 예수금 없음 */
@Entity @Table(name = "fund_contract")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FundContract {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "contract_id") private Long id;

    @Column(name = "contract_no") private String contractNo;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "fund_id")
    private Fund fund;

    @Column(name = "contract_date") private LocalDate contractDate;
    @Column(name = "maturity_date") private LocalDate maturityDate;   // MaturityPolicy가 산출(v0.4)
    @Column(name = "status_code") private String statusCode;          // CONTRACT_STATUS
    @Column(name = "linked_account") private String linkedAccount;    // 외부 연결계좌
}
