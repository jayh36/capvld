package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.statemachine;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrderItem;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.statemachine.itemhandler.*;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderItemState;

import java.util.Map;

/** ProductOrderItem 상태 전이 조율자. 현재 상태에 맞는 핸들러를 선택해 위임. */
public class OrderItemStateMachine {

    private static final Map<OrderItemState, OrderItemStateHandler> HANDLERS = Map.of(
            OrderItemState.DRAFT,        new ItemDraftState(),
            OrderItemState.ACKNOWLEDGED, new ItemAcknowledgedState(),
            OrderItemState.IN_PROGRESS,  new ItemInProgressState(),
            OrderItemState.COMPLETED,    new ItemCompletedState(),
            OrderItemState.FAILED,       new ItemFailedState(),
            OrderItemState.CANCELLED,    new ItemCancelledState()
    );

    public void acknowledge(ProductOrderItem item) {
        resolve(item).acknowledge(item);
    }

    public void dispatch(ProductOrderItem item) {
        resolve(item).dispatch(item);
    }

    public void applyResult(ProductOrderItem item, OrderItemState result, String resultCode) {
        resolve(item).applyResult(item, result, resultCode);
    }

    public void cancel(ProductOrderItem item) {
        resolve(item).cancel(item);
    }

    public void retry(ProductOrderItem item) {
        resolve(item).retry(item);
    }

    private OrderItemStateHandler resolve(ProductOrderItem item) {
        OrderItemStateHandler handler = HANDLERS.get(item.getState());
        if (handler == null) {
            throw new IllegalStateException("No handler for state: " + item.getState());
        }
        return handler;
    }
}
