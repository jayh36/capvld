package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.ContractChangeCode;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderItemState;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.ProductType;
import lombok.AccessLevel;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** OrderSet 내 개별 계약대상 상품 단위 Entity. */
@Getter
public class ProductOrderItem {

    private final String id;
    private final String setId;
    private ProductType productType;
    private ContractChangeCode contractChangeCode;
    private String contractId;
    private ProductOfferingRef productOffering;
    private OrderItemState state;
    private ValidationResult validationResult;

    @Getter(AccessLevel.NONE)
    private final List<Characteristic> characteristic = new ArrayList<>();
    @Getter(AccessLevel.NONE)
    private final List<ProductOrderItemRelationship> itemRelationship = new ArrayList<>();
    @Getter(AccessLevel.NONE)
    private final List<NumberResourceRef> numberResource = new ArrayList<>();
    @Getter(AccessLevel.NONE)
    private final List<Place> place = new ArrayList<>();
    @Getter(AccessLevel.NONE)
    private final List<OrderItemProcessingHistory> processingHistory = new ArrayList<>();

    private BillingAccount billingAccount;
    private OneTimePayment oneTimePayment;
    private DeviceRef deviceRef;

    private ProductOrderItem(Builder builder) {
        this.id                  = builder.id;
        this.setId               = builder.setId;
        this.productType         = builder.productType;
        this.contractChangeCode  = builder.contractChangeCode;
        this.contractId          = builder.contractId;
        this.productOffering     = builder.productOffering;
        this.state               = OrderItemState.DRAFT;
    }

    public static Builder builder() { return new Builder(); }

    // ── 상태 전이 ──────────────────────────────────────────

    public void acknowledge() {
        assertState(OrderItemState.DRAFT, "acknowledge");
        this.state = OrderItemState.ACKNOWLEDGED;
    }

    public void startProcess() {
        assertState(OrderItemState.ACKNOWLEDGED, "startProcess");
        this.state = OrderItemState.IN_PROGRESS;
    }

    public void complete() {
        assertState(OrderItemState.IN_PROGRESS, "complete");
        this.state = OrderItemState.COMPLETED;
    }

    public void fail() {
        assertState(OrderItemState.IN_PROGRESS, "fail");
        this.state = OrderItemState.FAILED;
    }

    public void cancel() {
        if (state == OrderItemState.COMPLETED || state == OrderItemState.CANCELLED) {
            throw new IllegalStateException("cancel not allowed in state: " + state);
        }
        this.state = OrderItemState.CANCELLED;
    }

    /** 체크 단계(ACKNOWLEDGED)에서 외부 체크 실패 확정. */
    public void failCheck() {
        assertState(OrderItemState.ACKNOWLEDGED, "failCheck");
        this.state = OrderItemState.FAILED;
    }

    /** FAILED → ACKNOWLEDGED 복귀. ProductOrder.retryFailedItems() 내부에서만 호출. */
    public void retry() {
        assertState(OrderItemState.FAILED, "retry");
        this.state = OrderItemState.ACKNOWLEDGED;
    }

    public void applyResult(OrderItemState result, String resultCode) {
        if (result == OrderItemState.COMPLETED) complete();
        else if (result == OrderItemState.FAILED) fail();
        else throw new IllegalArgumentException("Unsupported result state: " + result);
    }

    // ── 이력 추가 ──────────────────────────────────────────

    public void addHistory(OrderItemProcessingHistory history) {
        this.processingHistory.add(history);
    }

    // ── 상태 조회 ──────────────────────────────────────────

    public boolean isTerminal() {
        return state == OrderItemState.COMPLETED
                || state == OrderItemState.FAILED
                || state == OrderItemState.CANCELLED;
    }

    // ── 컬렉션 조회 ────────────────────────────────────────

    public List<Characteristic> getCharacteristic()              { return Collections.unmodifiableList(characteristic); }
    public List<Place> getPlace()                                { return Collections.unmodifiableList(place); }
    public List<NumberResourceRef> getNumberResource()           { return Collections.unmodifiableList(numberResource); }
    public List<OrderItemProcessingHistory> getProcessingHistory(){ return Collections.unmodifiableList(processingHistory); }

    // ── Setter ─────────────────────────────────────────────

    public void setValidationResult(ValidationResult validationResult) { this.validationResult = validationResult; }
    public void setBillingAccount(BillingAccount billingAccount)       { this.billingAccount = billingAccount; }
    public void setOneTimePayment(OneTimePayment oneTimePayment)       { this.oneTimePayment = oneTimePayment; }
    public void setDeviceRef(DeviceRef deviceRef)                      { this.deviceRef = deviceRef; }
    public void addCharacteristic(Characteristic c)    { this.characteristic.add(c); }
    public void addPlace(Place p)                      { this.place.add(p); }
    public void addNumberResource(NumberResourceRef n) { this.numberResource.add(n); }

    // ── 내부 ───────────────────────────────────────────────

    private void assertState(OrderItemState expected, String action) {
        if (this.state != expected) {
            throw new IllegalStateException(
                    action + " not allowed in state: " + this.state + " (expected: " + expected + ")");
        }
    }

    // ── Builder ────────────────────────────────────────────

    public static class Builder {
        private String id;
        private String setId;
        private ProductType productType;
        private ContractChangeCode contractChangeCode;
        private String contractId;
        private ProductOfferingRef productOffering;

        public Builder id(String id)                                   { this.id = id; return this; }
        public Builder setId(String setId)                             { this.setId = setId; return this; }
        public Builder productType(ProductType productType)            { this.productType = productType; return this; }
        public Builder contractChangeCode(ContractChangeCode code)     { this.contractChangeCode = code; return this; }
        public Builder contractId(String contractId)                   { this.contractId = contractId; return this; }
        public Builder productOffering(ProductOfferingRef ref)         { this.productOffering = ref; return this; }
        public ProductOrderItem build()                                { return new ProductOrderItem(this); }
    }
}
