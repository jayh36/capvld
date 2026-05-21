package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.validation.CreateOrderValidatorChain;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.validation.OrderValidatorChain;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.ProductOrderCommandService;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto.CheckResultCallbackCommand;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto.CreateOrderCommand;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto.ItemResultCallbackCommand;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto.UpdateOrderCommand;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.OrdBusinessErrorMessage;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderState;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.statemachine.ProductOrderStateMachine;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductOrderCommandServiceImpl implements ProductOrderCommandService {

    private final Map<String, ProductOrder> store;
    private final ProductOrderStateMachine stateMachine;
    private final CreateOrderValidatorChain createValidatorChain;
    @Qualifier("orderValidatorChain")
    private final OrderValidatorChain validatorChain;
    private final ProductOrderOrchestrationService orchestrationService;

    @Override
    public ProductOrder createOrder(CreateOrderCommand command) {
        createValidatorChain.validate(command);

        ProductOrder order = ProductOrder.builder()
                .id(command.id())
                .tenantId(command.tenantId())
                .customerId(command.customerId())
                .orderType(command.orderType())
                .schedulingType(command.schedulingType())
                .reservationDate(command.reservationDate())
                .expiryDate(command.expiryDate())
                .build();

        command.orderSets().forEach(order::addOrderSet);
        command.relatedParties().forEach(order::addRelatedParty);

        store.put(order.getId(), order);
        return order;
    }

    @Override
    public ProductOrder modifyOrder(String orderId, UpdateOrderCommand command) {
        ProductOrder order = findOrThrow(orderId);
        order.saveTemp(
                command.customerId(),
                command.orderType(),
                command.schedulingType(),
                command.reservationDate(),
                command.orderSets(),
                command.relatedParties(),
                command.orderRelationships(),
                command.notes()
        );
        store.put(order.getId(), order);
        return order;
    }

    @Override
    public void deleteOrder(String orderId) {
        ProductOrder order = findOrThrow(orderId);
        order.validateDeletion();
        store.remove(orderId);
    }

    @Override
    public ProductOrder submitOrder(String orderId) {
        ProductOrder order = findOrThrow(orderId);
        validatorChain.validate(order);
        stateMachine.submit(order);         // DRAFT → ACKNOWLEDGED
        store.put(order.getId(), order);
        return order;
    }

    @Override
    public ProductOrder processOrder(String orderId) {
        ProductOrder order = findOrThrow(orderId);
        // if (order.getState() != OrderState.ACKNOWLEDGED) {
        //     throw new IllegalStateException(
        //             OrdBusinessErrorMessage.PROCESS_NOT_ALLOWED_STATE.message());
        // }
        order.assertProcessable();
        orchestrationService.process(order); // ACKNOWLEDGED → IN_PROGRESS → 처리 위임
        store.put(order.getId(), order);
        return order;
    }

    @Override
    public ProductOrder cancelOrder(String orderId) {
        ProductOrder order = findOrThrow(orderId);
        stateMachine.cancel(order);
        store.put(order.getId(), order);
        return order;
    }

    @Override
    public ProductOrder retryFailedItems(String orderId) {
        ProductOrder order = findOrThrow(orderId);
        stateMachine.retryFailedItems(order);
        orchestrationService.process(order);
        store.put(order.getId(), order);
        return order;
    }

    @Override
    public ProductOrder reportCheckResult(String orderId, CheckResultCallbackCommand command) {
        ProductOrder order = findOrThrow(orderId);
        order.registerCheckResult(command.setId(), command.itemId(),
                command.passed(), command.checkCode());
        return order;
    }

    @Override
    public ProductOrder registerItemResult(String orderId, ItemResultCallbackCommand command) {
        ProductOrder order = findOrThrow(orderId);
        order.registerItemResult(command.setId(), command.itemId(),
                command.result(), command.resultCode());
        return order;
    }

    private ProductOrder findOrThrow(String orderId) {
        ProductOrder order = store.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException(
                    OrdBusinessErrorMessage.ORDER_NOT_FOUND.message());
        }
        return order;
    }
}
