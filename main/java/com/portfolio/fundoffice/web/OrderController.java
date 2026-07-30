package com.portfolio.fundoffice.web;

import com.portfolio.fundoffice.service.OrderMonitoringService;
import com.portfolio.fundoffice.web.dto.Dtos.OrderResponse;
import com.portfolio.fundoffice.web.dto.Dtos.ReprocessRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** MVP 1: 주문 모니터링 API */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderMonitoringService orderService;

    public OrderController(OrderMonitoringService orderService) {
        this.orderService = orderService;
    }

    /** 상태별 주문 목록 — GET /api/orders?status=FAILED */
    @GetMapping
    @Transactional(readOnly = true)
    public List<OrderResponse> list(@RequestParam(required = false) String status) {
        return orderService.findOrders(status).stream().map(OrderResponse::from).toList();
    }

    /** FAILED 재처리 — 사유 필수, audit_log 기록(v0.7) */
    @PostMapping("/{orderId}/reprocess")
    public void reprocess(@PathVariable Long orderId,
                          @AuthenticationPrincipal String loginId,
                          @Valid @RequestBody ReprocessRequest request) {
        orderService.reprocess(orderId, loginId, request.reason());
    }
}
