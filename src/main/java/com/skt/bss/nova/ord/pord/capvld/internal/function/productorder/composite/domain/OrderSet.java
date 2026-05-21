package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

import lombok.AccessLevel;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 번들(SET) 단위 중간 집합체. */
@Getter
public class OrderSet {

    private final String setId;
    @Getter(AccessLevel.NONE)
    private final List<ProductOrderItem> productOrderItem = new ArrayList<>();
    private Channel channel;
    private OrderPrice orderPrice;
    private RelatedProductInfo relatedProductInfo;

    private OrderSet(Builder builder) {
        this.setId               = builder.setId;
        this.channel             = builder.channel;
        this.orderPrice          = builder.orderPrice;
        this.relatedProductInfo  = builder.relatedProductInfo;
    }

    public static Builder builder() { return new Builder(); }

    // ── 상품 관리 / 조회 ───────────────────────────────────

    public void addItem(ProductOrderItem item)               { this.productOrderItem.add(item); }
    public List<ProductOrderItem> getProductOrderItem()      { return Collections.unmodifiableList(productOrderItem); }

    public void setChannel(Channel channel)                         { this.channel = channel; }
    public void setOrderPrice(OrderPrice orderPrice)                { this.orderPrice = orderPrice; }
    public void setRelatedProductInfo(RelatedProductInfo info)      { this.relatedProductInfo = info; }

    // ── Builder ────────────────────────────────────────────

    public static class Builder {
        private String setId;
        private Channel channel;
        private OrderPrice orderPrice;
        private RelatedProductInfo relatedProductInfo;

        public Builder setId(String setId)                          { this.setId = setId; return this; }
        public Builder channel(Channel channel)                     { this.channel = channel; return this; }
        public Builder orderPrice(OrderPrice orderPrice)            { this.orderPrice = orderPrice; return this; }
        public Builder relatedProductInfo(RelatedProductInfo info)  { this.relatedProductInfo = info; return this; }
        public OrderSet build()                                     { return new OrderSet(this); }
    }
}
