package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto.SearchOrderQuery;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.OrderItemProcessingHistory;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrderItem;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ValidationResult;

import java.util.List;
import java.util.Optional;

/** 주문 읽기 서비스 계약. */
public interface ProductOrderQueryService {

    /** 주문 ID로 단건 조회. */
    Optional<ProductOrder> findById(String orderId);

    /** 복합 조건 다건 조회. null 필드는 조건에서 제외. */
    List<ProductOrder> search(SearchOrderQuery query);

    /** 주문상품 목록 조회 (R002-0001). */
    List<ProductOrderItem> getOrderItemList(String orderId);

    /** 주문상품 상세 조회 — OrderSet 포함 (R003-0001). */
    Optional<ProductOrderItem> getOrderItemDetail(String orderId, String itemId);

    /** 주문상품 처리내역 조회 (R004-0001). */
    List<OrderItemProcessingHistory> getProcessingHistory(String orderId, String itemId);

    /** 주문상품 체크결과 조회 (R005-0001). */
    Optional<ValidationResult> getValidationResult(String orderId, String itemId);
}
