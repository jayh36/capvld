package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

import java.math.BigDecimal;

/** 일회성 수납 VO — 즉납 수납 시 존재. */
public record OneTimePayment(String paymentMethod, BigDecimal amount, String receiptId) {
}
