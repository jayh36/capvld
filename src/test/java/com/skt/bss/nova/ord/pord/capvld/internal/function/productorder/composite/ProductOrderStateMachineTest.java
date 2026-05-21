package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.*;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.statemachine.ProductOrderStateMachine;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

@DisplayName("ProductOrder 상태 전이 테스트")
class ProductOrderStateMachineTest {

    private ProductOrderStateMachine stateMachine;

    @BeforeEach
    void setUp() {
        stateMachine = new ProductOrderStateMachine();
    }

    private ProductOrder buildOrder(String orderId, OrderType orderType) {
        ProductOrder order = ProductOrder.builder()
                .id(orderId)
                .tenantId("SKT")
                .customerId("CUST-001")
                .orderType(orderType)
                .schedulingType(SchedulingType.IMMEDIATE)
                .build();

        OrderSet set = OrderSet.builder().setId("SET-001").build();
        ProductOrderItem item = ProductOrderItem.builder()
                .id("ITEM-001")
                .setId("SET-001")
                .productType(ProductType.MOBILE)
                .contractChangeCode(ContractChangeCode.NEW_SUBSCRIPTION)
                .build();
        set.addItem(item);
        order.addOrderSet(set);
        return order;
    }

    @Test
    @DisplayName("정상 흐름: DRAFT → ACKNOWLEDGED → IN_PROGRESS → COMPLETED")
    void fullHappyPath() {
        ProductOrder order = buildOrder("ORD-001", OrderType.NEW_SUBSCRIPTION);

        assertThat(order.getState()).isEqualTo(OrderState.DRAFT);

        stateMachine.submit(order);
        assertThat(order.getState()).isEqualTo(OrderState.ACKNOWLEDGED);

        stateMachine.startProcess(order);
        assertThat(order.getState()).isEqualTo(OrderState.IN_PROGRESS);

        order.registerItemResult("SET-001", "ITEM-001", OrderItemState.COMPLETED, "NORDEN0001");
        assertThat(order.getState()).isEqualTo(OrderState.COMPLETED);
    }

    @Test
    @DisplayName("DRAFT 상태에서 취소")
    void cancelFromDraft() {
        ProductOrder order = buildOrder("ORD-002", OrderType.NEW_SUBSCRIPTION);
        stateMachine.cancel(order);
        assertThat(order.getState()).isEqualTo(OrderState.CANCELLED);
    }

    @Test
    @DisplayName("ACKNOWLEDGED 상태에서 취소")
    void cancelFromAcknowledged() {
        ProductOrder order = buildOrder("ORD-003", OrderType.NEW_SUBSCRIPTION);
        stateMachine.submit(order);
        stateMachine.cancel(order);
        assertThat(order.getState()).isEqualTo(OrderState.CANCELLED);
    }

    @Test
    @DisplayName("IN_PROGRESS 이후 취소 불가")
    void cancelNotAllowedAfterInProgress() {
        ProductOrder order = buildOrder("ORD-004", OrderType.NEW_SUBSCRIPTION);
        stateMachine.submit(order);
        stateMachine.startProcess(order);

        assertThatThrownBy(() -> stateMachine.cancel(order))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("전체 item FAILED → 주문 FAILED → retryFailedItems → IN_PROGRESS")
    void retryFailedItems() {
        ProductOrder order = buildOrder("ORD-005", OrderType.NEW_SUBSCRIPTION);
        stateMachine.submit(order);
        stateMachine.startProcess(order);

        order.registerItemResult("SET-001", "ITEM-001", OrderItemState.FAILED, "NORDE9999");
        assertThat(order.getState()).isEqualTo(OrderState.FAILED);

        stateMachine.retryFailedItems(order);
        assertThat(order.getState()).isEqualTo(OrderState.IN_PROGRESS);

        ProductOrderItem item = order.getOrderSet().get(0).getProductOrderItem().get(0);
        assertThat(item.getState()).isEqualTo(OrderItemState.ACKNOWLEDGED);
    }

    @Test
    @DisplayName("PARTIAL 상태에서도 retryFailedItems 가능")
    void retryFromPartial() {
        ProductOrder order = ProductOrder.builder()
                .id("ORD-006").tenantId("SKT").customerId("CUST-001")
                .orderType(OrderType.NEW_SUBSCRIPTION)
                .schedulingType(SchedulingType.IMMEDIATE)
                .build();

        OrderSet set = OrderSet.builder().setId("SET-001").build();
        ProductOrderItem item1 = ProductOrderItem.builder()
                .id("ITEM-001").setId("SET-001")
                .productType(ProductType.MOBILE)
                .contractChangeCode(ContractChangeCode.NEW_SUBSCRIPTION).build();
        ProductOrderItem item2 = ProductOrderItem.builder()
                .id("ITEM-002").setId("SET-001")
                .productType(ProductType.MOBILE)
                .contractChangeCode(ContractChangeCode.NEW_SUBSCRIPTION).build();
        set.addItem(item1);
        set.addItem(item2);
        order.addOrderSet(set);

        stateMachine.submit(order);
        stateMachine.startProcess(order);

        order.registerItemResult("SET-001", "ITEM-001", OrderItemState.COMPLETED, "OK");
        order.registerItemResult("SET-001", "ITEM-002", OrderItemState.FAILED, "ERR");
        assertThat(order.getState()).isEqualTo(OrderState.PARTIAL);

        stateMachine.retryFailedItems(order);
        assertThat(order.getState()).isEqualTo(OrderState.IN_PROGRESS);
        assertThat(item2.getState()).isEqualTo(OrderItemState.ACKNOWLEDGED);
    }

    @Test
    @DisplayName("변경 주문 다건 item 불가 — submit 시 예외")
    void changeOrderSingleItemOnly() {
        ProductOrder order = ProductOrder.builder()
                .id("ORD-007").tenantId("SKT").customerId("CUST-001")
                .orderType(OrderType.CHANGE)
                .schedulingType(SchedulingType.IMMEDIATE)
                .build();

        OrderSet set = OrderSet.builder().setId("SET-001").build();
        set.addItem(ProductOrderItem.builder().id("ITEM-001").setId("SET-001")
                .productType(ProductType.MOBILE).contractChangeCode(ContractChangeCode.RATE_PLAN_CHANGE).build());
        set.addItem(ProductOrderItem.builder().id("ITEM-002").setId("SET-001")
                .productType(ProductType.MOBILE).contractChangeCode(ContractChangeCode.RATE_PLAN_CHANGE).build());
        order.addOrderSet(set);

        assertThatThrownBy(() -> stateMachine.submit(order))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("단건");
    }

    @Test
    @DisplayName("COMPLETED 이후 모든 전이 불가")
    void noTransitionAfterCompleted() {
        ProductOrder order = buildOrder("ORD-008", OrderType.NEW_SUBSCRIPTION);
        stateMachine.submit(order);
        stateMachine.startProcess(order);
        order.registerItemResult("SET-001", "ITEM-001", OrderItemState.COMPLETED, "OK");

        assertThat(order.getState()).isEqualTo(OrderState.COMPLETED);
        assertThatThrownBy(() -> stateMachine.cancel(order)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> stateMachine.retryFailedItems(order)).isInstanceOf(IllegalStateException.class);
    }
}
