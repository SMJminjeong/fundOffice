package com.portfolio.fundoffice.domain.fund;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity @Table(name = "fund_terms")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FundTerms {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "terms_id") private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "fund_id")
    private Fund fund;

    @Column(name = "terms_type_code") private String termsTypeCode; // TERMS_TYPE
    private String version;                                          // 약관 버전(v0.3)
    @Column(name = "effective_date") private LocalDate effectiveDate;
    @Column(name = "file_path") private String filePath;
}
