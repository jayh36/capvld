package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.presentation.dto;

import java.math.BigDecimal;
import java.util.List;

/** 주문 임시저장(PATCH) 요청 DTO. null 필드는 변경하지 않음. */
public record ProductOrderUpdateReq(
        String customerId,
        String orderType,
        String schedulingType,
        ReservationDateReq reservationDate,
        List<RelatedPartyReq> relatedParties,
        List<OrderRelationshipReq> orderRelationships,
        List<OrderSetReq> orderSets,
        List<NoteReq> notes
) {
    public record ReservationDateReq(String startDate, String endDate) {}

    public record RelatedPartyReq(
            Long orderPartySeq,
            String orderPartyClassCode,
            String customerId,
            String name,
            String role,
            String partyRelationDetailCode,
            String partyPhone,
            String customerTypeCode,
            String customerContact
    ) {}

    public record OrderRelationshipReq(String relationshipType, String relatedOrderId) {}

    public record NoteReq(String author, String text) {}

    public record OrderSetReq(
            String setId,
            ChannelReq channel,
            OrderPriceReq orderPrice,
            RelatedProductInfoReq relatedProductInfo,
            List<ItemReq> items
    ) {}

    public record ItemReq(
            String id,
            String productType,
            String contractChangeCode,
            List<PlaceReq> places,
            BillingAccountReq billingAccount,
            DeviceRefReq deviceRef,
            List<CharacteristicReq> characteristics,
            List<NumberResourceReq> numberResources
    ) {}

    public record ChannelReq(String channelCode, String channelDetail, String requestedApplyDate) {}

    public record OrderPriceReq(
            String paymentMethod,
            String paymentType,
            BigDecimal originalAmount,
            BigDecimal discountAmount,
            BigDecimal actualAmount
    ) {}

    public record RelatedProductInfoReq(boolean required, String relatedContractId, String changeDetail) {}

    public record PlaceReq(String role, String postCode, String streetAddress, String detailAddress) {}

    public record BillingAccountReq(String id, String name, String paymentMethod) {}

    public record DeviceRefReq(
            String deviceTypeCode,
            String categoryCode,
            String modelCode,
            String serialNumber,
            String provisioningType
    ) {}

    public record CharacteristicReq(String name, String value, String valueType) {}

    public record NumberResourceReq(String resourceType, String number, String usimNumber) {}
}
