package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.statemachine.itemhandler;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrderItem;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderItemState;

public class ItemInProgressState implements OrderItemStateHandler {

    @Override
    public void acknowledge(ProductOrderItem item) { deny("acknowledge"); }

    @Override
    public void dispatch(ProductOrderItem item)    { deny("dispatch"); }

    @Override
    public void applyResult(ProductOrderItem item, OrderItemState result, String resultCode) {
        item.applyResult(result, resultCode);
    }

    @Override
    public void cancel(ProductOrderItem item)      { deny("cancel"); }

    @Override
    public void retry(ProductOrderItem item)       { deny("retry"); }

    private void deny(String action) {
        throw new IllegalStateException(action + " not allowed in state: IN_PROGRESS");
    }
}
