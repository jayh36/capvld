package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

import java.time.LocalDateTime;

/** 주문 비고/메모 — TMF622 Note. */
public record Note(
        String author,
        LocalDateTime date,
        String text
) {
    public Note {
        if (text == null || text.isBlank())
            throw new IllegalArgumentException("Note text는 필수입니다.");
    }

    public static Note of(String author, String text) {
        return new Note(author, LocalDateTime.now(), text);
    }
}
