package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

/** 단말 관계 VO — 기기상품·이동전화(단말 포함). */
public record DeviceRef(
        String deviceTypeCode,
        String categoryCode,
        String modelCode,
        String serialNumber,
        String provisioningType
) {
}
