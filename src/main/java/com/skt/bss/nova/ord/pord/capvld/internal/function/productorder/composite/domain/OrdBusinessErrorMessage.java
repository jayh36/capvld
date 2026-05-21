package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

/** 주문 도메인 비즈니스 오류 메시지 코드 정의. */
public enum OrdBusinessErrorMessage {

    REQUIRED_CUSTOMER_ID("NORDE0001", "필수 고객 번호가 누락되었습니다."),
    REQUIRED_ORDER_ITEM("NORDE0002", "주문 상품이 누락되었습니다."),
    DUPLICATE_ORDER("NORDE0003", "중복된 주문이 존재합니다."),
    INVALID_ORDER_TYPE("NORDE0004", "유효하지 않은 주문 유형입니다."),
    CHANGE_ORDER_SINGLE_ITEM_ONLY("NORDE0005", "변경 주문은 단건만 허용됩니다."),
    ORDER_ALREADY_ACKNOWLEDGED("NORDE0006", "이미 처리 요청된 주문입니다."),
    ORDER_CANCEL_NOT_ALLOWED("NORDE0007", "취소할 수 없는 주문 상태입니다."),
    ORDER_NOT_FOUND("NORDE0008", "주문을 찾을 수 없습니다."),
    INVALID_SCHEDULING_DATE("NORDE0009", "유효하지 않은 예약 일자입니다."),
    CUSTOMER_QUALIFICATION_FAILED("NORDE0010", "고객 가입 자격 조건을 충족하지 않습니다."),
    PRODUCT_POLICY_VIOLATION("NORDE0011", "상품 정책 조건을 위반하였습니다."),
    RETRY_NOT_ALLOWED("NORDE0012", "재처리를 요청할 수 없는 주문 상태입니다."),
    INVALID_STATE_TRANSITION("NORDE0013", "허용되지 않는 상태 전이입니다."),
    DELETE_NOT_ALLOWED_STATE("NORDE0014", "DRAFT 상태에서만 주문을 삭제할 수 있습니다."),
    PROCESS_NOT_ALLOWED_STATE("NORDE0015", "ACKNOWLEDGED 상태에서만 처리 시작이 가능합니다.");

    private final String code;
    private final String message;

    OrdBusinessErrorMessage(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String code() { return code; }
    public String message() { return message; }
}
