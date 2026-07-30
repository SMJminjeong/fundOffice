package com.portfolio.fundoffice.service;

import com.portfolio.fundoffice.domain.batch.BusinessDay;
import com.portfolio.fundoffice.repository.BusinessDayRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

/** 영업일 판정·T+n 산출(v0.7) — business_day 테이블이 단일 근거 */
@Service
public class BusinessDayService {

    private final BusinessDayRepository businessDayRepository;

    public BusinessDayService(BusinessDayRepository businessDayRepository) {
        this.businessDayRepository = businessDayRepository;
    }

    public boolean isBusinessDay(LocalDate date) {
        return businessDayRepository.findById(date)
                .map(BusinessDay::isBusinessDay)
                .orElseThrow(() -> new IllegalStateException("영업일 캘린더에 없는 날짜: " + date));
    }

    /** date 이후 n번째 영업일 (T+n 결제일 산출) */
    public LocalDate addBusinessDays(LocalDate date, int n) {
        List<BusinessDay> upcoming =
                businessDayRepository.findByCalDateAfterAndBusinessDayTrueOrderByCalDateAsc(date);
        if (upcoming.size() < n)
            throw new IllegalStateException("영업일 캘린더 범위 부족 — 다음 연도 시드 필요");
        return upcoming.get(n - 1).getCalDate();
    }
}
