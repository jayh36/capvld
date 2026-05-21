package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.validation;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto.CreateOrderCommand;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.OrdBusinessErrorMessage;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.SchedulingType;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/** 예약 일자 검증 — order=2. 예약/예약판매 주문 시 reservationDate 필수 및 미래 일자 확인. */
@Component
@Order(2)
public class ReservationDateValidator implements CreateOrderValidator {

    @Override
    public int order() { return 2; }

    @Override
    public void validate(CreateOrderCommand command) {
        if (command.schedulingType() == SchedulingType.IMMEDIATE) return;

        if (command.reservationDate() == null
                || !command.reservationDate().isAvailable(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    OrdBusinessErrorMessage.INVALID_SCHEDULING_DATE.message());
        }
    }
}
