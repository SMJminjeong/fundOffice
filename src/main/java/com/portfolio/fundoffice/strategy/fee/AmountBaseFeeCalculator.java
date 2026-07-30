package com.portfolio.fundoffice.strategy.fee;

import com.portfolio.fundoffice.domain.fund.FundFee;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** FEE_BASE=AMOUNT — 거래금액 x 율 */
@Component
public class AmountBaseFeeCalculator implements FeeCalculator {

    @Override public String supportsFeeBase() { return "AMOUNT"; }

    @Override
    public BigDecimal calculate(FundFee fee, FeeContext ctx) {
        if (!fee.appliesTo(ctx.holdingDays())) return BigDecimal.ZERO;
        return ctx.transactionAmount().multiply(fee.getFeeRate())
                  .setScale(0, RoundingMode.DOWN);   // 원 단위 절사
    }
}
