package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

/** 배송/설치 주소 VO. */
public record Place(String role, String postCode, String streetAddress, String detailAddress) {
}
