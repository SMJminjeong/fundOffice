package com.portfolio.fundoffice.domain.control;

import com.portfolio.fundoffice.domain.operator.Operator;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;

/** 승인 요청 — Maker-Checker 통제(v0.7). 승인 전에는 원본 데이터 불변 */
@Entity @Table(name = "approval_request")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ApprovalRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "approval_id") private Long id;

    @Column(name = "approval_type_code") private String approvalTypeCode; // APPROVAL_TYPE
    @Column(name = "target_table") private String targetTable;
    @Column(name = "target_pk") private String targetPk;
    @JdbcTypeCode(SqlTypes.JSON) private String payload;                  // 요청 내용
    private String reason;
    @Column(name = "status_code") private String statusCode;              // APPROVAL_STATUS

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "requested_by")
    private Operator requestedBy;                                         // Maker
    @Column(name = "requested_at", insertable = false, updatable = false)
    private LocalDateTime requestedAt;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "approved_by")
    private Operator approvedBy;                                          // Checker
    @Column(name = "decided_at") private LocalDateTime decidedAt;
    @Column(name = "reject_reason") private String rejectReason;

    public void approve(Operator checker) {
        requireDecidable(checker);
        this.statusCode = "APPROVED"; this.approvedBy = checker; this.decidedAt = LocalDateTime.now();
    }

    public void reject(Operator checker, String rejectReason) {
        requireDecidable(checker);
        this.statusCode = "REJECTED"; this.approvedBy = checker;
        this.rejectReason = rejectReason; this.decidedAt = LocalDateTime.now();
    }

    private void requireDecidable(Operator checker) {
        if (!"REQUESTED".equals(statusCode))
            throw new IllegalStateException("이미 처리된 요청입니다: " + statusCode);
        if (!checker.isSupervisor())
            throw new IllegalStateException("승인 권한이 없습니다(SUPERVISOR 필요)");
        if (checker.getId().equals(requestedBy.getId()))
            throw new IllegalStateException("본인이 요청한 건은 승인할 수 없습니다");   // 자기승인 금지
    }
}
