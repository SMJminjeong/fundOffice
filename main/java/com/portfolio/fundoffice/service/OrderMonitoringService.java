package com.portfolio.fundoffice.service;

import com.portfolio.fundoffice.domain.operator.Operator;
import com.portfolio.fundoffice.domain.order.FundOrder;
import com.portfolio.fundoffice.repository.FundOrderRepository;
import com.portfolio.fundoffice.repository.OperatorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

/** MVP 1: 주문 모니터링 — 상태별 목록 + FAILED 재처리(감사 기록 필수, v0.7) */
@Service
public class OrderMonitoringService {

    private final FundOrderRepository orderRepository;
    private final OperatorRepository operatorRepository;
    private final AuditService auditService;

    public OrderMonitoringService(FundOrderRepository orderRepository,
                                  OperatorRepository operatorRepository,
                                  AuditService auditService) {
        this.orderRepository = orderRepository;
        this.operatorRepository = operatorRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<FundOrder> findOrders(String statusCode) {
        return statusCode == null
                ? orderRepository.findAllByOrderByReceivedAtDesc()
                : orderRepository.findByStatusCodeOrderByReceivedAtDesc(statusCode);
    }

    /** FAILED → RECEIVED 재접수. audit_log에 REPROCESS + 사유 기록 */
    @Transactional
    public void reprocess(Long orderId, String operatorLoginId, String reason) {
        FundOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("주문 없음: " + orderId));
        Operator operator = operatorRepository.findByLoginId(operatorLoginId)
                .orElseThrow(() -> new IllegalArgumentException("운영자 없음: " + operatorLoginId));

        String before = order.getStatusCode();
        order.reprocess();
        auditService.record(operator, "REPROCESS", "fund_order", order.getId(),
                Map.of("status", before), Map.of("status", order.getStatusCode()), reason);
    }
}
