package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 예약 처리가능 일자 범위.
 * 예약: startDate == endDate (단일 시점)
 * 예약판매: startDate ~ endDate (범위)
 */
public record DateRange(LocalDateTime startDate, LocalDateTime endDate) {

    public DateRange {
        Objects.requireNonNull(startDate, "startDate must not be null");
        Objects.requireNonNull(endDate, "endDate must not be null");
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must not be after endDate");
        }
    }

    public static DateRange of(LocalDateTime date) {
        return new DateRange(date, date);
    }

    public static DateRange of(LocalDateTime startDate, LocalDateTime endDate) {
        return new DateRange(startDate, endDate);
    }

    public boolean isAvailable(LocalDateTime now) {
        return !now.isBefore(startDate);
    }
}
