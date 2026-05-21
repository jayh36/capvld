package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

/** SET별 관계상품 정보 VO. */
public record RelatedProductInfo(
        boolean required,
        String relatedContractId,
        String changeDetail
) {
}
