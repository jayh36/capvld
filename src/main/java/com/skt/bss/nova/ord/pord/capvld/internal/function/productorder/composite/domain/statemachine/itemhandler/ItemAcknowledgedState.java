package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.statemachine.itemhandler;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrderItem;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderItemState;

public class ItemAcknowledgedState implements OrderItemStateHandler {

    @Override
    public void acknowledge(ProductOrderItem item) { deny("acknowledge", "ACKNOWLEDGED"); }

    @Override
    public void dispatch(ProductOrderItem item)    { item.startProcess(); }

    @Override
    public void applyResult(ProductOrderItem item, OrderItemState result, String resultCode) {
        deny("applyResult", "ACKNOWLEDGED");
    }

    @Override
    public void cancel(ProductOrderItem item)      { item.cancel(); }

    @Override
    public void retry(ProductOrderItem item)       { deny("retry", "ACKNOWLEDGED"); }

    private void deny(String action, String state) {
        throw new IllegalStateException(action + " not allowed in state: " + state);
    }
}
