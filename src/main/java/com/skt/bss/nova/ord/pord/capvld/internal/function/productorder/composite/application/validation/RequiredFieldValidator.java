package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.validation;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto.CreateOrderCommand;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.OrdBusinessErrorMessage;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** 필수 필드 검증 — order=1. customerId, orderType, 최소 1개 아이템 존재 확인. */
@Component
@Order(1)
public class RequiredFieldValidator implements CreateOrderValidator {

    @Override
    public int order() { return 1; }

    @Override
    public void validate(CreateOrderCommand command) {
        if (command.customerId() == null || command.customerId().isBlank()) {
            throw new IllegalArgumentException(
                    OrdBusinessErrorMessage.REQUIRED_CUSTOMER_ID.message());
        }
        if (command.orderType() == null) {
            throw new IllegalArgumentException(
                    OrdBusinessErrorMessage.INVALID_ORDER_TYPE.message());
        }
        boolean hasItem = command.orderSets().stream()
                .anyMatch(set -> !set.getProductOrderItem().isEmpty());
        if (!hasItem) {
            throw new IllegalArgumentException(
                    OrdBusinessErrorMessage.REQUIRED_ORDER_ITEM.message());
        }
    }
}
