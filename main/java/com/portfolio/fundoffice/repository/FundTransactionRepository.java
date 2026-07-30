package com.portfolio.fundoffice.repository;

import com.portfolio.fundoffice.domain.transaction.FundTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FundTransactionRepository extends JpaRepository<FundTransaction, Long> {
    List<FundTransaction> findByContractIdOrderByTrxIdAsc(Long contractId);
}
