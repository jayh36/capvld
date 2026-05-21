package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.processor;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.OrderItemProcessingHistory;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrderItem;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderItemState;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.ProcessingStep;

import java.util.UUID;

/**
 * Template Method — 공통 전처리/후처리를 제공하고 doProcess()만 강제.
 * 특화 처리가 없으면 DefaultOrderItemProcessor가 fallback.
 */
public abstract class AbstractOrderItemProcessor implements OrderItemProcessor {

    @Override
    public final void process(ProductOrderItem item, ProductOrder order) {
        preProcess(item, order);
        try {
            doProcess(item, order);
            postProcess(item, order, true, null);
        } catch (Exception e) {
            postProcess(item, order, false, e.getMessage());
            throw e;
        }
    }

    /** 공통 전처리 — 이력 기록 시작. */
    protected void preProcess(ProductOrderItem item, ProductOrder order) {
        item.addHistory(OrderItemProcessingHistory.builder()
                .id(UUID.randomUUID().toString())
                .orderId(order.getId())
                .itemId(item.getId())
                .step(ProcessingStep.VALIDATION)
                .success(true)
                .resultCode("START")
                .resultMessage("처리 시작")
                .build());
    }

    /** 상품유형별 특화 처리 — 하위 클래스에서 구현. */
    protected abstract void doProcess(ProductOrderItem item, ProductOrder order);

    /** 공통 후처리 — 처리 결과 item 상태 반영. */
    protected void postProcess(ProductOrderItem item, ProductOrder order,
                                boolean success, String errorMessage) {
        OrderItemState resultState = success ? OrderItemState.COMPLETED : OrderItemState.FAILED;
        String code = success ? "NORDEN0001" : "NORDE9999";
        String msg  = success ? "처리 완료" : errorMessage;

        item.addHistory(OrderItemProcessingHistory.builder()
                .id(UUID.randomUUID().toString())
                .orderId(order.getId())
                .itemId(item.getId())
                .step(ProcessingStep.COMPLETED)
                .success(success)
                .resultCode(code)
                .resultMessage(msg)
                .build());

        order.registerItemResult(item.getSetId(), item.getId(), resultState, code);
    }
}
