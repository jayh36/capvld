package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.validation;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;

/**
 * L3 비즈니스 정책 검증 인터페이스.
 * order() 오름차순으로 실행, fail-fast 방식.
 */
public interface OrderValidator {

    /** 검증 실행 순서 — 낮을수록 먼저 실행. */
    int order();

    /** 검증 수행. 실패 시 IllegalStateException 또는 비즈니스 예외 발생. */
    void validate(ProductOrder order);
}
