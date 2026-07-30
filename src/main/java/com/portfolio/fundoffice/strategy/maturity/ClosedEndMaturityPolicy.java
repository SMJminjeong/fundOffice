package com.portfolio.fundoffice.strategy.maturity;

import com.portfolio.fundoffice.domain.fund.Fund;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.Optional;

/** CLOSED_END(폐쇄형) — 상품 만기가 곧 계약 만기. 중도해지 시 EARLY_REDEMPTION 수수료 연동 */
@Component
public class ClosedEndMaturityPolicy implements MaturityPolicy {
    @Override public String supportsStructureType() { return "CLOSED_END"; }
    @Override public Optional<LocalDate> resolveContractMaturity(Fund fund, LocalDate contractDate) {
        return Optional.ofNullable(fund.getMaturityDate());
    }
}
