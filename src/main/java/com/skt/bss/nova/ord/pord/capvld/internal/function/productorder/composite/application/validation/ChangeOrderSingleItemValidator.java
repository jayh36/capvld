package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.validation;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.OrdBusinessErrorMessage;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderType;

/** 변경 주문 단건 제한 — order=4. CHANGE 유형일 때만 실행. */
public class ChangeOrderSingleItemValidator implements OrderValidator {

    @Override
    public int order() { return 4; }

    @Override
    public void validate(ProductOrder order) {
        if (order.getOrderType() != OrderType.CHANGE) return;

        long itemCount = order.getOrderSet().stream()
                .flatMap(set -> set.getProductOrderItem().stream())
                .count();

        if (itemCount > 1) {
            throw new IllegalStateException(
                    OrdBusinessErrorMessage.CHANGE_ORDER_SINGLE_ITEM_ONLY.message());
        }
    }
}
