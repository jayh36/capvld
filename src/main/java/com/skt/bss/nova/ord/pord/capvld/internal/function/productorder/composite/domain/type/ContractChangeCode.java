package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type;

public enum ContractChangeCode {

    // ── 가입 ──────────────────────────────────────────────
    /** 신규가입 */
    NEW_SUBSCRIPTION,

    /** 번호이동 */
    MNP,

    // ── 변경 ──────────────────────────────────────────────
    /** 요금제 변경 */
    RATE_PLAN_CHANGE,

    /** 부가서비스 변경 */
    ADDON_CHANGE,

    /** 설치주소/일정 변경 (유선) */
    INSTALL_INFO_CHANGE,

    /** 단말 교환 (기기) */
    DEVICE_EXCHANGE,

    // ── 해지/결제취소 ─────────────────────────────────────
    /** 해지 */
    TERMINATION,

    /** 결제취소 */
    PAYMENT_CANCEL,

    // ── 일시정지 / 정지해제 ───────────────────────────────
    /** 일시정지 */
    SUSPENSION,

    /** 정지해제 */
    RESUME,

    // ── 이용권 ────────────────────────────────────────────
    /** 이용권 구매 */
    USAGE_PURCHASE
}
