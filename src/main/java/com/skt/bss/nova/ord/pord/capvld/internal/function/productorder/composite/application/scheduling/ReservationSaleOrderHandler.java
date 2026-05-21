package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.scheduling;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.validation.OrderValidatorChain;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.SchedulingType;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/** 예약판매 처리 핸들러 — 예약판매 오픈일 도래 후 처리. */
@Component
@Order(3)
@RequiredArgsConstructor
public class ReservationSaleOrderHandler extends OrderSchedulingHandler {

    private final OrderItemDispatcher dispatcher;
    @Qualifier("revalidatorChain")
    private final OrderValidatorChain revalidatorChain;

    @Override
    public SchedulingType schedulingType() { return SchedulingType.RESERVATION_SALE; }

    @Override
    public boolean canExecuteNow(ProductOrder order) {
        if (order.getReservationDate() == null) return false;
        return order.getReservationDate().isAvailable(LocalDateTime.now());
    }

    @Override
    protected void validateAtExecution(ProductOrder order) {
        revalidatorChain.validate(order);
    }

    @Override
    protected void dispatchItems(ProductOrder order) {
        dispatcher.dispatch(order);
    }
}
