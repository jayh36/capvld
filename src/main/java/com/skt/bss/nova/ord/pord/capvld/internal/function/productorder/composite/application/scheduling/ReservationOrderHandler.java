package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.scheduling;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.validation.OrderValidatorChain;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.SchedulingType;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/** 예약 처리 핸들러 — 처리가능일 대기 + 실행 시점 재검증. */
@Component
@Order(2)
@RequiredArgsConstructor
public class ReservationOrderHandler extends OrderSchedulingHandler {

    private final OrderItemDispatcher dispatcher;
    @Qualifier("revalidatorChain")
    private final OrderValidatorChain revalidatorChain;

    @Override
    public SchedulingType schedulingType() { return SchedulingType.RESERVATION; }

    @Override
    public boolean canExecuteNow(ProductOrder order) {
        if (order.getReservationDate() == null) return false;
        return order.getReservationDate().isAvailable(LocalDateTime.now());
    }

    @Override
    protected void validateAtExecution(ProductOrder order) {
        revalidatorChain.validate(order); // 예약접수 시점과 예약 실행 시점 모두 검증
    }

    @Override
    protected void dispatchItems(ProductOrder order) {
        dispatcher.dispatch(order);
    }
}
