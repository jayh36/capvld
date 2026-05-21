package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.statemachine.itemhandler;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrderItem;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderItemState;

public class ItemCancelledState implements OrderItemStateHandler {

    @Override
    public void acknowledge(ProductOrderItem item)                                          { deny(); }
    @Override
    public void dispatch(ProductOrderItem item)                                             { deny(); }
    @Override
    public void applyResult(ProductOrderItem item, OrderItemState result, String resultCode){ deny(); }
    @Override
    public void cancel(ProductOrderItem item)                                               { deny(); }
    @Override
    public void retry(ProductOrderItem item)                                                { deny(); }

    private void deny() {
        throw new IllegalStateException("No transition allowed in terminal state: CANCELLED");
    }
}
