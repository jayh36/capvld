package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.processor.wire;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.processor.AbstractOrderItemProcessor;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrderItem;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderType;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.ProductType;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** 유선상품 신규가입 — 설치일정 · 장비 배정. */
@Component
@Order(3)
public class WireNewSubscriptionProcessor extends AbstractOrderItemProcessor {

    @Override
    public boolean supports(ProductType productType, OrderType orderType) {
        return productType == ProductType.WIRE
                && orderType == OrderType.NEW_SUBSCRIPTION;
    }

    @Override
    protected void doProcess(ProductOrderItem item, ProductOrder order) {
        System.out.println("[WIRE-NEW] 설치일정 및 장비배정 itemId=" + item.getId());
        // 실제 구현: 설치 일정 배정 + 장비 코드 할당
    }
}
