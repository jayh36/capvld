package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.validation;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.OrdBusinessErrorMessage;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;

import java.util.Set;

/**
 * 중복 주문 검증 — order=1 (가장 먼저 실행).
 * 실제 구현 시 DB 조회로 대체.
 */
public class DuplicateOrderValidator implements OrderValidator {

    private final Set<String> processedOrderKeys; // stub: customerId+orderType 조합

    public DuplicateOrderValidator(Set<String> processedOrderKeys) {
        this.processedOrderKeys = processedOrderKeys;
    }

    @Override
    public int order() { return 1; }

    @Override
    public void validate(ProductOrder order) {
        String key = order.getCustomerId() + ":" + order.getOrderType();
        if (processedOrderKeys.contains(key)) {
            throw new IllegalStateException(
                    OrdBusinessErrorMessage.DUPLICATE_ORDER.message());
        }
    }
}
