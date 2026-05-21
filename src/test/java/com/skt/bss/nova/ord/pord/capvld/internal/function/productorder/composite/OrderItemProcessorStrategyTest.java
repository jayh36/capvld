package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.processor.DefaultOrderItemProcessor;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.processor.OrderItemProcessor;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.processor.mobile.MobileNewSubscriptionProcessor;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.processor.mobile.MobileTerminationProcessor;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.processor.wire.WireNewSubscriptionProcessor;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.scheduling.ImmediateOrderHandler;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.scheduling.OrderItemDispatcher;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.scheduling.OrderSchedulingHandler;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.validation.OrderValidatorChain;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.*;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DisplayName("OrderItemProcessor Strategy 테스트")
class OrderItemProcessorStrategyTest {

    private OrderItemDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        List<OrderItemProcessor> processors = List.of(
                new MobileNewSubscriptionProcessor(),
                new MobileTerminationProcessor(),
                new WireNewSubscriptionProcessor()
        );
        dispatcher = new OrderItemDispatcher(processors);
    }

    private ProductOrder buildOrderWith(ProductType productType, OrderType orderType) {
        ProductOrder order = ProductOrder.builder()
                .id("ORD-PROC-001").tenantId("SKT").customerId("CUST-001")
                .orderType(orderType)
                .schedulingType(SchedulingType.IMMEDIATE)
                .build();
        OrderSet set = OrderSet.builder().setId("SET-001").build();
        ProductOrderItem item = ProductOrderItem.builder()
                .id("ITEM-001").setId("SET-001")
                .productType(productType)
                .build();
        set.addItem(item);
        order.addOrderSet(set);

        order.submit(); // DRAFT → ACKNOWLEDGED (startProcess는 execute() 내부에서 처리)
        return order;
    }

    @Test
    @DisplayName("MOBILE + NEW_SUBSCRIPTION → MobileNewSubscriptionProcessor 선택")
    void mobileNewSubscription() {
        ProductOrder order = buildOrderWith(ProductType.MOBILE, OrderType.NEW_SUBSCRIPTION);
        order.startProcess(); // dispatcher 직접 호출 시 IN_PROGRESS 선행 필요
        assertThatCode(() -> dispatcher.dispatch(order)).doesNotThrowAnyException();
        assertThat(order.getState()).isEqualTo(OrderState.COMPLETED);
    }

    @Test
    @DisplayName("MOBILE + TERMINATION → MobileTerminationProcessor 선택")
    void mobileTermination() {
        ProductOrder order = buildOrderWith(ProductType.MOBILE, OrderType.TERMINATION);
        order.startProcess();
        assertThatCode(() -> dispatcher.dispatch(order)).doesNotThrowAnyException();
        assertThat(order.getState()).isEqualTo(OrderState.COMPLETED);
    }

    @Test
    @DisplayName("WIRE + NEW_SUBSCRIPTION → WireNewSubscriptionProcessor 선택")
    void wireNewSubscription() {
        ProductOrder order = buildOrderWith(ProductType.WIRE, OrderType.NEW_SUBSCRIPTION);
        order.startProcess();
        assertThatCode(() -> dispatcher.dispatch(order)).doesNotThrowAnyException();
        assertThat(order.getState()).isEqualTo(OrderState.COMPLETED);
    }

    @Test
    @DisplayName("TECH + NEW_SUBSCRIPTION → 전용 Processor 없음 → DefaultOrderItemProcessor fallback")
    void defaultFallback() {
        ProductOrder order = buildOrderWith(ProductType.TECH, OrderType.NEW_SUBSCRIPTION);
        order.startProcess();
        assertThatCode(() -> dispatcher.dispatch(order)).doesNotThrowAnyException();
        assertThat(order.getState()).isEqualTo(OrderState.COMPLETED);
    }

    @Test
    @DisplayName("즉시 주문 전체 흐름: ImmediateOrderHandler.execute() → COMPLETED (startProcess 자동 포함)")
    void immediateHandlerFullFlow() {
        ProductOrder order = buildOrderWith(ProductType.MOBILE, OrderType.NEW_SUBSCRIPTION);
        // execute() 내부에서 startProcess() 자동 호출 — 수동 호출 불필요
        OrderSchedulingHandler handler = new ImmediateOrderHandler(dispatcher);

        assertThatCode(() -> handler.execute(order)).doesNotThrowAnyException();
        assertThat(order.getState()).isEqualTo(OrderState.COMPLETED);
    }
}
