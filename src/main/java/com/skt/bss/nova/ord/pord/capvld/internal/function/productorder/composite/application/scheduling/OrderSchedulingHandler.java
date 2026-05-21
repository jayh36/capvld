package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.scheduling;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.SchedulingType;

/**
 * 처리 시점 유형별 주문 처리 골격 (Template Method).
 * execute() 흐름: validateAtExecution → canExecuteNow → dispatchItems → notifyResult
 */
public abstract class OrderSchedulingHandler {

    /** 이 핸들러가 처리할 SchedulingType. */
    public abstract SchedulingType schedulingType();

    /** 처리 가능 여부 최종 판단 (날짜 도래 여부). */
    public abstract boolean canExecuteNow(ProductOrder order);

    /** 실행 시점 비즈니스 재검증. 예약은 재검증, 즉시는 기본 구현 skip. */
    protected void validateAtExecution(ProductOrder order) {
        // 기본 구현: 즉시 주문은 접수 시 이미 검증 완료 — 재검증 불필요
    }

    /** item 처리 위임 — Processor로 분기. */
    protected abstract void dispatchItems(ProductOrder order);

    /** 처리 결과 고객 알림. */
    protected void notifyResult(ProductOrder order) {
        // 기본 구현: stub (실제 구현 시 ApiNotificationService 호출)
        System.out.println("[NOTIFY] orderId=" + order.getId() + " state=" + order.getState());
    }

    /** 처리 전체 골격 — 외부에서 호출하는 진입점. */
    public final void execute(ProductOrder order) {
        validateAtExecution(order);
        if (!canExecuteNow(order)) {
            System.out.println("[SKIP] 처리가능일 미도래 orderId=" + order.getId());
            return;
        }
        order.startProcess(); // ACKNOWLEDGED → IN_PROGRESS (items 포함)
        dispatchItems(order);
        notifyResult(order);
    }
}
