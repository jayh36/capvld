package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

/** 주문 간 연관 관계 VO. */
public record OrderRelationship(String relationshipType, String relatedOrderId) {
}
