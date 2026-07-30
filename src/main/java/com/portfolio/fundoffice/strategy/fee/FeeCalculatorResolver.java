package com.portfolio.fundoffice.strategy.fee;

import com.portfolio.fundoffice.domain.fund.FundFee;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 스프링이 주입한 FeeCalculator 구현체들을 FEE_BASE 코드로 라우팅 — if/else 없는 분기 */
@Component
public class FeeCalculatorResolver {

    private final Map<String, FeeCalculator> calculators;

    public FeeCalculatorResolver(List<FeeCalculator> impls) {
        this.calculators = impls.stream()
                .collect(Collectors.toMap(FeeCalculator::supportsFeeBase, Function.identity()));
    }

    public BigDecimal calculate(FundFee fee, FeeContext context) {
        FeeCalculator calculator = calculators.get(fee.getFeeBaseCode());
        if (calculator == null)
            throw new IllegalStateException("지원하지 않는 수수료 계산기준: " + fee.getFeeBaseCode());
        return calculator.calculate(fee, context);
    }
}
