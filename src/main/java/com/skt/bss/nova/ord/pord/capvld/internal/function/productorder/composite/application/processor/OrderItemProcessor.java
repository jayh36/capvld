package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.processor;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrderItem;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderType;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.ProductType;

/** 상품유형 × 주문유형별 처리 전략 인터페이스 (Strategy). */
public interface OrderItemProcessor {

    /** 이 processor가 처리할 수 있는 조합인지 판단. */
    boolean supports(ProductType productType, OrderType orderType);

    /** 실제 처리 수행. */
    void process(ProductOrderItem item, ProductOrder order);
}
