package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.statemachine.handler;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;

/** ProductOrder 상태별 허용 행위 인터페이스. */
public interface ProductOrderStateHandler {

    void submit(ProductOrder order);

    void startProcess(ProductOrder order);

    void cancel(ProductOrder order);

    void reject(ProductOrder order);

    void retryFailedItems(ProductOrder order);
}
