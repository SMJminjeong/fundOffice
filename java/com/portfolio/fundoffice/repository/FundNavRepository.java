package com.portfolio.fundoffice.repository;

import com.portfolio.fundoffice.domain.fund.FundNav;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FundNavRepository extends JpaRepository<FundNav, Long> {
    Optional<FundNav> findByFundIdAndBaseDate(Long fundId, LocalDate baseDate);
    List<FundNav> findByFundIdOrderByBaseDateDesc(Long fundId);
    List<FundNav> findByBaseDateAndFixedYnFalse(LocalDate baseDate);
}
