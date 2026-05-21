package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.statemachine.itemhandler;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrderItem;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderItemState;

/** ProductOrderItem 상태별 허용 행위 인터페이스. */
public interface OrderItemStateHandler {

    void acknowledge(ProductOrderItem item);

    void dispatch(ProductOrderItem item);

    void applyResult(ProductOrderItem item, OrderItemState result, String resultCode);

    void cancel(ProductOrderItem item);

    void retry(ProductOrderItem item);
}
