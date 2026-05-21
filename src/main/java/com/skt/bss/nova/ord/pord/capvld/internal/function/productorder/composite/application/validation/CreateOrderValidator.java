package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.validation;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto.CreateOrderCommand;

/**
 * 주문 생성 시점 입력값 검증 인터페이스.
 * 도메인 객체 생성 전, CreateOrderCommand 기준으로 실행.
 */
public interface CreateOrderValidator {

    /** 검증 실행 순서 — 낮을수록 먼저 실행. */
    int order();

    /** 검증 수행. 실패 시 예외 발생. */
    void validate(CreateOrderCommand command);
}
