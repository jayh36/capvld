package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.statemachine;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.statemachine.handler.*;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderState;
import org.springframework.stereotype.Component;

import java.util.Map;

/** ProductOrder 상태 전이 조율자. 현재 상태에 맞는 핸들러를 선택해 위임. */
@Component
public class ProductOrderStateMachine {

    private static final Map<OrderState, ProductOrderStateHandler> HANDLERS = Map.of(
            OrderState.DRAFT,        new DraftState(),
            OrderState.ACKNOWLEDGED, new AcknowledgedState(),
            OrderState.IN_PROGRESS,  new InProgressState(),
            OrderState.COMPLETED,    new CompletedState(),
            OrderState.FAILED,       new FailedState(),
            OrderState.CANCELLED,    new CancelledState(),
            OrderState.REJECTED,     new RejectedState()
    );

    public void submit(ProductOrder order) {
        resolve(order).submit(order);
    }

    public void startProcess(ProductOrder order) {
        resolve(order).startProcess(order);
    }

    public void cancel(ProductOrder order) {
        resolve(order).cancel(order);
    }

    public void reject(ProductOrder order) {
        resolve(order).reject(order);
    }

    public void retryFailedItems(ProductOrder order) {
        resolve(order).retryFailedItems(order);
    }

    private ProductOrderStateHandler resolve(ProductOrder order) {
        ProductOrderStateHandler handler = HANDLERS.get(order.getState());
        if (handler == null) {
            throw new IllegalStateException("No handler for state: " + order.getState());
        }
        return handler;
    }
}
