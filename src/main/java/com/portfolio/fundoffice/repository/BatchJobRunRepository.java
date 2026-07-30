package com.portfolio.fundoffice.repository;

import com.portfolio.fundoffice.domain.batch.BatchJobRun;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BatchJobRunRepository extends JpaRepository<BatchJobRun, Long> {
    List<BatchJobRun> findTop30ByOrderByStartedAtDesc();
}
