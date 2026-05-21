package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.ProcessingStep;

import java.time.LocalDateTime;

/** ProductOrderItem 처리 단계 이력 Entity. */
public class OrderItemProcessingHistory {

    private final String id;
    private final String orderId;
    private final String itemId;
    private final ProcessingStep step;
    private final boolean success;
    private final String resultCode;
    private final String resultMessage;
    private final LocalDateTime processedAt;

    private OrderItemProcessingHistory(Builder builder) {
        this.id            = builder.id;
        this.orderId       = builder.orderId;
        this.itemId        = builder.itemId;
        this.step          = builder.step;
        this.success       = builder.success;
        this.resultCode    = builder.resultCode;
        this.resultMessage = builder.resultMessage;
        this.processedAt   = builder.processedAt;
    }

    public static Builder builder() { return new Builder(); }

    public String getId()             { return id; }
    public String getOrderId()        { return orderId; }
    public String getItemId()         { return itemId; }
    public ProcessingStep getStep()   { return step; }
    public boolean isSuccess()        { return success; }
    public String getResultCode()     { return resultCode; }
    public String getResultMessage()  { return resultMessage; }
    public LocalDateTime getProcessedAt() { return processedAt; }

    public static class Builder {
        private String id;
        private String orderId;
        private String itemId;
        private ProcessingStep step;
        private boolean success;
        private String resultCode;
        private String resultMessage;
        private LocalDateTime processedAt = LocalDateTime.now();

        public Builder id(String id)                       { this.id = id; return this; }
        public Builder orderId(String orderId)             { this.orderId = orderId; return this; }
        public Builder itemId(String itemId)               { this.itemId = itemId; return this; }
        public Builder step(ProcessingStep step)           { this.step = step; return this; }
        public Builder success(boolean success)            { this.success = success; return this; }
        public Builder resultCode(String resultCode)       { this.resultCode = resultCode; return this; }
        public Builder resultMessage(String resultMessage) { this.resultMessage = resultMessage; return this; }
        public Builder processedAt(LocalDateTime at)       { this.processedAt = at; return this; }
        public OrderItemProcessingHistory build()          { return new OrderItemProcessingHistory(this); }
    }
}
