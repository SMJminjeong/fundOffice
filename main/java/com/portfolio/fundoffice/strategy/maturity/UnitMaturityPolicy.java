package com.portfolio.fundoffice.strategy.maturity;

import com.portfolio.fundoffice.domain.fund.Fund;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.Optional;

/** UNIT(단위형) — 모집 후 추가가입 불가, 상품 만기 적용. ⚠ 구조유형 목록은 원본 대조 후 확정 */
@Component
public class UnitMaturityPolicy implements MaturityPolicy {
    @Override public String supportsStructureType() { return "UNIT"; }
    @Override public Optional<LocalDate> resolveContractMaturity(Fund fund, LocalDate contractDate) {
        return Optional.ofNullable(fund.getMaturityDate());
    }
}
