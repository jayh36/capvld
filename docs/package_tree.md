## 1. 패키지 구조 (Java)

> 프로젝트명: `nova-ord-pord-capvld`  
> 베이스 패키지: `com.skt.bss.nova.ord.pord.capvld`  
> ProductOrder는 모든 작업이 복수 테이블(Aggregate)을 함께 처리하므로 `composite` 단일 구성

### 1-1. 모듈 구성 및 의존 관계

```
nova-ord-pord-capvld/
├── boot/                              ← Spring Boot 실행
├── internal/                          ← 핵심 비즈니스 로직
├── shared-capvld-api/                 ← 타 모듈에 공개하는 서비스 계약 (인터페이스 + DTO)
├── shared-capvld-core/                ← Api*Service → internal 서비스 연결 프록시
└── library/
    └── nova-ord-pord-capvld-core-starter/   ← Spring Boot Auto-Configuration
```

**모듈 간 의존 방향**

```
boot
└── internal

shared-capvld-core
├── shared-capvld-api   (계약 구현)
└── internal            (내부 서비스 참조)

library/core-starter
├── shared-capvld-api   (외부에 api 노출)
└── shared-capvld-core  (proxy 빈 포함)

shared-capvld-api
└── (의존 없음 — 순수 계약)
```

### 1-2. `boot` 모듈

```
boot/src/main/java/com/skt/bss/nova/ord/pord/capvld/
├── NovaOrdPordCapvldApplication.java
└── config/
    ├── InternalSpringConfig.java      (@ComponentScan "...capvld.internal")
    └── InfraSpringConfig.java         (@ComponentScan "...sdk.techplatform")

boot/src/main/resources/
├── application.yml
└── logback-spring.xml
```

### 1-3. `internal` 모듈

**`application/` 레이어 설계 패턴**

| 패키지 | 패턴 | 변동 축 | 확장 방법 |
|---|---|---|---|
| `application/validation/` | Validator Chain | 생성 시점 / 제출 시점 두 단계 분리 | `CreateOrderValidator` 또는 `OrderValidator` 구현 클래스 추가 |
| `application/scheduling/` | Template Method | `SchedulingType` (즉시/예약/예약판매) | `OrderSchedulingHandler` 상속 후 `canExecuteNow()` 구현 |
| `application/processor/` | Strategy | `ProductType` × `OrderType` | `OrderItemProcessor` 구현 클래스 추가 |

**`ProductOrderOrchestrationService` 처리 흐름**

```
create(CreateOrderCommand)
    │
    ├── CreateOrderValidatorChain   입력값 구조 검증 (필수필드·예약일자)
    └── ProductOrder 생성 (DRAFT)

submitOrder(orderId)                                      ← POST /product-orders/{id}/submit
    │
    ├── OrderValidatorChain         비즈니스 정책 검증 (중복·자격·정책·단건제한)
    └── stateMachine.submit()       DRAFT → ACKNOWLEDGED  (처리 대기 상태 유지)

processOrder(orderId)                                     ← POST /product-orders/{id}/process (명시적 처리 시작)
    │
    └── orchestrationService.process()
            │
            ▼
    OrderSchedulingHandler (SchedulingType으로 선택)
        ├── validateAtExecution()   예약 주문 실행 시점 재검증
        ├── canExecuteNow()         시간 조건 (예약일 도래 여부)
        ├── order.startProcess()    ACKNOWLEDGED → IN_PROGRESS
        └── OrderItemDispatcher.dispatch()
                │
                ▼
            OrderItemProcessor  (ProductType + OrderType으로 선택)
            ├── AbstractOrderItemProcessor  preProcess → doProcess → postProcess
            │       └── postProcess: order.registerItemResult() → evaluateAndUpdateState()
            ├── mobile/MobileNewSubscriptionProcessor
            ├── mobile/MobileTerminationProcessor
            ├── wire/WireNewSubscriptionProcessor
            └── DefaultOrderItemProcessor   (fallback)
```

