package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type;

public enum SchedulingType {

    /** 즉시 — 생성 즉시 처리 */
    IMMEDIATE,

    /** 예약 — 지정 일시에 처리 */
    RESERVATION,

    /** 예약판매 — 예약판매 오픈일에 처리 */
    RESERVATION_SALE
}
