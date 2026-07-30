package com.portfolio.fundoffice.strategy.nav;

import com.portfolio.fundoffice.repository.FundRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

/** 개발·시연용 — 직전값 기준 소폭 랜덤 변동을 흉내낸다 */
@Component
@ConditionalOnProperty(name = "nav.provider", havingValue = "mock", matchIfMissing = true)
public class MockNavProvider implements NavProvider {

    private final FundRepository fundRepository;
    private final Random random = new Random();

    public MockNavProvider(FundRepository fundRepository) {
        this.fundRepository = fundRepository;
    }

    @Override public String sourceCode() { return "MOCK"; }

    @Override
    public List<NavQuote> fetch(LocalDate baseDate) {
        return fundRepository.findAll().stream()
                .map(fund -> new NavQuote(
                        fund.getFundCode(), baseDate,
                        BigDecimal.valueOf(1000 + random.nextDouble() * 300)
                                  .setScale(4, RoundingMode.HALF_UP)))
                .toList();
    }
}
