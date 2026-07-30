package com.portfolio.fundoffice.domain.control;

import com.portfolio.fundoffice.domain.operator.Operator;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;

/** 감사 이력 — 모든 운영자 행위 기록(v0.7) */
@Entity @Table(name = "audit_log")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "audit_id") private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "operator_id")
    private Operator operator;

    @Column(name = "action_code") private String actionCode;      // AUDIT_ACTION
    @Column(name = "target_table") private String targetTable;
    @Column(name = "target_pk") private String targetPk;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name = "before_value") private String beforeValue;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name = "after_value") private String afterValue;
    private String reason;                                        // 사유 필수
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    private AuditLog(Operator operator, String actionCode, String targetTable, String targetPk,
                     String beforeValue, String afterValue, String reason) {
        this.operator = operator; this.actionCode = actionCode; this.targetTable = targetTable;
        this.targetPk = targetPk; this.beforeValue = beforeValue; this.afterValue = afterValue;
        this.reason = reason;
    }
}
