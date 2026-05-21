package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type;

public enum OrderState {

    /** 중간저장 — 작성 중, 수정 가능 */
    DRAFT,

    /** 저장완료 — 고객 서명 완료, 수정 불가 */
    ACKNOWLEDGED,

    /** 처리 중 */
    IN_PROGRESS,

    /** 계약완료 — 전체 item COMPLETED */
    COMPLETED,

    /** 처리실패 — 하나라도 item FAILED */
    FAILED,

    /** 취소완료 */
    CANCELLED,

    /** 처리불가 — validation 실패 */
    REJECTED
}
