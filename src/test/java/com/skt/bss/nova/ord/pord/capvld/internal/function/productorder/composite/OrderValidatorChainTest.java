package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.validation.*;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.*;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;

@DisplayName("OrderValidatorChain 테스트")
class OrderValidatorChainTest {

    private ProductOrder buildOrder(String customerId) {
        ProductOrder order = ProductOrder.builder()
                .id("ORD-VAL-001")
                .tenantId("SKT")
                .customerId(customerId)
                .orderType(OrderType.NEW_SUBSCRIPTION)
                .schedulingType(SchedulingType.IMMEDIATE)
                .build();
        OrderSet set = OrderSet.builder().setId("SET-001").build();
        set.addItem(ProductOrderItem.builder()
                .id("ITEM-001").setId("SET-001")
                .productType(ProductType.MOBILE)
                .contractChangeCode(ContractChangeCode.NEW_SUBSCRIPTION).build());
        order.addOrderSet(set);
        return order;
    }

    @Test
    @DisplayName("모든 validator 통과 — 예외 없음")
    void allPass() {
        OrderValidatorChain chain = new OrderValidatorChain(List.of(
                new DuplicateOrderValidator(Set.of()),
                new CustomerQualificationValidator(Set.of("CUST-001")),
                new ProductPolicyValidator(true)
        ));
        assertThatCode(() -> chain.validate(buildOrder("CUST-001")))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("중복 주문 감지 — order=1에서 fail-fast, order=2는 실행 안 됨")
    void duplicateOrderFailFast() {
        String key = "CUST-001:NEW_SUBSCRIPTION";
        OrderValidatorChain chain = new OrderValidatorChain(List.of(
                new DuplicateOrderValidator(Set.of(key)),
                new CustomerQualificationValidator(Set.of("CUST-001")), // 실행되지 않아야 함
                new ProductPolicyValidator(true)
        ));
        assertThatThrownBy(() -> chain.validate(buildOrder("CUST-001")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("중복");
    }

    @Test
    @DisplayName("고객 자격 미달 — order=2에서 실패")
    void customerQualificationFail() {
        OrderValidatorChain chain = new OrderValidatorChain(List.of(
                new DuplicateOrderValidator(Set.of()),
                new CustomerQualificationValidator(Set.of("OTHER-CUST")),
                new ProductPolicyValidator(true)
        ));
        assertThatThrownBy(() -> chain.validate(buildOrder("CUST-001")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("자격");
    }

    @Test
    @DisplayName("상품 정책 위반 — order=3에서 실패")
    void productPolicyFail() {
        OrderValidatorChain chain = new OrderValidatorChain(List.of(
                new DuplicateOrderValidator(Set.of()),
                new CustomerQualificationValidator(Set.of("CUST-001")),
                new ProductPolicyValidator(false)
        ));
        assertThatThrownBy(() -> chain.validate(buildOrder("CUST-001")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("정책");
    }

    @Test
    @DisplayName("validator 순서 보장 — order 역순으로 등록해도 정순 실행")
    void validatorOrderGuaranteed() {
        // order=3, 2, 1 역순으로 등록
        OrderValidatorChain chain = new OrderValidatorChain(List.of(
                new ProductPolicyValidator(true),
                new CustomerQualificationValidator(Set.of("CUST-001")),
                new DuplicateOrderValidator(Set.of())
        ));
        assertThatCode(() -> chain.validate(buildOrder("CUST-001")))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("변경 주문 단건 초과 — order=4에서 실패")
    void changeOrderMultiItemFail() {
        ProductOrder order = ProductOrder.builder()
                .id("ORD-CHG-001").tenantId("SKT").customerId("CUST-001")
                .orderType(OrderType.CHANGE)
                .schedulingType(SchedulingType.IMMEDIATE)
                .build();
        OrderSet set = OrderSet.builder().setId("SET-001").build();
        set.addItem(ProductOrderItem.builder().id("ITEM-001").setId("SET-001").productType(ProductType.MOBILE).build());
        set.addItem(ProductOrderItem.builder().id("ITEM-002").setId("SET-001").productType(ProductType.MOBILE).build());
        order.addOrderSet(set);

        OrderValidatorChain chain = new OrderValidatorChain(List.of(
                new DuplicateOrderValidator(Set.of()),
                new CustomerQualificationValidator(Set.of("CUST-001")),
                new ProductPolicyValidator(true),
                new ChangeOrderSingleItemValidator()
        ));
        assertThatThrownBy(() -> chain.validate(order))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("단건");
    }

    @Test
    @DisplayName("변경 주문 단건 — 통과")
    void changeOrderSingleItemPass() {
        ProductOrder order = ProductOrder.builder()
                .id("ORD-CHG-002").tenantId("SKT").customerId("CUST-001")
                .orderType(OrderType.CHANGE)
                .schedulingType(SchedulingType.IMMEDIATE)
                .build();
        OrderSet set = OrderSet.builder().setId("SET-001").build();
        set.addItem(ProductOrderItem.builder().id("ITEM-001").setId("SET-001").productType(ProductType.MOBILE).build());
        order.addOrderSet(set);

        OrderValidatorChain chain = new OrderValidatorChain(List.of(
                new DuplicateOrderValidator(Set.of()),
                new CustomerQualificationValidator(Set.of("CUST-001")),
                new ProductPolicyValidator(true),
                new ChangeOrderSingleItemValidator()
        ));
        assertThatCode(() -> chain.validate(order)).doesNotThrowAnyException();
    }
}
