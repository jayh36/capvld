package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.statemachine.itemhandler;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrderItem;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderItemState;

public class ItemFailedState implements OrderItemStateHandler {

    @Override
    public void acknowledge(ProductOrderItem item)                                          { deny("acknowledge"); }
    @Override
    public void dispatch(ProductOrderItem item)                                             { deny("dispatch"); }
    @Override
    public void applyResult(ProductOrderItem item, OrderItemState result, String resultCode){ deny("applyResult"); }
    @Override
    public void cancel(ProductOrderItem item)                                               { deny("cancel"); }

    @Override
    public void retry(ProductOrderItem item) { item.retry(); }

    private void deny(String action) {
        throw new IllegalStateException(action + " not allowed in state: FAILED");
    }
}