```
src/main/java/com/skt/bss/nova/ord/pord/capvld/
│
├── NovaOrdPordCapvldApplication.java              (Spring Boot 진입점)
│
├── config/                                        # Spring Bean 등록 + OpenAPI 설정
│   ├── AppConfig.java                             (전체 Bean 조립 — 인메모리 store, Validator, Processor, Service)
│   └── OpenApiConfig.java                         (Swagger 제목·설명·버전 설정)
│
└── internal/function/productorder/composite/
    │
    ├── presentation/                              # REST Controller + Req/Res DTO (Swagger 테스트용)
    │   ├── ProductOrderController.java            (8개 엔드포인트, @ExceptionHandler 포함)
    │   └── dto/
    │       ├── ProductOrderCreateReq.java         (주문 생성 요청 — 중첩 record: OrderSetReq, ItemReq)
    │       ├── ProductOrderUpdateReq.java         (주문 수정 요청 — 중첩 record: OrderSetReq, ItemReq, RelatedPartyReq, NoteReq 등)
    │       ├── ProductOrderSearchReq.java         (다건 조회 조건 요청 — tenantId·customerId·state·orderType·schedulingType)
    │       └── ProductOrderRes.java               (주문 응답 — 중첩 record: OrderSetRes, ItemRes, static from())
    │
    ├── contract/                                  # 타모듈 공개 계약층 (타모듈은 이 패키지만 의존)
    │   ├── ProductOrderCommandService.java        (쓰기 서비스 인터페이스)
    │   ├── ProductOrderQueryService.java          (읽기 서비스 인터페이스)
    │   └── dto/
    │       ├── CreateOrderCommand.java            (주문 생성 커맨드)
    │       ├── UpdateOrderCommand.java            (임시저장 커맨드 — DRAFT 수정 가능 필드)
    │       ├── SearchOrderQuery.java              (다건 조회 쿼리 — tenantId·customerId·state·orderType·schedulingType)
    │       ├── CheckResultCallbackCommand.java    (체크결과 콜백 — 타모듈 직접 서비스 호출용)
    │       └── ItemResultCallbackCommand.java     (처리결과 콜백 — 타모듈 직접 서비스 호출용)
    │
    ├── domain/                                    # 도메인 엔티티 + 비즈니스 규칙
    │   ├── ProductOrder.java                      (Aggregate Root Entity)
    │   ├── OrderSet.java                          (Entity)
    │   ├── ProductOrderItem.java                  (Entity)
    │   ├── OrderItemProcessingHistory.java        (Entity)
    │   ├── RelatedParty.java                      (Value Object)
    │   ├── OrderRelationship.java                 (Value Object)
    │   ├── Channel.java                           (Value Object)
    │   ├── OrderPrice.java                        (Value Object)
    │   ├── RelatedProductInfo.java                (Value Object)
    │   ├── ProductOfferingRef.java                (Value Object)
    │   ├── ProductOrderItemRelationship.java      (Value Object)
    │   ├── BillingAccount.java                    (Value Object)
    │   ├── OneTimePayment.java                    (Value Object)
    │   ├── NumberResourceRef.java                 (Value Object)
    │   ├── DeviceRef.java                         (Value Object)
    │   ├── Place.java                             (Value Object)
    │   ├── Characteristic.java                    (Value Object — 상품유형별 상세 속성 키-값 쌍)
    │   ├── Note.java                              (Value Object — TMF622 Note: author·date·text)
    │   ├── ValidationResult.java                  (Value Object — 검증 결과 코드·메시지 보유)
    │   ├── DateRange.java                         (Value Object — 예약 처리가능 시작·종료일자 범위)
    │   ├── OrdBusinessErrorMessage.java           (비즈니스 오류 코드 Enum — NORDE0001~)
    │   ├── type/                                  # 도메인 Enum 타입
    │   │   ├── OrderState.java                    (주문 상태 — DRAFT / ACKNOWLEDGED / IN_PROGRESS / COMPLETED / PARTIAL / FAILED / CANCELLED / REJECTED)
    │   │   ├── SetProcessingState.java            (SET 처리 상태 — PENDING / IN_PROGRESS / COMPLETED / PARTIAL / FAILED)
    │   │   ├── OrderItemState.java                (주문상품 상태 — DRAFT / ACKNOWLEDGED / IN_PROGRESS / COMPLETED / FAILED / CANCELLED)
    │   │   ├── OrderType.java                     (주문 업무 유형 — NEW_SUBSCRIPTION / CHANGE / TERMINATION / SUSPENSION / RESUME / USAGE_PURCHASE)
    │   │   ├── SchedulingType.java                (처리 시점 유형 — IMMEDIATE / RESERVATION / RESERVATION_SALE)
    │   │   ├── ContractChangeCode.java            (아이템 상세 업무 코드 — Processor 라우팅 아닌 처리 내부 참조용)
    │   │   ├── ProductType.java                   (상품 유형 — MOBILE / WIRE / DEVICE / TECH / ALLIANCE)
    │   │   └── ProcessingStep.java                (처리 단계 코드 — VALIDATION / CONTRACT_CREATION / ... / COMPLETED)
    │   └── statemachine/
    │       ├── ProductOrderStateMachine.java      (주문 상태전이 조율자 — submit/cancel/retryFailedItems)
    │       ├── OrderItemStateMachine.java         (주문상품 상태전이 조율자 — acknowledge/dispatch/applyResult/cancel/retry)
    │       ├── handler/                           # ProductOrder 상태별 핸들러 (State Pattern)
    │       │   ├── ProductOrderStateHandler.java  (인터페이스)
    │       │   ├── DraftState.java
    │       │   ├── AcknowledgedState.java
    │       │   ├── InProgressState.java
    │       │   ├── CompletedState.java
    │       │   ├── FailedState.java
    │       │   ├── PartialState.java
    │       │   ├── CancelledState.java
    │       │   └── RejectedState.java
    │       └── itemhandler/                       # ProductOrderItem 상태별 핸들러 (State Pattern)
    │           ├── OrderItemStateHandler.java     (인터페이스)
    │           ├── ItemDraftState.java
    │           ├── ItemAcknowledgedState.java
    │           ├── ItemInProgressState.java
    │           ├── ItemCompletedState.java
    │           ├── ItemFailedState.java
    │           └── ItemCancelledState.java
    │
    └── application/                               # 서비스 구현체 + 처리 로직
        ├── ProductOrderCommandServiceImpl.java    (ProductOrderCommandService 구현)
        ├── ProductOrderQueryServiceImpl.java      (ProductOrderQueryService 구현)
        ├── ProductOrderOrchestrationService.java  (SchedulingType으로 핸들러 선택 후 위임)
        │
        ├── validation/                            # [Validator Chain 패턴] 두 단계 검증
        │   │                                      # ─ 생성 시점 (CreateOrderCommand 기준) ─
        │   ├── CreateOrderValidator.java          (인터페이스 — validate(CreateOrderCommand) + order())
        │   ├── CreateOrderValidatorChain.java     (order() 오름차순 순차 실행, fail-fast)
        │   ├── RequiredFieldValidator.java        (필수 필드 — customerId·orderType·아이템 존재, order=1)
        │   ├── ReservationDateValidator.java      (예약일자 — 예약/예약판매 시 reservationDate 유효성, order=2)
        │   │                                      # ─ 제출 시점 (ProductOrder 기준) ─
        │   ├── OrderValidator.java                (인터페이스 — validate(ProductOrder) + order())
        │   ├── OrderValidatorChain.java           (order() 오름차순 순차 실행, fail-fast)
        │   ├── DuplicateOrderValidator.java       (중복 주문 — order=1)
        │   ├── CustomerQualificationValidator.java (고객 가입 자격 — order=2)
        │   ├── ProductPolicyValidator.java        (상품 정책 — order=3)
        │   ├── ChangeOrderSingleItemValidator.java (변경 주문 단건 제한 — order=4)
        │   └── ReservationRevalidator.java        (예약 주문 실행 시점 재검증 — validateAtExecution() 내부 호출)
        │
        ├── scheduling/                            # [Template Method 패턴] 처리 시점별 흐름 골격
        │   ├── OrderSchedulingHandler.java        (추상 클래스 — execute() 골격 정의)
        │   │                                       execute(): validateAtExecution → canExecuteNow → startProcess → dispatchItems → notifyResult
        │   ├── OrderItemDispatcher.java           (item 순회 → ProductType+OrderType으로 Processor 선택)
        │   ├── ImmediateOrderHandler.java         (즉시 처리)
        │   ├── ReservationOrderHandler.java       (예약 — 처리가능일 도래 여부 확인)
        │   └── ReservationSaleOrderHandler.java   (예약판매 — 예약판매 특화 정책)
        │
        └── processor/                             # [Strategy 패턴] ProductType × OrderType별 처리 로직
            ├── OrderItemProcessor.java            (인터페이스 — supports(ProductType, OrderType) + process())
            ├── AbstractOrderItemProcessor.java    (추상 클래스 — Template Method: preProcess → doProcess → postProcess)
            ├── DefaultOrderItemProcessor.java     (fallback — supports()=true, 전용 Processor 없을 때)
            ├── mobile/
            │   ├── MobileNewSubscriptionProcessor.java  (신규가입 — 번호할당·계약생성)
            │   └── MobileTerminationProcessor.java      (해지 — 위약금·환급 계산)
            └── wire/
                └── WireNewSubscriptionProcessor.java    (신규가입 — 설치일정·장비 배정)
```

### 1-4. `shared-capvld-api` 모듈

타 모듈이 주문 서비스를 호출할 때 사용하는 순수 계약. 내부 구현 의존 없음.

```
shared-capvld-api/src/main/java/com/skt/bss/nova/ord/pord/capvld/api/function/productorder/composite/contract/
├── ApiProductOrderService.java
└── dto/
    ├── ApiProductOrderIn.java
    └── ApiProductOrderOut.java
```

### 1-5. `shared-capvld-core` 모듈

`ApiProductOrderService` → `ProductOrderCommandService` / `ProductOrderQueryService` 연결 프록시.

```
shared-capvld-core/src/main/java/com/skt/bss/nova/ord/pord/capvld/core/function/productorder/composite/
└── ApiProductOrderServiceCoreProxy.java           (package-private)
```

### 1-6. `library/nova-ord-pord-capvld-core-starter` 모듈

타 모듈이 `implementation("...nova-ord-pord-capvld-core-starter")` 추가 시 `ApiProductOrderService` 빈 자동 등록.

```
library/nova-ord-pord-capvld-core-starter/src/main/java/com/skt/bss/nova/ord/pord/capvld/autoconfigure/
└── CapvldAutoConfiguration.java                   (@Configuration @ComponentScan "...capvld")

---


