package com.portfolio.fundoffice.strategy.maturity;

import com.portfolio.fundoffice.domain.fund.Fund;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class MaturityPolicyResolver {

    private final Map<String, MaturityPolicy> policies;

    public MaturityPolicyResolver(List<MaturityPolicy> impls) {
        this.policies = impls.stream()
                .collect(Collectors.toMap(MaturityPolicy::supportsStructureType, Function.identity()));
    }

    public Optional<LocalDate> resolveContractMaturity(Fund fund, LocalDate contractDate) {
        MaturityPolicy policy = policies.get(fund.getStructureTypeCode());
        if (policy == null)
            throw new IllegalStateException("지원하지 않는 구조유형: " + fund.getStructureTypeCode());
        return policy.resolveContractMaturity(fund, contractDate);
    }
}
