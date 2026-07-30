package com.portfolio.fundoffice.strategy.fee;

import java.math.BigDecimal;

/**
 * 수수료 계산 입력값.
 * @param transactionAmount 거래금액(환매금액 등)
 * @param principalAmount   원금 — 이익금 계산용(환매 좌수에 해당하는 매수원가)
 * @param holdingDays       보유일수 — min_holding_days 조건 판정용
 */
public record FeeContext(BigDecimal transactionAmount, BigDecimal principalAmount, long holdingDays) {
    public BigDecimal profit() {
        return transactionAmount.subtract(principalAmount).max(BigDecimal.ZERO);
    }
}
