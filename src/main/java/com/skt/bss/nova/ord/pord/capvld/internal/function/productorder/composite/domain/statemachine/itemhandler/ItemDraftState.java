package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.statemachine.itemhandler;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrderItem;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderItemState;

public class ItemDraftState implements OrderItemStateHandler {

    @Override
    public void acknowledge(ProductOrderItem item) { item.acknowledge(); }

    @Override
    public void dispatch(ProductOrderItem item)    { deny("dispatch", "DRAFT"); }

    @Override
    public void applyResult(ProductOrderItem item, OrderItemState result, String resultCode) {
        deny("applyResult", "DRAFT");
    }

    @Override
    public void cancel(ProductOrderItem item)      { item.cancel(); }

    @Override
    public void retry(ProductOrderItem item)       { deny("retry", "DRAFT"); }

    private void deny(String action, String state) {
        throw new IllegalStateException(action + " not allowed in state: " + state);
    }
}
