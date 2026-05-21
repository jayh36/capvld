package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type;

public enum ProcessingStep {

    /** 유효성 검증 */
    VALIDATION,

    /** 계약 생성 */
    CONTRACT_CREATION,

    /** 번호자원 할당 (이동전화/유선) */
    NUMBER_RESOURCE_ALLOCATION,

    /** 결제 처리 */
    PAYMENT_PROCESSING,

    /** 혜택 연계 확인 */
    BENEFIT_LINKAGE,

    /** 후속 시스템 연동 */
    EXTERNAL_SYSTEM_INTEGRATION,

    /** 고객 알림 */
    NOTIFICATION,

    /** 처리 완료 */
    COMPLETED
}
