package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderItemState;

/**
 * 외부 시스템 비동기 처리결과 콜백 커맨드.
 * item이 IN_PROGRESS 상태일 때 수신. COMPLETED 또는 FAILED만 허용.
 */
public record ItemResultCallbackCommand(
        String setId,
        String itemId,
        OrderItemState result,
        String resultCode
) {
    public ItemResultCallbackCommand {
        if (result != OrderItemState.COMPLETED && result != OrderItemState.FAILED) {
            throw new IllegalArgumentException("result must be COMPLETED or FAILED, got: " + result);
        }
    }
}
