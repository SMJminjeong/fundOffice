package com.portfolio.fundoffice.domain.code;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "code_group")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CodeGroup {
    @Id @Column(name = "group_id") private String groupId;
    @Column(name = "group_name") private String groupName;
    private String description;
}
