package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

import java.time.LocalDateTime;

/** SET별 요청 채널 및 적용 시점 VO. */
public record Channel(String channelCode, String channelDetail, LocalDateTime requestedApplyDate) {
}
