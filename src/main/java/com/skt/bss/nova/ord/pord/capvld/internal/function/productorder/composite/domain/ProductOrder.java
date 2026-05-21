package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.statemachine.OrderItemStateMachine;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderItemState;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderState;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderType;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.SchedulingType;
import lombok.AccessLevel;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

/** 주문 Aggregate Root. */
@Getter
public class ProductOrder {

    private final OrderItemStateMachine itemStateMachine = new OrderItemStateMachine();

    private final String id;
    private final String tenantId;
    private String customerId;
    private OrderType orderType;
    private SchedulingType schedulingType;
    private DateRange reservationDate;
    private final LocalDateTime orderDate;
    private LocalDateTime expiryDate;
    private LocalDateTime completionDate;
    private OrderState state;

    @Getter(AccessLevel.NONE)
    private final List<OrderRelationship> orderRelationship = new ArrayList<>();
    @Getter(AccessLevel.NONE)
    private final List<RelatedParty> relatedParty = new ArrayList<>();
    @Getter(AccessLevel.NONE)
    private final List<OrderSet> orderSet = new ArrayList<>();
    @Getter(AccessLevel.NONE)
    private final List<Note> note = new ArrayList<>();

    private ProductOrder(Builder builder) {
        this.id              = builder.id;
        this.tenantId        = builder.tenantId;
        this.customerId      = builder.customerId;
        this.orderType       = builder.orderType;
        this.schedulingType  = builder.schedulingType;
        this.reservationDate = builder.reservationDate;
        this.orderDate       = builder.orderDate != null ? builder.orderDate : LocalDateTime.now();
        this.expiryDate      = builder.expiryDate;
        this.state           = OrderState.DRAFT;
    }

    public static Builder builder() { return new Builder(); }

    // ── 상태 전이 ──────────────────────────────────────────

    /** DRAFT 상태가 아니면 삭제 불가. */
    public void validateDeletion() {
        assertState(OrderState.DRAFT, "delete");
    }

    /** ACKNOWLEDGED 상태가 아니면 처리 시작 불가. processOrder() 전 ServiceImpl에서 사용. StateMachine 미경유. */
    public void assertProcessable() {
        assertState(OrderState.ACKNOWLEDGED, "processOrder");
    }

    /** DRAFT 상태에서만 주문 내용 수정 및 임시저장. DRAFT 이외 상태에서 호출 시 예외. */
    public void saveTemp(String customerId, OrderType orderType, SchedulingType schedulingType,
                         DateRange reservationDate, List<OrderSet> updatedSets,
                         List<RelatedParty> updatedParties, List<OrderRelationship> updatedRelationships,
                         List<Note> updatedNotes) {
        assertState(OrderState.DRAFT, "saveTemp");
        if (customerId != null)      this.customerId = customerId;
        if (orderType != null)       this.orderType = orderType;
        if (schedulingType != null)  this.schedulingType = schedulingType;
        if (reservationDate != null) this.reservationDate = reservationDate;
        if (updatedSets != null) {
            this.orderSet.clear();
            this.orderSet.addAll(updatedSets);
        }
        if (updatedParties != null) {
            this.relatedParty.clear();
            this.relatedParty.addAll(updatedParties);
        }
        if (updatedRelationships != null) {
            this.orderRelationship.clear();
            this.orderRelationship.addAll(updatedRelationships);
        }
        if (updatedNotes != null) {
            this.note.clear();
            this.note.addAll(updatedNotes);
        }
    }

    /** DRAFT → ACKNOWLEDGED: 고객 서명 완료, 이후 수정 불가. */
    public void submit() {
        assertState(OrderState.DRAFT, "submit");
        validateRequiredFields();
        allItems().forEach(item -> itemStateMachine.acknowledge(item));
        this.state = OrderState.ACKNOWLEDGED;
    }

    /** ACKNOWLEDGED → IN_PROGRESS: validation 통과 후 처리 시작. */
    public void startProcess() {
        assertState(OrderState.ACKNOWLEDGED, "startProcess");
        allItems().forEach(item -> itemStateMachine.dispatch(item));
        this.state = OrderState.IN_PROGRESS;
    }

    /** DRAFT / ACKNOWLEDGED → CANCELLED. */
    public void cancel() {
        if (state != OrderState.DRAFT && state != OrderState.ACKNOWLEDGED) {
            throw new IllegalStateException(
                    OrdBusinessErrorMessage.ORDER_CANCEL_NOT_ALLOWED.message());
        }
        allItems().forEach(item -> itemStateMachine.cancel(item));
        this.state = OrderState.CANCELLED;
    }

    /** ACKNOWLEDGED → REJECTED: validation 실패. */
    public void reject() {
        assertState(OrderState.ACKNOWLEDGED, "reject");
        this.state = OrderState.REJECTED;
    }

