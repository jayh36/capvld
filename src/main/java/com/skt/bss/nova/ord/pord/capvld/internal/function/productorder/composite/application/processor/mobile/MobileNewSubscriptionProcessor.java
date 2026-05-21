package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.processor.mobile;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.processor.AbstractOrderItemProcessor;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrderItem;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderType;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.ProductType;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** 이동전화 신규가입 — 번호할당 · 계약생성. */
@Component
@Order(1)
public class MobileNewSubscriptionProcessor extends AbstractOrderItemProcessor {

    @Override
    public boolean supports(ProductType productType, OrderType orderType) {
        return productType == ProductType.MOBILE
                && orderType == OrderType.NEW_SUBSCRIPTION;
    }

    // @Override
    // protected void preProcess(ProductOrderItem item, ProductOrder order) {
    //     // 번호자원이 있는 item만 예약
    //     if (item.getNumberResourceRef() == null || item.getNumberResourceRef().isEmpty()) {
    //         return;
    //     }
    //     item.getNumberResourceRef()
    //         .forEach(ref -> apiNumberResourceService.reserve(ref.getValue()));
    // }

    @Override
    protected void doProcess(ProductOrderItem item, ProductOrder order) {
        System.out.println("[MOBILE-NEW] 번호할당 및 계약생성 itemId=" + item.getId());
        // 실제 구현: ApiNumberResourceService.allocate() + ApiContractService.create()
    }
}
