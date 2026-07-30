package com.portfolio.fundoffice.service;

import com.portfolio.fundoffice.domain.batch.BatchJobRun;
import com.portfolio.fundoffice.repository.BatchJobRunRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

/**
 * MVP 3: 일 배치 파이프라인 — NAV_LOAD → NAV_FIX → (EXECUTE → SETTLE)
 * 모든 잡은 business_day 게이트를 통과해야 하며(휴장 SKIPPED, v0.7) batch_job_run에 이력을 남긴다.
 * EXECUTE/SETTLE은 다음 단계에서 구현 — 좌수 환산·FeeCalculator·잔고 반영.
 */
@Component
@ConditionalOnProperty(name = "batch.enabled", havingValue = "true", matchIfMissing = true)
public class DailyBatchScheduler {

    private final BusinessDayService businessDayService;
    private final NavService navService;
    private final BatchJobRunRepository runRepository;

    public DailyBatchScheduler(BusinessDayService businessDayService, NavService navService,
                               BatchJobRunRepository runRepository) {
        this.businessDayService = businessDayService;
        this.navService = navService;
        this.runRepository = runRepository;
    }

    @Scheduled(cron = "0 0 6 * * *")   // 매일 06:00 기준가 수집
    @Transactional
    public void navLoad() {
        runWithGate("NAV_LOAD", date -> navService.load(date));
    }

    @Scheduled(cron = "0 0 7 * * *")   // 매일 07:00 기준가 확정
    @Transactional
    public void navFix() {
        runWithGate("NAV_FIX", date -> navService.fix(date));
    }

    private void runWithGate(String jobType, java.util.function.Function<LocalDate, Integer> job) {
        LocalDate today = LocalDate.now();
        BatchJobRun run = runRepository.save(BatchJobRun.start(jobType, today));
        if (!businessDayService.isBusinessDay(today)) {          // 휴장 게이트(v0.7)
            run.skip("휴장일 — business_day 게이트");
            return;
        }
        try {
            int count = job.apply(today);
            run.success(count, null);
        } catch (Exception e) {
            run.fail(0, 0, e.getMessage());
        }
    }
}