    /** FAILED → IN_PROGRESS: 실패 item 재처리. */
    public void retryFailedItems() {
        if (state != OrderState.FAILED) {
            throw new IllegalStateException(
                    OrdBusinessErrorMessage.RETRY_NOT_ALLOWED.message());
        }
        allItems()
                .filter(i -> i.getState() == OrderItemState.FAILED)
                .forEach(item -> itemStateMachine.retry(item));
        this.state = OrderState.IN_PROGRESS;
    }

    // ── 처리 결과 등록 ─────────────────────────────────────

    /** 외부 처리결과 수신 (IN_PROGRESS → COMPLETED/FAILED). 주문 전체 상태 자동 평가. */
    public void registerItemResult(String setId, String itemId,
                                   OrderItemState result, String resultCode) {
        ProductOrderItem item = findItem(setId, itemId);
        itemStateMachine.applyResult(item, result, resultCode);
        evaluateAndUpdateState();
    }

    /** 외부 체크결과 수신 (ACKNOWLEDGED 상태). 실패 시에만 FAILED 전환 및 주문 상태 재평가. */
    public void registerCheckResult(String setId, String itemId,
                                    boolean passed, String checkCode) {
        if (!passed) {
            ProductOrderItem item = findItem(setId, itemId);
            item.failCheck();
            evaluateAndUpdateState();
        }
    }

    // ── 기타 ───────────────────────────────────────────────

    public boolean isExpired() {
        return expiryDate != null && LocalDateTime.now().isAfter(expiryDate);
    }

    // ── 컬렉션 관리 / 조회 ─────────────────────────────────

    public void addOrderSet(OrderSet set)                { this.orderSet.add(set); }
    public void addRelatedParty(RelatedParty party)      { this.relatedParty.add(party); }
    public void addOrderRelationship(OrderRelationship r){ this.orderRelationship.add(r); }
    public void addNote(Note note)                       { this.note.add(note); }

    public List<OrderSet> getOrderSet()                  { return Collections.unmodifiableList(orderSet); }
    public List<RelatedParty> getRelatedParty()          { return Collections.unmodifiableList(relatedParty); }
    public List<OrderRelationship> getOrderRelationship(){ return Collections.unmodifiableList(orderRelationship); }
    public List<Note> getNote()                          { return Collections.unmodifiableList(note); }

    // ── private ────────────────────────────────────────────

    private void evaluateAndUpdateState() {
        List<ProductOrderItem> items = allItems().toList();
        if (items.isEmpty()) return;

        boolean allTerminal = items.stream().allMatch(ProductOrderItem::isTerminal);
        if (!allTerminal) return;

        boolean anyFailed = items.stream().anyMatch(i -> i.getState() == OrderItemState.FAILED);

        if (anyFailed) {
            this.state = OrderState.FAILED;
        } else {
            this.state = OrderState.COMPLETED;
            this.completionDate = LocalDateTime.now();
        }
    }

    private void validateRequiredFields() {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalStateException(
                    OrdBusinessErrorMessage.REQUIRED_CUSTOMER_ID.message());
        }
        if (orderSet.isEmpty()) {
            throw new IllegalStateException(
                    OrdBusinessErrorMessage.REQUIRED_ORDER_ITEM.message());
        }
        if (orderType == OrderType.CHANGE && allItems().count() > 1) {
            throw new IllegalStateException(
                    OrdBusinessErrorMessage.CHANGE_ORDER_SINGLE_ITEM_ONLY.message());
        }
    }

    private Stream<ProductOrderItem> allItems() {
        return orderSet.stream().flatMap(s -> s.getProductOrderItem().stream());
    }

    private OrderSet findSet(String setId) {
        return orderSet.stream()
                .filter(s -> s.getSetId().equals(setId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("OrderSet not found: " + setId));
    }

    private ProductOrderItem findItem(String setId, String itemId) {
        return findSet(setId).getProductOrderItem().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("ProductOrderItem not found: " + itemId));
    }

    private void assertState(OrderState expected, String action) {
        if (this.state != expected) {
            throw new IllegalStateException(
                    action + " not allowed in state: " + this.state + " (expected: " + expected + ")");
        }
    }

    // ── Builder ────────────────────────────────────────────

    public static class Builder {
        private String id;
        private String tenantId;
        private String customerId;
        private OrderType orderType;
        private SchedulingType schedulingType = SchedulingType.IMMEDIATE;
        private DateRange reservationDate;
        private LocalDateTime orderDate;
        private LocalDateTime expiryDate;

        public Builder id(String id)                            { this.id = id; return this; }
        public Builder tenantId(String tenantId)                { this.tenantId = tenantId; return this; }
        public Builder customerId(String customerId)            { this.customerId = customerId; return this; }
        public Builder orderType(OrderType orderType)           { this.orderType = orderType; return this; }
        public Builder schedulingType(SchedulingType type)      { this.schedulingType = type; return this; }
        public Builder reservationDate(DateRange date)          { this.reservationDate = date; return this; }
        public Builder orderDate(LocalDateTime date)            { this.orderDate = date; return this; }
        public Builder expiryDate(LocalDateTime date)           { this.expiryDate = date; return this; }
        public ProductOrder build()                             { return new ProductOrder(this); }
    }
}
