package com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.presentation;

import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.ProductOrderCommandService;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.ProductOrderQueryService;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto.CreateOrderCommand;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto.SearchOrderQuery;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.contract.dto.UpdateOrderCommand;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.BillingAccount;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.Channel;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.Characteristic;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.DateRange;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.DeviceRef;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.Note;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.NumberResourceRef;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.OrderPrice;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.OrderRelationship;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.OrderSet;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.Place;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOfferingRef;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrder;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.ProductOrderItem;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.RelatedParty;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.RelatedProductInfo;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.ContractChangeCode;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderState;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.OrderType;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.ProductType;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.domain.type.SchedulingType;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.presentation.dto.ProductOrderCreateReq;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.presentation.dto.ProductOrderRes;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.presentation.dto.ProductOrderSearchReq;
import com.skt.bss.nova.ord.pord.capvld.internal.function.productorder.composite.presentation.dto.ProductOrderUpdateReq;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/product-orders")
@Tag(name = "ProductOrder", description = "주문 접수 및 처리 API")
public class ProductOrderController {

    private final ProductOrderCommandService commandService;
    private final ProductOrderQueryService   queryService;

    public ProductOrderController(ProductOrderCommandService commandService,
                                  ProductOrderQueryService queryService) {
        this.commandService = commandService;
        this.queryService   = queryService;
    }

    // ── 조회 ───────────────────────────────────────────────────

