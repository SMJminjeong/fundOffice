package com.portfolio.fundoffice.strategy.nav;

import java.time.LocalDate;
import java.util.List;

/** 기준가 공급 어댑터 — Mock/공공데이터 구현체 교체 가능 (확정 데이터 전략) */
public interface NavProvider {
    /** NAV_SOURCE 코드 */
    String sourceCode();

    /** 대상 기준일의 전 펀드 기준가 조회 */
    List<NavQuote> fetch(LocalDate baseDate);
}
