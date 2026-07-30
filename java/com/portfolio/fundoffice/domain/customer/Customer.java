package com.portfolio.fundoffice.domain.customer;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name = "customer")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Customer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id") private Long id;

    @Column(name = "customer_name") private String customerName;
    @Column(name = "birth_date") private LocalDate birthDate;
    @Column(name = "invest_profile_code") private String investProfileCode; // INVEST_PROFILE — 적합성 대조
    @Column(name = "status_code") private String statusCode;                // CUSTOMER_STATUS
    private String phone;
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}
