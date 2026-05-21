package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

import java.math.BigDecimal;

/** SET별 결제/환불 정보 VO. */
public record OrderPrice(
        String paymentMethod,
        String paymentType,
        BigDecimal originalAmount,
        BigDecimal discountAmount,
        BigDecimal actualAmount
) {
    public BigDecimal actualAmount() {
        if (actualAmount != null) return actualAmount;
        if (originalAmount == null) return BigDecimal.ZERO;
        BigDecimal discount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        return originalAmount.subtract(discount);
    }
}
