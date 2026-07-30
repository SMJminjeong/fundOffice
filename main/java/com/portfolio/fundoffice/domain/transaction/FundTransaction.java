package com.portfolio.fundoffice.domain.transaction;

import com.portfolio.fundoffice.domain.batch.BatchJobRun;
import com.portfolio.fundoffice.domain.contract.FundContract;
import com.portfolio.fundoffice.domain.order.FundOrder;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 입출금·거래 내역 — append-only(UPDATE 금지). 정정은 취소 분개 + original_trx_id 참조(v0.7) */
@Entity @Table(name = "fund_transaction")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FundTransaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "trx_id") private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "contract_id")
    private FundContract contract;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "order_id")
    private FundOrder order;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "batch_run_id")
    private BatchJobRun batchRun;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "original_trx_id")
    private FundTransaction originalTrx;                          // 취소 분개 → 원거래 (v0.7)

    @Column(name = "trx_type_code") private String trxTypeCode;   // TRX_TYPE (+CANCEL)
    @Column(name = "trx_date") private LocalDate trxDate;
    private BigDecimal amount;                                    // 부호 포함
    private BigDecimal units;                                     // 부호 포함
    @Column(name = "units_after") private BigDecimal unitsAfter;  // 좌수 잔고 스냅샷
    @Column(name = "nav_price") private BigDecimal navPrice;
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    private FundTransaction(FundContract contract, FundOrder order, BatchJobRun batchRun,
                            FundTransaction originalTrx, String trxTypeCode, LocalDate trxDate,
                            BigDecimal amount, BigDecimal units, BigDecimal unitsAfter, BigDecimal navPrice) {
        this.contract = contract; this.order = order; this.batchRun = batchRun;
        this.originalTrx = originalTrx; this.trxTypeCode = trxTypeCode; this.trxDate = trxDate;
        this.amount = amount; this.units = units; this.unitsAfter = unitsAfter; this.navPrice = navPrice;
    }

    /** 이 거래의 취소 분개(반대 부호)를 생성한다 — 원본은 손대지 않는다(v0.7) */
    public FundTransaction createCancelEntry(LocalDate cancelDate, BigDecimal unitsAfterCancel) {
        return FundTransaction.builder()
                .contract(contract).order(order).originalTrx(this)
                .trxTypeCode("CANCEL").trxDate(cancelDate)
                .amount(amount.negate()).units(units.negate())
                .unitsAfter(unitsAfterCancel).navPrice(navPrice)
                .build();
    }
}
