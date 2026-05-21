package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto.CheckResultCallbackCommand;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto.CreateOrderCommand;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto.ItemResultCallbackCommand;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto.UpdateOrderCommand;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;

/** 주문 쓰기 서비스 계약. */
public interface ProductOrderCommandService {

    ProductOrder createOrder(CreateOrderCommand command);

    /** DRAFT 상태에서만 가능. 주문 내용 수정 후 임시저장. */
    ProductOrder modifyOrder(String orderId, UpdateOrderCommand command);

    /** DRAFT 상태에서만 가능. 주문 물리 삭제. */
    void deleteOrder(String orderId);

    /** DRAFT → ACKNOWLEDGED. 주문 처리 요청 (서명 완료). */
    ProductOrder submitOrder(String orderId);

    /** ACKNOWLEDGED → IN_PROGRESS. 명시적 처리 시작 요청. */
    ProductOrder processOrder(String orderId);

    ProductOrder cancelOrder(String orderId);

    ProductOrder retryFailedItems(String orderId);

    /** 외부 시스템 비동기 체크결과 수신. 실패 시 ACKNOWLEDGED → FAILED. */
    ProductOrder reportCheckResult(String orderId, CheckResultCallbackCommand command);

    /** 외부 시스템 비동기 처리결과 수신. IN_PROGRESS → COMPLETED / FAILED. */
    ProductOrder registerItemResult(String orderId, ItemResultCallbackCommand command);
}
