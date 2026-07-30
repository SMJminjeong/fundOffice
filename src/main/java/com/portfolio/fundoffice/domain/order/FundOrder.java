package com.portfolio.fundoffice.domain.order;

import com.portfolio.fundoffice.domain.contract.FundContract;
import com.portfolio.fundoffice.domain.customer.Customer;
import com.portfolio.fundoffice.domain.fund.Fund;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 매매 신청 — 접수 시 판매조건 검증(v0.5), 매수=금액/환매=좌수 */
@Entity @Table(name = "fund_order")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FundOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id") private Long id;

    @Column(name = "order_no") private String orderNo;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "fund_id")
    private Fund fund;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "contract_id")
    private FundContract contract;                                // 신규가입은 체결 후 연결

    @Column(name = "order_type_code") private String orderTypeCode;       // ORDER_TYPE
    @Column(name = "channel_code") private String channelCode;            // CHANNEL — 외부 유입(v0.2)
    @Column(name = "order_amount") private BigDecimal orderAmount;        // 매수: 금액
    @Column(name = "order_units") private BigDecimal orderUnits;          // 환매: 좌수
    @Column(name = "base_date") private LocalDate baseDate;               // 적용 기준일(컷오프 ⚠)
    @Column(name = "status_code") private String statusCode;              // ORDER_STATUS
    @Column(name = "cancel_reason_code") private String cancelReasonCode; // CANCEL_REASON
    @Column(name = "received_at", insertable = false, updatable = false)
    private LocalDateTime receivedAt;

    /** FAILED → RECEIVED 재접수. 호출부는 반드시 audit_log를 함께 남긴다(v0.7) */
    public void reprocess() {
        if (!"FAILED".equals(statusCode))
            throw new IllegalStateException("FAILED 상태의 주문만 재처리할 수 있습니다: " + statusCode);
        this.statusCode = "RECEIVED";
        this.cancelReasonCode = null;
    }
}
