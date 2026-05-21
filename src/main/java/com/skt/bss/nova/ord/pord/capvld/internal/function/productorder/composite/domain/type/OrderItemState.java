package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type;

public enum OrderItemState {

    /** 중간저장 */
    DRAFT,

    /** 처리 대기 — ProductOrder.submit() 시 전이 */
    ACKNOWLEDGED,

    /** 처리 중 */
    IN_PROGRESS,

    /** 처리완료 */
    COMPLETED,

    /** 처리실패 — retry() 로 ACKNOWLEDGED 복귀 가능 */
    FAILED,

    /** 취소완료 */
    CANCELLED
}
