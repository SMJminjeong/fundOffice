package com.portfolio.fundoffice.domain.fund;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name = "fund_company")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FundCompany {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "company_id") private Long id;

    @Column(name = "company_name") private String companyName;
    private String status;
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}
