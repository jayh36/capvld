package com.skt.bss.nova.ord.pord.capvld.config;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.validation.*;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class AppConfig {

    @Bean
    public Map<String, ProductOrder> orderStore() {
        return new ConcurrentHashMap<>();
    }

    @Bean("orderValidatorChain")
    public OrderValidatorChain orderValidatorChain() {
        return new OrderValidatorChain(List.of(
                new DuplicateOrderValidator(new HashSet<>()),
                new CustomerQualificationValidator(null),   // null = 스텁 전체 허용
                new ProductPolicyValidator(true),
                new ChangeOrderSingleItemValidator()
        ));
    }

    @Bean("revalidatorChain")
    public OrderValidatorChain revalidatorChain() {
        return new OrderValidatorChain(List.of(new ReservationRevalidator()));
    }
}
