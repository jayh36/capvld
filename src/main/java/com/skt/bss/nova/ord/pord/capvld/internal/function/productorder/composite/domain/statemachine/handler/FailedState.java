package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.statemachine.handler;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;

public class FailedState implements ProductOrderStateHandler {

    @Override
    public void submit(ProductOrder order)          { deny("submit"); }
    @Override
    public void startProcess(ProductOrder order)    { deny("startProcess"); }
    @Override
    public void cancel(ProductOrder order)          { deny("cancel"); }
    @Override
    public void reject(ProductOrder order)          { deny("reject"); }

    @Override
    public void retryFailedItems(ProductOrder order) {
        order.retryFailedItems();
    }

    private void deny(String action) {
        throw new IllegalStateException(action + " not allowed in state: FAILED");
    }
}
