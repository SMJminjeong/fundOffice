package com.portfolio.fundoffice.domain.batch;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

/** 영업일 캘린더 — T+n 산출 단일 근거(v0.7) */
@Entity @Table(name = "business_day")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BusinessDay {
    @Id @Column(name = "cal_date") private LocalDate calDate;
    @Column(name = "is_business_day") private boolean businessDay;
    private String description;
}
