package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.validation;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;

import java.util.Comparator;
import java.util.List;

/** OrderValidator 목록을 order() 오름차순으로 순차 실행 (fail-fast). */
public class OrderValidatorChain {

    private final List<OrderValidator> validators;

    public OrderValidatorChain(List<OrderValidator> validators) {
        this.validators = validators.stream()
                .sorted(Comparator.comparingInt(OrderValidator::order))
                .toList();
    }

    public void validate(ProductOrder order) {
        for (OrderValidator validator : validators) {
            validator.validate(order); // 예외 발생 시 즉시 중단 (fail-fast)
        }
    }
}
