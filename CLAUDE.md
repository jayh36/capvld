# nova-ord-pord-capvld — Claude 작업 지침

## 프로젝트 개요

차세대 BSS 주문 도메인 설계·구현 프로젝트.  
기준 표준: **TMF622 Product Ordering Management API v5**  
아키텍처: **Service Based Architecture (SBA)** + **DDD**

---

## 참조 문서

| 문서 | 역할 |
|---|---|
| `docs/domain_design.md` | Aggregate·Entity·VO·상태전이·처리우선순위 정의 (핵심 설계서) |
| `docs/class_method_definition.md` | 클래스·메서드 시그니처 정의 |
| `docs/interface_design.md` | HTTP API 명세 (TMF622 기준) |
| `docs/설계고민사항.md` | 설계 방안 비교·결론 기록 |
| `docs/requrirements.md` | 기능 요구사항 |
| `docs/REST_API_GUIDE.md` | SKT NOVA REST API 가이드 |

---

## 도메인 모델 구조

```
ProductOrder (Aggregate Root)
└── OrderSet[] (SET 블록)
      ├── ProductOrderItem[] (계약대상 상품)
      │     ├── Characteristic[]              ← itemCharacteristic Key-Value
      │     ├── ProductOrderItemRelationship[]
      │     ├── BillingAccount
      │     ├── OneTimePayment
      │     ├── NumberResourceRef[]
      │     ├── DeviceRef
      │     ├── Place[]
      │     └── OrderItemProcessingHistory[]
      ├── Channel
      ├── OrderPrice
      └── RelatedProductInfo
```

---

## 패키지 구조

```
composite/
├── contract/            ← 타 모듈이 의존하는 유일한 공개 API
│   ├── ProductOrderCommandService  (interface)
│   ├── ProductOrderQueryService    (interface)
│   └── dto/             ← CreateOrderCommand, UpdateOrderCommand, SearchOrderQuery
│                           CheckResultCallbackCommand, ItemResultCallbackCommand
├── application/
│   ├── ProductOrderCommandServiceImpl
│   ├── ProductOrderQueryServiceImpl
│   ├── ProductOrderOrchestrationService
│   ├── validation/      ← CreateOrderValidatorChain, OrderValidatorChain
│   │                       CreateOrderValidator (interface), OrderValidator (interface)
│   │                       RequiredFieldValidator, ReservationDateValidator
│   │                       DuplicateOrderValidator, CustomerQualificationValidator
│   │                       ProductPolicyValidator, ChangeOrderSingleItemValidator
│   │                       ReservationRevalidator
│   ├── scheduling/      ← OrderSchedulingHandler (interface)
│   │                       ImmediateOrderHandler, ReservationOrderHandler
│   │                       ReservationSaleOrderHandler, OrderItemDispatcher
│   └── processor/       ← OrderItemProcessor (interface), AbstractOrderItemProcessor
│                           DefaultOrderItemProcessor
│                           mobile/ — MobileNewSubscriptionProcessor, MobileTerminationProcessor
│                           wire/   — WireNewSubscriptionProcessor
├── domain/
│   ├── ProductOrder.java
│   ├── OrderSet.java
│   ├── ProductOrderItem.java
│   ├── (VO 클래스들)
│   ├── type/            ← OrderState, OrderItemState, SetProcessingState
│   │                       OrderType, ProductType, ContractChangeCode
│   │                       SchedulingType, ProcessingStep
│   └── statemachine/
│         ├── ProductOrderStateMachine
│         ├── OrderItemStateMachine
│         ├── handler/   ← ProductOrderStateHandler (interface)
│         │                 DraftState, AcknowledgedState, InProgressState
│         │                 CompletedState, FailedState, PartialState
│         │                 CancelledState, RejectedState
│         └── itemhandler/ ← OrderItemStateHandler (interface)
│                             ItemDraftState, ItemAcknowledgedState, ItemInProgressState
│                             ItemCompletedState, ItemFailedState, ItemCancelledState
└── presentation/
      ├── ProductOrderController   ← Swagger 테스트용 (8개 엔드포인트)
      └── dto/                     ← ProductOrderCreateReq, ProductOrderUpdateReq
                                      ProductOrderSearchReq, ProductOrderRes
```

