package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.statemachine.handler;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;

public class AcknowledgedState implements ProductOrderStateHandler {

    @Override
    public void submit(ProductOrder order) {
        deny("submit", "ACKNOWLEDGED");
    }

    @Override
    public void startProcess(ProductOrder order) {
        order.startProcess();
    }

    @Override
    public void cancel(ProductOrder order) {
        order.cancel();
    }

    @Override
    public void reject(ProductOrder order) {
        order.reject();
    }

    @Override
    public void retryFailedItems(ProductOrder order) {
        deny("retryFailedItems", "ACKNOWLEDGED");
    }

    private void deny(String action, String state) {
        throw new IllegalStateException(action + " not allowed in state: " + state);
    }
}
