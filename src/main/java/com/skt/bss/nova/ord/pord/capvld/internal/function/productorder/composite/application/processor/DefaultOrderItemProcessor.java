package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.processor;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrderItem;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderType;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.ProductType;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** 전용 Processor가 없을 때 실행되는 fallback. supports()는 항상 true. */
@Component
@Order(999)
public class DefaultOrderItemProcessor extends AbstractOrderItemProcessor {

    @Override
    public boolean supports(ProductType productType, OrderType orderType) {
        return true;
    }

    @Override
    protected void doProcess(ProductOrderItem item, ProductOrder order) {
        System.out.println("[DEFAULT] 처리 productType=" + item.getProductType()
                + " code=" + item.getContractChangeCode()
                + " itemId=" + item.getId());
    }
}
