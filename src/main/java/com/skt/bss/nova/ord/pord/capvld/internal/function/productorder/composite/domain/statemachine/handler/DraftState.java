package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.statemachine.handler;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;

public class DraftState implements ProductOrderStateHandler {

    @Override
    public void submit(ProductOrder order) {
        order.submit();
    }

    @Override
    public void startProcess(ProductOrder order) {
        deny("startProcess", "DRAFT");
    }

    @Override
    public void cancel(ProductOrder order) {
        order.cancel();
    }

    @Override
    public void reject(ProductOrder order) {
        deny("reject", "DRAFT");
    }

    @Override
    public void retryFailedItems(ProductOrder order) {
        deny("retryFailedItems", "DRAFT");
    }

    private void deny(String action, String state) {
        throw new IllegalStateException(action + " not allowed in state: " + state);
    }
}
