package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

/** 주문상품 간 관계 VO (메인-옵션 등). */
public record ProductOrderItemRelationship(String relationshipType, String relatedItemId) {
}
