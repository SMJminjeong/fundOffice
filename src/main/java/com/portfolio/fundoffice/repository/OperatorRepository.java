package com.portfolio.fundoffice.repository;

import com.portfolio.fundoffice.domain.operator.Operator;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OperatorRepository extends JpaRepository<Operator, Long> {
    Optional<Operator> findByLoginId(String loginId);
}
