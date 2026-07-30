package com.portfolio.fundoffice.repository;

import com.portfolio.fundoffice.domain.fund.Fund;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FundRepository extends JpaRepository<Fund, Long> {
}
