package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.scheduling;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.processor.OrderItemProcessor;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrderItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * ProductOrder 내 모든 item을 우선순위 순서로 Processor에 위임.
 * @Order 기준으로 정렬된 processors 목록에서 supports()=true인 첫 번째 선택.
 * DefaultOrderItemProcessor(@Order(999))가 항상 fallback으로 동작.
 */
@Component
@RequiredArgsConstructor
public class OrderItemDispatcher {

    private final List<OrderItemProcessor> processors;

    public void dispatch(ProductOrder order) {
        order.getOrderSet().forEach(set ->
            set.getProductOrderItem().forEach(item -> process(item, order))
        );
    }

    private void process(ProductOrderItem item, ProductOrder order) {
        processors.stream()
                .filter(p -> p.supports(item.getProductType(), order.getOrderType()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No processor found for productType=" + item.getProductType()
                        + " orderType=" + order.getOrderType()))
                .process(item, order);
    }
}
