package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.validation;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.OrdBusinessErrorMessage;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.SchedulingType;

import java.time.LocalDateTime;

/**
 * 예약 주문 실행 시점 재검증 — order=4.
 * IMMEDIATE 주문은 skip. RESERVATION / RESERVATION_SALE 에서만 동작.
 */
public class ReservationRevalidator implements OrderValidator {

    @Override
    public int order() { return 4; }

    @Override
    public void validate(ProductOrder order) {
        if (order.getSchedulingType() == SchedulingType.IMMEDIATE) return;

        if (order.getReservationDate() == null) {
            throw new IllegalStateException("예약 주문에 reservationDate가 없습니다.");
        }

        if (!order.getReservationDate().isAvailable(LocalDateTime.now())) {
            throw new IllegalStateException(
                    OrdBusinessErrorMessage.INVALID_SCHEDULING_DATE.message());
        }
    }
}
