package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.validation;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.OrdBusinessErrorMessage;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderType;

/**
 * 상품 정책 검증 — order=3.
 * 실제 구현 시 ApiProductCatalogService 호출로 대체.
 */
public class ProductPolicyValidator implements OrderValidator {

    private final boolean policyAllowed; // stub: 상품 정책 허용 여부

    public ProductPolicyValidator(boolean policyAllowed) {
        this.policyAllowed = policyAllowed;
    }

    @Override
    public int order() { return 3; }

    @Override
    public void validate(ProductOrder order) {
        // 변경 주문은 단건만 허용 (도메인 규칙 재확인)
        if (order.getOrderType() == OrderType.CHANGE) {
            long itemCount = order.getOrderSet().stream()
                    .flatMap(s -> s.getProductOrderItem().stream())
                    .count();
            if (itemCount > 1) {
                throw new IllegalStateException(
                        OrdBusinessErrorMessage.CHANGE_ORDER_SINGLE_ITEM_ONLY.message());
            }
        }

        if (!policyAllowed) {
            throw new IllegalStateException(
                    OrdBusinessErrorMessage.PRODUCT_POLICY_VIOLATION.message());
        }
    }
}