---

## 확정된 핵심 설계 결정

### 1. 레이어 의존 방향
```
presentation → contract → application → domain
```
- 타 모듈은 반드시 `contract/` 인터페이스만 의존. `application/`, `domain/` 직접 참조 금지.
- 기능 추가 시 `contract/` 인터페이스 먼저 정의 → `application/` 구현 순서.

### 2. 상태 관리 — State Pattern
- `ProductOrderStateMachine`, `OrderItemStateMachine`이 상태 전이 책임.
- 허용되지 않은 이벤트 → `IllegalStateException`.
- 서비스 레이어에 if/else 상태 분기 작성 금지.

### 3. 처리 전략 — Strategy + Template Method
- Dispatch key: `OrderItemProcessor.supports(ProductType, OrderType)`.
- **ContractChangeCode는 라우팅 키가 아님** — 내부 처리 참조용.
- 공통 흐름(validate → doProcess → recordHistory)은 `AbstractOrderItemProcessor`에 고정.

### 4. 검증 — 두 단계 체인
- **생성 시**: `CreateOrderValidatorChain` → `CreateOrderCommand` 기준 (필수필드, 예약일자)
- **접수 시**: `OrderValidatorChain` → `ProductOrder` 기준 (중복, 자격, 정책, 단건제한)
- 두 개의 `OrderValidatorChain` Bean: `orderValidatorChain`(submit용), `revalidatorChain`(예약 재실행용)

### 5. 콜백 — 모듈 간 직접 서비스 호출
- `ProductOrderCommandService.reportCheckResult()` / `reportItemResult()` — 직접 호출
- **HTTP 콜백 엔드포인트 추가 금지**. 타 모듈은 서비스를 직접 주입하여 호출.

### 6. API 다형성 — itemCharacteristic
- 상품유형별 속성은 `Characteristic` Key-Value 배열로 표현.
- `@type`은 TMF622 표준에 따라 리소스 타입 식별 용도로만 사용.

### 7. CHANGE orderType 단건 제한
- `orderType = CHANGE`인 주문은 `ProductOrderItem`이 단건(1개)만 허용.
- `ChangeOrderSingleItemValidator`가 submit-time 체인 order=4 위치에서 검증.

### 8. 주문 상태 결정 규칙 (단순화)
- item 하나라도 FAILED → 주문 `FAILED`
- 전체 COMPLETED → 주문 `COMPLETED`
- `PARTIAL` 상태 없음 — `SetProcessingState`, `PartialState` 제거됨.

---

## HTTP 엔드포인트 (8개, Swagger 테스트용)

| 메서드 | 경로 | 설명 |
|---|---|---|
| GET | `/product-orders/{id}` | 단건 조회 |
| POST | `/product-orders/search` | 다건 조회 |
| POST | `/product-orders` | 주문 생성 (DRAFT) |
| PATCH | `/product-orders/{id}` | 주문 수정 (DRAFT만) |
| POST | `/product-orders/{id}/submit` | 접수 DRAFT→ACKNOWLEDGED |
| POST | `/product-orders/{id}/process` | 처리시작 ACKNOWLEDGED→IN_PROGRESS |
| POST | `/product-orders/{id}/cancel` | 취소 |
| POST | `/product-orders/{id}/retry` | 실패 아이템 재처리 |
| DELETE | `/product-orders/{id}` | 물리삭제 (DRAFT만) |

---

## 코딩 규칙

- 코멘트는 WHY가 비명확한 경우에만 작성. 한국어 비즈니스 코멘트 자연스럽게 사용.
- 설계 문서 변경 시 `domain_design.md` §10-3 패키지 구조 섹션도 함께 현행화.
- 설계 의사결정 질문("어디서 제어해야 하나?")이 나오면 2-3개 옵션과 트레이드오프를 먼저 제시하고 구현은 확인 후.
- 새 파일 추가/삭제 후 패키지 구조 업데이트 제안.
