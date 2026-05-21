package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto;

/**
 * 외부 시스템 비동기 체크결과 콜백 커맨드.
 * item이 ACKNOWLEDGED 상태일 때 수신. 실패 시에만 FAILED로 전환.
 */
public record CheckResultCallbackCommand(
        String setId,
        String itemId,
        boolean passed,
        String checkCode,
        String message
) {}
