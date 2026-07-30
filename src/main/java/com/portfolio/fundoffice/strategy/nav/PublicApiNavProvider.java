package com.portfolio.fundoffice.strategy.nav;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.List;

/**
 * 공공데이터포털(금융위 펀드기준가) 연동 구현체 — 스텁.
 * TODO: 기준일자 다음 영업일 13시 이후 갱신되는 특성 반영, numOfRows/pageNo 분할 조회
 */
@Component
@ConditionalOnProperty(name = "nav.provider", havingValue = "public-api")
public class PublicApiNavProvider implements NavProvider {

    @Override public String sourceCode() { return "PUBLIC_API"; }

    @Override
    public List<NavQuote> fetch(LocalDate baseDate) {
        throw new UnsupportedOperationException("공공데이터포털 연동 예정 — API 활용신청 승인 후 구현");
    }
}
