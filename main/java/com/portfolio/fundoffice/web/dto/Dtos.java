package com.portfolio.fundoffice.web.dto;

import com.portfolio.fundoffice.domain.order.FundOrder;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class Dtos {
    private Dtos() {}

    public record LoginRequest(@NotBlank String loginId, @NotBlank String password) {}
    public record LoginResponse(String token, String operatorName, String roleCode) {}

    public record ReprocessRequest(@NotBlank String reason) {}   // 감사 사유 필수(v0.7)

    public record OrderResponse(Long orderId, String orderNo, String customerName, String fundName,
                                String orderTypeCode, String channelCode, BigDecimal orderAmount,
                                BigDecimal orderUnits, LocalDate baseDate, String statusCode,
                                String cancelReasonCode, LocalDateTime receivedAt) {
        public static OrderResponse from(FundOrder o) {
            return new OrderResponse(o.getId(), o.getOrderNo(),
                    o.getCustomer().getCustomerName(), o.getFund().getFundName(),
                    o.getOrderTypeCode(), o.getChannelCode(), o.getOrderAmount(), o.getOrderUnits(),
                    o.getBaseDate(), o.getStatusCode(), o.getCancelReasonCode(), o.getReceivedAt());
        }
    }
}
