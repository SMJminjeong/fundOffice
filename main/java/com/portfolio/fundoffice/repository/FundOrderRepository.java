package com.portfolio.fundoffice.repository;

import com.portfolio.fundoffice.domain.order.FundOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FundOrderRepository extends JpaRepository<FundOrder, Long> {
    List<FundOrder> findByStatusCodeOrderByReceivedAtDesc(String statusCode);  // 주문 모니터링(MVP)
    List<FundOrder> findAllByOrderByReceivedAtDesc();
}
