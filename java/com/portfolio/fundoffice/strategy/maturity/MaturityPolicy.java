package com.portfolio.fundoffice.strategy.maturity;

import com.portfolio.fundoffice.domain.fund.Fund;
import java.time.LocalDate;
import java.util.Optional;

/** 만기 정책(v0.4) — structure_type_code(STRUCTURE_TYPE)별 구현체가 분기 */
public interface MaturityPolicy {
    String supportsStructureType();

    /** 계약 체결 시 계약 만기일 산출. 만기 없는 구조면 empty */
    Optional<LocalDate> resolveContractMaturity(Fund fund, LocalDate contractDate);
}
