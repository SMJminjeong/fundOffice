package com.portfolio.fundoffice.strategy.maturity;

import com.portfolio.fundoffice.domain.fund.Fund;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.Optional;

/** OPEN_END(추가형/개방형) — 만기 없음, 수시 가입·환매 */
@Component
public class OpenEndMaturityPolicy implements MaturityPolicy {
    @Override public String supportsStructureType() { return "OPEN_END"; }
    @Override public Optional<LocalDate> resolveContractMaturity(Fund fund, LocalDate contractDate) {
        return Optional.empty();
    }
}
