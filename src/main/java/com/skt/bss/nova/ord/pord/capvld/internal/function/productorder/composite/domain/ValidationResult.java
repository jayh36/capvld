package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

import java.util.Objects;

/**
 * L3 비즈니스 정책 검증 결과.
 * ProductOrderItem.validationResult 필드 타입.
 */
public record ValidationResult(boolean passed, String code, String message) {

    public ValidationResult {
        Objects.requireNonNull(code, "code must not be null");
        Objects.requireNonNull(message, "message must not be null");
    }

    public static ValidationResult success() {
        return new ValidationResult(true, "NORDEN0001", "정상적으로 검증되었습니다.");
    }

    public static ValidationResult failure(String code, String message) {
        return new ValidationResult(false, code, message);
    }

    public boolean isFailed() {
        return !passed;
    }
}
