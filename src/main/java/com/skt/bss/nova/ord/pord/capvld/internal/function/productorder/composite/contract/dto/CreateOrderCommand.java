package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.DateRange;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.OrderSet;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.RelatedParty;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderType;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.SchedulingType;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 주문 생성 커맨드.
 * 생성 시 필요한 필드만 담으며, id는 외부에서 주입하거나 서비스에서 생성.
 */
public record CreateOrderCommand(
        String id,
        String tenantId,
        String customerId,
        OrderType orderType,
        SchedulingType schedulingType,
        DateRange reservationDate,
        LocalDateTime expiryDate,
        List<OrderSet> orderSets,
        List<RelatedParty> relatedParties
) {
    public CreateOrderCommand {
        if (schedulingType == null) schedulingType = SchedulingType.IMMEDIATE;
        if (orderSets == null) orderSets = List.of();
        if (relatedParties == null) relatedParties = List.of();
    }
}
