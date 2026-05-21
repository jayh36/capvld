package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.processor.mobile;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.processor.AbstractOrderItemProcessor;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrderItem;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderType;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.ProductType;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** 이동전화 해지 — 위약금 · 환급 계산. */
@Component
@Order(2)
public class MobileTerminationProcessor extends AbstractOrderItemProcessor {

    @Override
    public boolean supports(ProductType productType, OrderType orderType) {
        return productType == ProductType.MOBILE
                && orderType == OrderType.TERMINATION;
    }

    @Override
    protected void doProcess(ProductOrderItem item, ProductOrder order) {
        System.out.println("[MOBILE-TERM] 위약금/환급 계산 itemId=" + item.getId());
        // 실제 구현: ApiBillingService.calculatePenalty() + ApiContractService.terminate()
    }
}
