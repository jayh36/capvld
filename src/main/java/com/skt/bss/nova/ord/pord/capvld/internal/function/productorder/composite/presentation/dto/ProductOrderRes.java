package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.presentation.dto;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;

import java.time.LocalDateTime;
import java.util.List;

/** 주문 응답 DTO. */
public record ProductOrderRes(
        String id,
        String tenantId,
        String customerId,
        String orderType,
        String schedulingType,
        String state,
        LocalDateTime orderDate,
        LocalDateTime completionDate,
        List<OrderSetRes> orderSets
) {
    public record OrderSetRes(
            String setId,
            List<ItemRes> items
    ) {}

    public record ItemRes(
            String id,
            String setId,
            String productType,
            String state
    ) {}

    public static ProductOrderRes from(ProductOrder order) {
        List<OrderSetRes> sets = order.getOrderSet().stream()
                .map(set -> new OrderSetRes(
                        set.getSetId(),
                        set.getProductOrderItem().stream()
                                .map(item -> new ItemRes(
                                        item.getId(),
                                        item.getSetId(),
                                        item.getProductType() != null ? item.getProductType().name() : null,
                                        item.getState().name()
                                ))
                                .toList()
                ))
                .toList();

        return new ProductOrderRes(
                order.getId(),
                order.getTenantId(),
                order.getCustomerId(),
                order.getOrderType() != null ? order.getOrderType().name() : null,
                order.getSchedulingType() != null ? order.getSchedulingType().name() : null,
                order.getState().name(),
                order.getOrderDate(),
                order.getCompletionDate(),
                sets
        );
    }
}
