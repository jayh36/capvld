package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

/**
 * 주문 관계자 — 명의고객 / 대리인 / 연락처 통합 VO.
 */
public record RelatedParty(
        Long orderPartySeq,
        String orderPartyClassCode,
        String customerId,
        String name,
        String role,
        String partyRelationDetailCode,
        String partyPhone,
        String customerTypeCode,
        String customerContact
) {
    public static RelatedParty ofCustomer(String customerId, String name, String phone) {
        return new RelatedParty(null, "CUSTOMER", customerId, name, "customer",
                null, phone, null, null);
    }

    public static RelatedParty ofAgent(String name, String phone, String relationCode) {
        return new RelatedParty(null, "AGENT", null, name, "agent",
                relationCode, phone, null, null);
    }
}
