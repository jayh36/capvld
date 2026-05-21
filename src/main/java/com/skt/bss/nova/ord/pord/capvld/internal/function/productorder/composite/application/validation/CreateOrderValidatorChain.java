package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.validation;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto.CreateOrderCommand;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/** CreateOrderValidator 목록을 order() 오름차순으로 순차 실행 (fail-fast). */
@Component
public class CreateOrderValidatorChain {

    private final List<CreateOrderValidator> validators;

    public CreateOrderValidatorChain(List<CreateOrderValidator> validators) {
        this.validators = validators.stream()
                .sorted(Comparator.comparingInt(CreateOrderValidator::order))
                .toList();
    }

    public void validate(CreateOrderCommand command) {
        for (CreateOrderValidator validator : validators) {
            validator.validate(command);
        }
    }
}
