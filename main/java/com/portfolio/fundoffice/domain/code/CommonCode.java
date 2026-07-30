package com.portfolio.fundoffice.domain.code;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "common_code")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CommonCode {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "code_id") private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "group_id")
    private CodeGroup group;

    private String code;
    @Column(name = "code_name") private String codeName;
    @Column(name = "sort_order") private int sortOrder;
    @Column(name = "use_yn") private boolean useYn;
}
