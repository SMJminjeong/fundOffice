package com.portfolio.fundoffice.repository;

import com.portfolio.fundoffice.domain.control.ApprovalRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApprovalRequestRepository extends JpaRepository<ApprovalRequest, Long> {
    List<ApprovalRequest> findByStatusCodeOrderByRequestedAtDesc(String statusCode); // 승인함
}
