package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.presentation.dto;

/** 주문 다건 조회 요청 DTO. null 필드는 조건에서 제외됩니다. */
public record ProductOrderSearchReq(
        String tenantId,
        String customerId,
        String state,
        String orderType,
        String schedulingType
) {}
