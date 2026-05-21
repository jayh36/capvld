package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.application.validation;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.OrdBusinessErrorMessage;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;

import java.util.Set;

/**
 * 고객 가입 자격 검증 — order=2.
 * 실제 구현 시 ApiCustomerService 호출로 대체.
 */
public class CustomerQualificationValidator implements OrderValidator {

    private final Set<String> qualifiedCustomerIds; // stub: 자격 있는 고객 ID 목록

    public CustomerQualificationValidator(Set<String> qualifiedCustomerIds) {
        this.qualifiedCustomerIds = qualifiedCustomerIds;
    }

    @Override
    public int order() { return 2; }

    @Override
    public void validate(ProductOrder order) {
        if (qualifiedCustomerIds != null && !qualifiedCustomerIds.contains(order.getCustomerId())) {
            throw new IllegalStateException(
                    OrdBusinessErrorMessage.CUSTOMER_QUALIFICATION_FAILED.message());
        }
    }
}
