package com.portfolio.fundoffice.strategy.fee;

import com.portfolio.fundoffice.domain.fund.FundFee;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** FEE_BASE=PROFIT — 이익금 x 율. 손실이면 0 (v0.6 대표 케이스: 90일 미만 환매 시 이익금의 70%) */
@Component
public class ProfitBaseFeeCalculator implements FeeCalculator {

    @Override public String supportsFeeBase() { return "PROFIT"; }

    @Override
    public BigDecimal calculate(FundFee fee, FeeContext ctx) {
        if (!fee.appliesTo(ctx.holdingDays())) return BigDecimal.ZERO;
        return ctx.profit().multiply(fee.getFeeRate())
                  .setScale(0, RoundingMode.DOWN);
    }
}
