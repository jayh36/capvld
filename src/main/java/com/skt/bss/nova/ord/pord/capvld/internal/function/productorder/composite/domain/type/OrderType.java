package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type;

public enum OrderType {

    /** 가입 — 계약 신규 생성 */
    NEW_SUBSCRIPTION,

    /** 변경 — 계약 상세 수정 (단건만 허용) */
    CHANGE,

    /** 해지/결제취소 — 계약 종료 및 환불 */
    TERMINATION,

    /** 일시정지 */
    SUSPENSION,

    /** 정지해제 */
    RESUME,

    /** 이용권 구매 */
    USAGE_PURCHASE
}
