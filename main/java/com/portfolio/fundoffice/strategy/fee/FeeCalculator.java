package com.portfolio.fundoffice.strategy.fee;

import com.portfolio.fundoffice.domain.fund.FundFee;
import java.math.BigDecimal;

/**
 * 수수료 계산 전략(v0.6) — fee_base_code(FEE_BASE)별 구현체가 분기.
 * 예) "90일 미만 환매 시 이익금의 70%" = PROFIT 기준 + min_holding_days 90
 */
public interface FeeCalculator {
    /** 이 전략이 담당하는 FEE_BASE 코드 */
    String supportsFeeBase();

    /** 수수료액 계산. 보유일 조건(min_holding_days) 미해당이면 0 */
    BigDecimal calculate(FundFee fee, FeeContext context);
}
