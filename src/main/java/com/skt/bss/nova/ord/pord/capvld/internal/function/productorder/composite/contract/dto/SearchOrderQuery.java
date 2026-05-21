package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderType;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.SchedulingType;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderState;

/** 주문 다건 조회 조건. null 필드는 조건에서 제외됩니다. */
public record SearchOrderQuery(
        String tenantId,
        String customerId,
        OrderState state,
        OrderType orderType,
        SchedulingType schedulingType
) {}
