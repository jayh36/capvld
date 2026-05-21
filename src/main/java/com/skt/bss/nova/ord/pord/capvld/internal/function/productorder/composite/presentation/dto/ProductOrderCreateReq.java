package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.presentation.dto;

import java.math.BigDecimal;
import java.util.List;

/** 주문 생성 요청 DTO. */
public record ProductOrderCreateReq(
        String customerId,
        String tenantId,
        String orderType,
        String schedulingType,
        ReservationDateReq reservationDate,
        List<RelatedPartyReq> relatedParties,
        List<OrderSetReq> orderSets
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
            String contractId,
            String productOfferingId,
            String productOfferingName,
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
