package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

/** 청구/납부 계정 VO — 후불 상품 시 존재. */
public record BillingAccount(String id, String name, String paymentMethod) {
}
