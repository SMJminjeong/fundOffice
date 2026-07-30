package com.portfolio.fundoffice.repository;

import com.portfolio.fundoffice.domain.batch.BusinessDay;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface BusinessDayRepository extends JpaRepository<BusinessDay, LocalDate> {
    List<BusinessDay> findByCalDateAfterAndBusinessDayTrueOrderByCalDateAsc(LocalDate date);
}
