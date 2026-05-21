package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.scheduling;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.SchedulingType;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** 즉시 처리 핸들러 — 대기 없이 바로 처리. */
@Component
@Order(1)
@RequiredArgsConstructor
public class ImmediateOrderHandler extends OrderSchedulingHandler {

    private final OrderItemDispatcher dispatcher;

    @Override
    public SchedulingType schedulingType() { return SchedulingType.IMMEDIATE; }

    @Override
    public boolean canExecuteNow(ProductOrder order) { return true; }

    @Override
    protected void dispatchItems(ProductOrder order) {
        dispatcher.dispatch(order);
    }
}
