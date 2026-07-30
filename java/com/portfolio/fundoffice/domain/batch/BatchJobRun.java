package com.portfolio.fundoffice.domain.batch;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name = "batch_job_run")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BatchJobRun {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "run_id") private Long id;

    @Column(name = "job_type_code") private String jobTypeCode;   // JOB_TYPE
    @Column(name = "business_date") private LocalDate businessDate;
    @Column(name = "status_code") private String statusCode;      // JOB_STATUS
    @Column(name = "started_at") private LocalDateTime startedAt;
    @Column(name = "ended_at") private LocalDateTime endedAt;
    @Column(name = "total_cnt") private int totalCnt;
    @Column(name = "fail_cnt") private int failCnt;
    private String message;

    public static BatchJobRun start(String jobType, LocalDate businessDate) {
        BatchJobRun run = new BatchJobRun();
        run.jobTypeCode = jobType; run.businessDate = businessDate;
        run.statusCode = "RUNNING"; run.startedAt = LocalDateTime.now();
        return run;
    }
    public void success(int total, String message) { finish("SUCCESS", total, 0, message); }
    public void fail(int total, int fail, String message) { finish("FAILED", total, fail, message); }
    public void skip(String message) { finish("SKIPPED", 0, 0, message); }   // 휴장(v0.7)
    private void finish(String status, int total, int fail, String message) {
        this.statusCode = status; this.totalCnt = total; this.failCnt = fail;
        this.message = message; this.endedAt = LocalDateTime.now();
    }
}