    @GetMapping("/{orderId}")
    @Operation(summary = "주문 단건 조회")
    public ResponseEntity<ProductOrderRes> findById(@PathVariable String orderId) {
        return queryService.findById(orderId)
                .map(ProductOrderRes::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/search")
    @Operation(summary = "주문 다건 조회", description = "조건 필드가 null이면 해당 조건은 무시합니다.")
    public ResponseEntity<List<ProductOrderRes>> search(@RequestBody ProductOrderSearchReq req) {
        SearchOrderQuery query = new SearchOrderQuery(
                req.tenantId(),
                req.customerId(),
                parseEnum(OrderState.class, req.state()),
                parseEnum(OrderType.class, req.orderType()),
                parseEnum(SchedulingType.class, req.schedulingType())
        );
        List<ProductOrderRes> result = queryService.search(query)
                .stream().map(ProductOrderRes::from).toList();
        return ResponseEntity.ok(result);
    }

    // ── 생성 / 수정 ────────────────────────────────────────────

    @PostMapping
    @Operation(summary = "주문 생성", description = "DRAFT 상태의 주문을 생성합니다.")
    public ResponseEntity<ProductOrderRes> createOrder(@RequestBody ProductOrderCreateReq req) {
        CreateOrderCommand command = new CreateOrderCommand(
                UUID.randomUUID().toString(),
                req.tenantId(),
                req.customerId(),
                parseEnum(OrderType.class, req.orderType()),
                parseEnum(SchedulingType.class, req.schedulingType()),
                toCreateDateRange(req.reservationDate()),
                null,
                toOrderSets(req.orderSets()),
                toCreateRelatedParties(req.relatedParties())
        );
        ProductOrder order = commandService.createOrder(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(ProductOrderRes.from(order));
    }

    @PatchMapping("/{orderId}")
    @Operation(summary = "주문 수정", description = "DRAFT 상태에서 주문 전체 항목을 수정합니다. null 필드는 변경하지 않습니다.")
    public ResponseEntity<ProductOrderRes> modifyOrder(
            @PathVariable String orderId,
            @RequestBody ProductOrderUpdateReq req) {
        UpdateOrderCommand command = new UpdateOrderCommand(
                req.customerId(),
                parseEnum(OrderType.class, req.orderType()),
                parseEnum(SchedulingType.class, req.schedulingType()),
                toDateRange(req.reservationDate()),
                toRelatedParties(req.relatedParties()),
                toOrderRelationships(req.orderRelationships()),
                toUpdateOrderSets(req.orderSets()),
                toNotes(req.notes())
        );
        ProductOrder order = commandService.modifyOrder(orderId, command);
        return ResponseEntity.ok(ProductOrderRes.from(order));
    }

    // ── 상태 전이 ──────────────────────────────────────────────

    @PostMapping("/{orderId}/submit")
    @Operation(summary = "주문 접수", description = "DRAFT → ACKNOWLEDGED 전이. 서명 완료 후 처리 대기 상태로 전환합니다.")
    public ResponseEntity<ProductOrderRes> submitOrder(@PathVariable String orderId) {
        ProductOrder order = commandService.submitOrder(orderId);
        return ResponseEntity.accepted().body(ProductOrderRes.from(order));
    }

    @PostMapping("/{orderId}/process")
    @Operation(summary = "주문 처리 시작", description = "ACKNOWLEDGED → IN_PROGRESS. 명시적 처리 시작 요청으로 처리 모듈에 위임합니다.")
    public ResponseEntity<ProductOrderRes> processOrder(@PathVariable String orderId) {
        ProductOrder order = commandService.processOrder(orderId);
        return ResponseEntity.accepted().body(ProductOrderRes.from(order));
    }

    @PostMapping("/{orderId}/cancel")
    @Operation(summary = "주문 취소", description = "DRAFT / ACKNOWLEDGED 상태에서만 취소 가능합니다.")
    public ResponseEntity<ProductOrderRes> cancelOrder(@PathVariable String orderId) {
        ProductOrder order = commandService.cancelOrder(orderId);
        return ResponseEntity.ok(ProductOrderRes.from(order));
    }

    @PostMapping("/{orderId}/retry")
    @Operation(summary = "실패 아이템 재처리", description = "FAILED / PARTIAL 상태에서 실패 아이템만 재처리합니다.")
    public ResponseEntity<ProductOrderRes> retryFailedItems(@PathVariable String orderId) {
        ProductOrder order = commandService.retryFailedItems(orderId);
        return ResponseEntity.ok(ProductOrderRes.from(order));
    }

    @DeleteMapping("/{orderId}")
    @Operation(summary = "주문 삭제", description = "DRAFT 상태에서만 주문을 물리 삭제합니다.")
    public ResponseEntity<Void> deleteOrder(@PathVariable String orderId) {
        commandService.deleteOrder(orderId);
        return ResponseEntity.noContent().build();
    }

    // ── 오류 처리 ──────────────────────────────────────────────

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, String>> handleBusinessException(RuntimeException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }

    // ── 변환 헬퍼 ──────────────────────────────────────────────

    private DateRange toDateRange(ProductOrderUpdateReq.ReservationDateReq req) {
        if (req == null) return null;
        LocalDateTime start = LocalDateTime.parse(req.startDate());
        LocalDateTime end   = req.endDate() != null ? LocalDateTime.parse(req.endDate()) : start;
        return DateRange.of(start, end);
    }

    private List<RelatedParty> toRelatedParties(List<ProductOrderUpdateReq.RelatedPartyReq> reqs) {
        if (reqs == null) return null;
        return reqs.stream().map(r -> new RelatedParty(
                r.orderPartySeq(), r.orderPartyClassCode(), r.customerId(),
                r.name(), r.role(), r.partyRelationDetailCode(),
                r.partyPhone(), r.customerTypeCode(), r.customerContact()
        )).toList();
    }

    private List<OrderRelationship> toOrderRelationships(List<ProductOrderUpdateReq.OrderRelationshipReq> reqs) {
        if (reqs == null) return null;
        return reqs.stream()
                .map(r -> new OrderRelationship(r.relationshipType(), r.relatedOrderId()))
                .toList();
    }

    private List<OrderSet> toUpdateOrderSets(List<ProductOrderUpdateReq.OrderSetReq> setReqs) {
        if (setReqs == null) return null;
        return setReqs.stream().map(setReq -> {
            OrderSet.Builder builder = OrderSet.builder().setId(setReq.setId());
            if (setReq.channel() != null) {
                ProductOrderUpdateReq.ChannelReq ch = setReq.channel();
                builder.channel(new Channel(ch.channelCode(), ch.channelDetail(),
                        ch.requestedApplyDate() != null ? LocalDateTime.parse(ch.requestedApplyDate()) : null));
            }
            if (setReq.orderPrice() != null) {
                ProductOrderUpdateReq.OrderPriceReq op = setReq.orderPrice();
                builder.orderPrice(new OrderPrice(op.paymentMethod(), op.paymentType(),
                        op.originalAmount(), op.discountAmount(), op.actualAmount()));
            }
            if (setReq.relatedProductInfo() != null) {
                ProductOrderUpdateReq.RelatedProductInfoReq rpi = setReq.relatedProductInfo();
                builder.relatedProductInfo(new RelatedProductInfo(rpi.required(), rpi.relatedContractId(), rpi.changeDetail()));
            }
            OrderSet set = builder.build();
            if (setReq.items() != null) {
                setReq.items().forEach(itemReq -> {
                    ProductOrderItem item = ProductOrderItem.builder()
                            .id(itemReq.id() != null ? itemReq.id() : UUID.randomUUID().toString())
                            .setId(setReq.setId())
                            .productType(parseEnum(ProductType.class, itemReq.productType()))
                            .contractChangeCode(parseEnum(ContractChangeCode.class, itemReq.contractChangeCode()))
                            .build();
                    if (itemReq.places() != null) {
                        itemReq.places().forEach(p ->
                                item.addPlace(new Place(p.role(), p.postCode(), p.streetAddress(), p.detailAddress())));
                    }
                    if (itemReq.billingAccount() != null) {
                        ProductOrderUpdateReq.BillingAccountReq ba = itemReq.billingAccount();
                        item.setBillingAccount(new BillingAccount(ba.id(), ba.name(), ba.paymentMethod()));
                    }
                    if (itemReq.deviceRef() != null) {
                        ProductOrderUpdateReq.DeviceRefReq dr = itemReq.deviceRef();
                        item.setDeviceRef(new DeviceRef(dr.deviceTypeCode(), dr.categoryCode(),
                                dr.modelCode(), dr.serialNumber(), dr.provisioningType()));
                    }
                    if (itemReq.characteristics() != null) {
                        itemReq.characteristics().forEach(c ->
                                item.addCharacteristic(new Characteristic(c.name(), c.value(), c.valueType())));
                    }
                    if (itemReq.numberResources() != null) {
                        itemReq.numberResources().forEach(n ->
                                item.addNumberResource(new NumberResourceRef(n.resourceType(), n.number(), n.usimNumber())));
                    }
                    set.addItem(item);
                });
            }
            return set;
        }).toList();
    }

    private List<Note> toNotes(List<ProductOrderUpdateReq.NoteReq> reqs) {
        if (reqs == null) return null;
        return reqs.stream()
                .map(r -> Note.of(r.author(), r.text()))
                .toList();
    }

    private List<OrderSet> toOrderSets(List<ProductOrderCreateReq.OrderSetReq> setReqs) {
        if (setReqs == null) return List.of();
        return setReqs.stream().map(setReq -> {
            OrderSet.Builder builder = OrderSet.builder().setId(setReq.setId());
            if (setReq.channel() != null) {
                ProductOrderCreateReq.ChannelReq ch = setReq.channel();
                builder.channel(new Channel(ch.channelCode(), ch.channelDetail(),
                        ch.requestedApplyDate() != null ? LocalDateTime.parse(ch.requestedApplyDate()) : null));
            }
            if (setReq.orderPrice() != null) {
                ProductOrderCreateReq.OrderPriceReq op = setReq.orderPrice();
                builder.orderPrice(new OrderPrice(op.paymentMethod(), op.paymentType(),
                        op.originalAmount(), op.discountAmount(), op.actualAmount()));
            }
            if (setReq.relatedProductInfo() != null) {
                ProductOrderCreateReq.RelatedProductInfoReq rpi = setReq.relatedProductInfo();
                builder.relatedProductInfo(new RelatedProductInfo(rpi.required(), rpi.relatedContractId(), rpi.changeDetail()));
            }
            OrderSet set = builder.build();
            if (setReq.items() != null) {
                setReq.items().forEach(itemReq -> {
                    ProductOrderItem item = ProductOrderItem.builder()
                            .id(itemReq.id() != null ? itemReq.id() : UUID.randomUUID().toString())
                            .setId(setReq.setId())
                            .productType(parseEnum(ProductType.class, itemReq.productType()))
                            .contractChangeCode(parseEnum(ContractChangeCode.class, itemReq.contractChangeCode()))
                            .contractId(itemReq.contractId())
                            .productOffering(itemReq.productOfferingId() != null
                                    ? new ProductOfferingRef(itemReq.productOfferingId(), itemReq.productOfferingName(), null)
                                    : null)
                            .build();
                    if (itemReq.places() != null) {
                        itemReq.places().forEach(p ->
                                item.addPlace(new Place(p.role(), p.postCode(), p.streetAddress(), p.detailAddress())));
                    }
                    if (itemReq.billingAccount() != null) {
                        ProductOrderCreateReq.BillingAccountReq ba = itemReq.billingAccount();
                        item.setBillingAccount(new BillingAccount(ba.id(), ba.name(), ba.paymentMethod()));
                    }
                    if (itemReq.deviceRef() != null) {
                        ProductOrderCreateReq.DeviceRefReq dr = itemReq.deviceRef();
                        item.setDeviceRef(new DeviceRef(dr.deviceTypeCode(), dr.categoryCode(),
                                dr.modelCode(), dr.serialNumber(), dr.provisioningType()));
                    }
                    if (itemReq.characteristics() != null) {
                        itemReq.characteristics().forEach(c ->
                                item.addCharacteristic(new Characteristic(c.name(), c.value(), c.valueType())));
                    }
                    if (itemReq.numberResources() != null) {
                        itemReq.numberResources().forEach(n ->
                                item.addNumberResource(new NumberResourceRef(n.resourceType(), n.number(), n.usimNumber())));
                    }
                    set.addItem(item);
                });
            }
            return set;
        }).toList();
    }

    private DateRange toCreateDateRange(ProductOrderCreateReq.ReservationDateReq req) {
        if (req == null) return null;
        LocalDateTime start = LocalDateTime.parse(req.startDate());
        LocalDateTime end   = req.endDate() != null ? LocalDateTime.parse(req.endDate()) : start;
        return DateRange.of(start, end);
    }

    private List<RelatedParty> toCreateRelatedParties(List<ProductOrderCreateReq.RelatedPartyReq> reqs) {
        if (reqs == null) return List.of();
        return reqs.stream().map(r -> new RelatedParty(
                r.orderPartySeq(), r.orderPartyClassCode(), r.customerId(),
                r.name(), r.role(), r.partyRelationDetailCode(),
                r.partyPhone(), r.customerTypeCode(), r.customerContact()
        )).toList();
    }

    private <E extends Enum<E>> E parseEnum(Class<E> type, String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return Enum.valueOf(type, value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(type.getSimpleName() + " 값이 올바르지 않습니다: " + value);
        }
    }
}
