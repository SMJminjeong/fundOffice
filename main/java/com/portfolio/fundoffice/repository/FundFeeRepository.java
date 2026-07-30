package com.portfolio.fundoffice.repository;

import com.portfolio.fundoffice.domain.fund.FundFee;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FundFeeRepository extends JpaRepository<FundFee, Long> {
    List<FundFee> findByFundIdAndFeeTypeCode(Long fundId, String feeTypeCode);
}
