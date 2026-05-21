package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.scheduling.OrderSchedulingHandler;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * SchedulingType에 맞는 OrderSchedulingHandler를 선택해 처리를 위임.
 * 실제 구현에서는 @Async로 비동기 실행.
 */
@Service
@RequiredArgsConstructor
public class ProductOrderOrchestrationService {

    private final List<OrderSchedulingHandler> handlers;

    public void process(ProductOrder order) {
        handlers.stream()
                .filter(h -> h.schedulingType() == order.getSchedulingType())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No handler for schedulingType: " + order.getSchedulingType()))
                .execute(order);
    }
}
