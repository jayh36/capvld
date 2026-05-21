package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

import java.util.Objects;

/**
 * 상품유형별 상세 속성 키-값 쌍.
 * TMF622 characteristic 패턴 기반.
 */
public record Characteristic(String name, String value, String valueType) {

    public Characteristic {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(value, "value must not be null");
    }

    public static Characteristic of(String name, String value) {
        return new Characteristic(name, value, "string");
    }

    public static Characteristic of(String name, String value, String valueType) {
        return new Characteristic(name, value, valueType);
    }
}
