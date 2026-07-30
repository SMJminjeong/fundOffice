package com.portfolio.fundoffice.domain.operator;

import jakarta.persistence.*;
import lombok.*;

/** 운영자 — 백오피스 로그인 주체(v0.2). SUPERVISOR가 승인 권한(v0.7) */
@Entity @Table(name = "operator")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Operator {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "operator_id") private Long id;

    @Column(name = "login_id") private String loginId;
    @Column(name = "password_hash") private String passwordHash;
    @Column(name = "operator_name") private String operatorName;
    @Column(name = "role_code") private String roleCode;   // OPERATOR_ROLE
    private String status;

    public boolean isSupervisor() { return "SUPERVISOR".equals(roleCode) || "ADMIN".equals(roleCode); }
}
