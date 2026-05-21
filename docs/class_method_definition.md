# 클래스·메서드 정의서

> 프로젝트: nova-ord-pord-capvld  
> 기준 패키지: `com.skt.bss.nova.ord.pord.capvld`  
> 작성일: 2026-05-08

---

## 변경 이력

| 버전 | 일자 | 변경 내용 | 작성자 |
|---|---|---|---|
| 0.1 | 2026-05-08 | 초안 작성 — 핵심 클래스 7종 정의 | - |
| 0.2 | 2026-05-08 | 메서드 상세 전수 보완 — 목록 대비 누락 22개 추가 | - |
| 0.3 | 2026-05-08 | saveTemp 파라미터 전체 수정 가능 필드로 확장 반영 | - |
| 0.4 | 2026-05-13 | §2-1 메서드 네이밍 정비 (createOrder·modifyOrder 등) 및 누락 5종 추가, §2-2 전면 재작성 (search·4종 조회 메서드 추가) | - |
| 0.5 | 2026-05-13 | §2-1 submitOrder/processOrder 분리 — processOrder 신규 추가 (H003-0002) | - |
| 0.6 | 2026-05-18 | §4 Application Layer 신규 추가 — Validation·Scheduling·Processor 인터페이스·추상클래스 7종 정의 | - |
| 0.7 | 2026-05-19 | PARTIAL 상태 제거 — retryFailedItems 선행조건 FAILED만, evaluateAndUpdateState 후행조건 단순화. OrderSet.evaluateState() 및 setProcessingState 필드 제거. SET 상태 평가 호출 관련 후행조건 수정 | - |

---

## 목차

1. [도메인 계층](#1-도메인-계층)
   - [ProductOrder](#1-1-productorder)
   - [OrderSet](#1-2-orderset)
   - [ProductOrderItem](#1-3-productorderitem)
2. [서비스 계층 (인터페이스)](#2-서비스-계층-인터페이스)
   - [ProductOrderCommandService](#2-1-productordercommandservice)
   - [ProductOrderQueryService](#2-2-productorderqueryservice)
3. [도메인 서비스 계층](#3-도메인-서비스-계층)
   - [ProductOrderStateMachine](#3-1-productorderstatemachine)
   - [OrderItemStateMachine](#3-2-orderitemstatemachine)
4. [Application Layer — Validation / Scheduling / Processor](#4-application-layer--validation--scheduling--processor)
   - [CreateOrderValidator](#4-1-createordervalidator)
   - [OrderValidator](#4-2-ordervalidator)
   - [CreateOrderValidatorChain](#4-3-createordervalidatorchain)
   - [OrderValidatorChain](#4-4-ordervalidatorchain)
   - [OrderSchedulingHandler](#4-5-orderschedulinghandler)
   - [OrderItemProcessor](#4-6-orderitemprocessor)
   - [AbstractOrderItemProcessor](#4-7-abstractorderitemprocessor)

---

## 1. 도메인 계층

---

### 1-1. ProductOrder

#### 클래스 개요

| 항목 | 내용 |
|---|---|
| 클래스명 | `ProductOrder` |
| 패키지 | `...composite.domain` |
| 유형 | Aggregate Root Entity |
| 역할 | 주문 전체의 최상위 집합체. 공통 정보(주문 기본, 관계자)와 N개의 OrderSet을 포함하며, 모든 하위 항목의 생명주기를 관장한다. |
| 구현 인터페이스 | - |

#### 필드

| 필드명 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `id` | `String` | O | 주문 고유 식별자 |
| `tenantId` | `String` | O | 테넌트 구분자 |
| `customerId` | `String` | O | 명의고객 번호 |
| `orderType` | `OrderType` | O | 주문 유형 (NEW_SUBSCRIPTION / CHANGE / TERMINATION / SUSPENSION / RESUME / USAGE_PURCHASE) |
| `schedulingType` | `SchedulingType` | O | 처리 시점 유형 (IMMEDIATE / RESERVATION / RESERVATION_SALE) |
| `reservationDate` | `DateRange` | 조건부 | 예약 처리 가능 일자 범위. `schedulingType` = 예약·예약판매 시 필수 |
| `orderDate` | `LocalDateTime` | O | 주문 생성 일시 (생성 시 자동 설정) |
| `expiryDate` | `LocalDateTime` | - | 주문 삭제 예정일 |
| `completionDate` | `LocalDateTime` | - | 처리 완료 일시. `COMPLETED` 전이 시 자동 설정 |
| `state` | `OrderState` | O | 주문 상태. 생성 시 `DRAFT` 고정 |
| `orderRelationship` | `List<OrderRelationship>` | - | 연관 주문 관계 목록 |
| `relatedParty` | `List<RelatedParty>` | O | 주문 관계자 목록 (명의고객·대리인·연락처) |
| `orderSet` | `List<OrderSet>` | O | SET 블록 목록 (1개 이상) |
| `note` | `List<Note>` | - | 비고·처리 메모 (TMF622 Note: author·date·text) |

#### 메서드 목록

| 메서드명 | 반환 타입 | 접근자 | 설명 |
|---|---|---|---|
| `saveTemp` | `void` | public | DRAFT 상태에서 주문 내용 수정 및 임시저장 |
| `submit` | `void` | public | DRAFT → ACKNOWLEDGED 전이. 서명 완료, 이후 수정 불가 |
| `startProcess` | `void` | public | ACKNOWLEDGED → IN_PROGRESS 전이. 처리 모듈 위임 시작 |
| `cancel` | `void` | public | DRAFT / ACKNOWLEDGED → CANCELLED 전이 |
| `reject` | `void` | public | ACKNOWLEDGED → REJECTED 전이. validation 실패 판정 |
| `retryFailedItems` | `void` | public | FAILED → IN_PROGRESS 전이. 실패 item 재처리 |
| `registerItemResult` | `void` | public | 외부 처리결과 수신. item 결과 반영 후 주문 상태 자동 평가 |
| `registerCheckResult` | `void` | public | 외부 체크결과 수신. 실패 시 item FAILED 전이 및 상태 재평가 |
| `isExpired` | `boolean` | public | 현재 시각 기준 expiryDate 초과 여부 확인 |
| `evaluateAndUpdateState` | `void` | private | 전체 item 터미널 상태 확인 후 주문 상태 자동 전이 |
| `validateRequiredFields` | `void` | private | submit 전 필수값 검증 (customerId, orderSets, 변경 주문 단건 제약) |

#### 메서드 상세

##### saveTemp

| 항목 | 내용 |
|---|---|
| 시그니처 | `void saveTemp(String customerId, OrderType orderType, SchedulingType schedulingType, DateRange reservationDate, List<OrderSet> updatedSets, List<RelatedParty> updatedParties, List<OrderRelationship> updatedRelationships, List<Note> updatedNotes)` |
| 파라미터 | `customerId` — 변경할 명의고객 번호 (null 시 유지)<br>`orderType` — 변경할 주문 유형 (null 시 유지)<br>`schedulingType` — 변경할 처리 시점 유형 (null 시 유지)<br>`reservationDate` — 변경할 예약 일자 범위 (null 시 유지)<br>`updatedSets` — 교체할 OrderSet 목록 (null 시 유지)<br>`updatedParties` — 교체할 RelatedParty 목록 (null 시 유지)<br>`updatedRelationships` — 교체할 OrderRelationship 목록 (null 시 유지)<br>`updatedNotes` — 교체할 Note 목록 (null 시 유지) |
| 반환값 | void |
| 선행 조건 | `state == DRAFT` |
| 후행 조건 | null이 아닌 파라미터의 필드만 교체 완료. 상태 변화 없음 |
| 예외 | `IllegalStateException` — DRAFT 이외 상태에서 호출 시 |

##### submit

| 항목 | 내용 |
|---|---|
| 시그니처 | `void submit()` |
| 파라미터 | - |
| 반환값 | void |
| 선행 조건 | `state == DRAFT`. 필수값(customerId, orderSets, 변경 단건 제약) 검증 통과 |
| 후행 조건 | `state = ACKNOWLEDGED`. 모든 하위 `ProductOrderItem.acknowledge()` 호출 |
| 예외 | `IllegalStateException` — DRAFT 이외 상태에서 호출 시<br>`IllegalStateException` — 필수값 검증 실패 시 |

##### cancel

| 항목 | 내용 |
|---|---|
| 시그니처 | `void cancel()` |
| 파라미터 | - |
| 반환값 | void |
| 선행 조건 | `state == DRAFT` 또는 `state == ACKNOWLEDGED` |
| 후행 조건 | `state = CANCELLED`. 모든 하위 `ProductOrderItem.cancel()` 호출 |
| 예외 | `IllegalStateException` — IN_PROGRESS 이후 상태에서 호출 시 |

##### retryFailedItems

| 항목 | 내용 |
|---|---|
| 시그니처 | `void retryFailedItems()` |
| 파라미터 | - |
| 반환값 | void |
| 선행 조건 | `state == FAILED` |
| 후행 조건 | `state = IN_PROGRESS`. `state == FAILED`인 item에만 `retry()` 전파 → item `state = ACKNOWLEDGED` |
| 예외 | `IllegalStateException` — FAILED 이외 상태에서 호출 시 |

##### startProcess

| 항목 | 내용 |
|---|---|
| 시그니처 | `void startProcess()` |
| 파라미터 | - |
| 반환값 | void |
| 선행 조건 | `state == ACKNOWLEDGED` |
| 후행 조건 | `state = IN_PROGRESS`. 모든 하위 `ProductOrderItem.startProcess()` 호출 |
| 예외 | `IllegalStateException` — ACKNOWLEDGED 이외 상태에서 호출 시 |

##### reject

| 항목 | 내용 |
|---|---|
| 시그니처 | `void reject()` |
| 파라미터 | - |
| 반환값 | void |
| 선행 조건 | `state == ACKNOWLEDGED` |
| 후행 조건 | `state = REJECTED`. 처리 불가 확정 (터미널 상태) |
| 예외 | `IllegalStateException` — ACKNOWLEDGED 이외 상태에서 호출 시 |

##### registerItemResult

| 항목 | 내용 |
|---|---|
| 시그니처 | `void registerItemResult(String setId, String itemId, OrderItemState result, String resultCode)` |
| 파라미터 | `setId` — 대상 OrderSet ID<br>`itemId` — 대상 ProductOrderItem ID<br>`result` — COMPLETED 또는 FAILED<br>`resultCode` — 외부 처리 결과 코드 |
| 반환값 | void |
| 선행 조건 | `state == IN_PROGRESS`. 해당 setId·itemId 존재 |
| 후행 조건 | item 상태 반영 → `OrderSet.evaluateState()` → `evaluateAndUpdateState()` 순 실행. 전체 item 터미널 시 주문 상태 자동 전이 |
| 예외 | `IllegalArgumentException` — 존재하지 않는 setId 또는 itemId |

##### registerCheckResult

| 항목 | 내용 |
|---|---|
| 시그니처 | `void registerCheckResult(String setId, String itemId, boolean passed, String checkCode)` |
| 파라미터 | `setId` — 대상 OrderSet ID<br>`itemId` — 대상 ProductOrderItem ID<br>`passed` — 체크 통과 여부<br>`checkCode` — 외부 체크 결과 코드 |
| 반환값 | void |
| 선행 조건 | `state == ACKNOWLEDGED`. 해당 setId·itemId 존재 |
| 후행 조건 | `passed == true` → 상태 변화 없음<br>`passed == false` → `item.failCheck()` 호출 → `OrderSet.evaluateState()` → `evaluateAndUpdateState()` |
| 예외 | `IllegalArgumentException` — 존재하지 않는 setId 또는 itemId |

##### isExpired

| 항목 | 내용 |
|---|---|
| 시그니처 | `boolean isExpired()` |
| 파라미터 | - |
| 반환값 | `expiryDate`가 설정되어 있고 현재 시각이 이를 초과하면 `true`, 그 외 `false` |
| 선행 조건 | - |
| 후행 조건 | 상태 변화 없음 (조회 전용) |
| 예외 | - |

##### evaluateAndUpdateState (private)

| 항목 | 내용 |
|---|---|
| 시그니처 | `void evaluateAndUpdateState()` |
| 파라미터 | - |
| 반환값 | void |
| 선행 조건 | orderSet 컬렉션이 비어있지 않아야 함 |
| 후행 조건 | 터미널 미달 item 존재 → 상태 변화 없음 (IN_PROGRESS 유지)<br>하나라도 FAILED → `state = FAILED`<br>전체 COMPLETED → `state = COMPLETED`, `completionDate` 자동 설정 |
| 호출 주체 | `registerItemResult()` / `registerCheckResult()` 내부에서만 호출. 외부 직접 호출 금지 |
| 예외 | - |

##### validateRequiredFields (private)

| 항목 | 내용 |
|---|---|
| 시그니처 | `void validateRequiredFields()` |
| 파라미터 | - |
| 반환값 | void |
| 선행 조건 | - |
| 후행 조건 | 검증 통과 시 상태 변화 없음 |
| 호출 주체 | `submit()` 내부에서만 호출 |
| 예외 | `IllegalStateException` — `customerId` 누락 시 (NORDE0001)<br>`IllegalStateException` — `orderSet` 비어있을 시 (NORDE0002)<br>`IllegalStateException` — `orderType == CHANGE`이고 item이 2건 이상일 시 (NORDE0005) |

---

### 1-2. OrderSet

#### 클래스 개요

| 항목 | 내용 |
|---|---|
| 클래스명 | `OrderSet` |
| 패키지 | `...composite.domain` |
| 유형 | Entity |
| 역할 | 하나의 번들(SET) 단위 중간 집합체. ProductOrderItem 목록과 채널·결제·관계상품 정보를 SET 단위로 독립 관리한다. |
| 구현 인터페이스 | - |

#### 필드

| 필드명 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `setId` | `String` | O | SET 고유 식별자 |
| `productOrderItem` | `List<ProductOrderItem>` | O | 계약대상 상품 목록 (1개 이상) |
| `channel` | `Channel` | O | 요청 채널 및 서비스 적용 시점 |
| `orderPrice` | `OrderPrice` | - | 결제·환불 정보 |
| `relatedProductInfo` | `RelatedProductInfo` | - | 관계상품 정보 |

#### 메서드 목록

| 메서드명 | 반환 타입 | 접근자 | 설명 |
|---|---|---|---|
| `addItem` | `void` | public | ProductOrderItem을 컬렉션에 추가 |
| `getProductOrderItem` | `List<ProductOrderItem>` | public | 읽기 전용 item 목록 반환 |

#### 메서드 상세

##### addItem

| 항목 | 내용 |
|---|---|
| 시그니처 | `void addItem(ProductOrderItem item)` |
| 파라미터 | `item` — 추가할 ProductOrderItem |
| 반환값 | void |
| 선행 조건 | `item` != null |
| 후행 조건 | productOrderItem 컬렉션에 item 추가 |
| 예외 | - |

##### getProductOrderItem

| 항목 | 내용 |
|---|---|
| 시그니처 | `List<ProductOrderItem> getProductOrderItem()` |
| 파라미터 | - |
| 반환값 | 읽기 전용(`Collections.unmodifiableList`) ProductOrderItem 목록 |
| 선행 조건 | - |
| 후행 조건 | 상태 변화 없음 (조회 전용). 반환된 리스트에 직접 추가/삭제 불가 |
| 예외 | - |

---

### 1-3. ProductOrderItem

#### 클래스 개요

| 항목 | 내용 |
|---|---|
| 클래스명 | `ProductOrderItem` |
| 패키지 | `...composite.domain` |
| 유형 | Entity |
| 역할 | OrderSet 내 개별 계약대상 상품 단위. 상품별 상태 전이와 처리 결과·이력을 관리한다. |
| 구현 인터페이스 | - |

#### 필드

| 필드명 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `id` | `String` | O | 주문상품 고유 식별자 |
| `setId` | `String` | O | 소속 OrderSet ID |
| `productType` | `ProductType` | O | 상품 유형 (MOBILE / WIRE / DEVICE / TECH / ALLIANCE) |
| `contractChangeCode` | `ContractChangeCode` | O | 계약변경코드 — 업무유형 상세 구분 및 처리 우선순위 기준 |
| `contractId` | `String` | 조건부 | 기계약 번호. 변경·해지 시 필수 |
| `productOffering` | `ProductOfferingRef` | O | 주문 대상 상품 참조 (상품 ID·상품명) |
| `state` | `OrderItemState` | O | 처리 상태. 생성 시 `DRAFT` 고정 |
| `validationResult` | `ValidationResult` | - | 외부 체크 결과 코드·메시지 |
| `characteristic` | `List<Characteristic>` | 조건부 | 상품유형별 상세 속성 키-값 목록 |
| `itemRelationship` | `List<ProductOrderItemRelationship>` | - | 상품 간 관계 목록 |
| `numberResource` | `List<NumberResourceRef>` | 조건부 | 번호자원 참조. 이동전화·유선상품 시 존재 |
| `place` | `List<Place>` | 조건부 | 배송/설치 주소. 기기·유선상품 시 존재 |
| `processingHistory` | `List<OrderItemProcessingHistory>` | - | 처리 단계별 이력 |
| `billingAccount` | `BillingAccount` | 조건부 | 청구/납부 계정. 후불 상품 시 존재 |
| `oneTimePayment` | `OneTimePayment` | 조건부 | 일회성 수납. 즉납 수납 시 존재 |
| `deviceRef` | `DeviceRef` | 조건부 | 단말 참조. 기기상품·이동전화(단말 포함) 시 존재 |

#### 메서드 목록

| 메서드명 | 반환 타입 | 접근자 | 설명 |
|---|---|---|---|
| `acknowledge` | `void` | public | DRAFT → ACKNOWLEDGED 전이. `ProductOrder.submit()` 전파 시 호출 |
| `startProcess` | `void` | public | ACKNOWLEDGED → IN_PROGRESS 전이. 처리 모듈 위임 시 호출 |
| `complete` | `void` | public | IN_PROGRESS → COMPLETED 전이 |
| `fail` | `void` | public | IN_PROGRESS → FAILED 전이 |
| `failCheck` | `void` | public | ACKNOWLEDGED → FAILED 전이. 외부 체크 실패 확정 시 호출 |
| `cancel` | `void` | public | DRAFT / ACKNOWLEDGED → CANCELLED 전이. `ProductOrder.cancel()` 전파 시 호출 |
| `retry` | `void` | public | FAILED → ACKNOWLEDGED 전이. `ProductOrder.retryFailedItems()` 전파 시 호출 |
| `applyResult` | `void` | public | `registerItemResult()` 위임. result에 따라 complete() 또는 fail() 호출 |
| `addHistory` | `void` | public | 처리 이력 추가 |
| `isTerminal` | `boolean` | public | 현재 state가 터미널 상태(COMPLETED·FAILED·CANCELLED)인지 반환 |

#### 메서드 상세

##### acknowledge

| 항목 | 내용 |
|---|---|
| 시그니처 | `void acknowledge()` |
| 파라미터 | - |
| 반환값 | void |
| 선행 조건 | `state == DRAFT` |
| 후행 조건 | `state = ACKNOWLEDGED` |
| 예외 | `IllegalStateException` — DRAFT 이외 상태에서 호출 시 |

##### startProcess

| 항목 | 내용 |
|---|---|
| 시그니처 | `void startProcess()` |
| 파라미터 | - |
| 반환값 | void |
| 선행 조건 | `state == ACKNOWLEDGED` |
| 후행 조건 | `state = IN_PROGRESS` |
| 예외 | `IllegalStateException` — ACKNOWLEDGED 이외 상태에서 호출 시 |

##### complete

| 항목 | 내용 |
|---|---|
| 시그니처 | `void complete()` |
| 파라미터 | - |
| 반환값 | void |
| 선행 조건 | `state == IN_PROGRESS` |
| 후행 조건 | `state = COMPLETED` |
| 호출 주체 | `applyResult()` 내부에서만 호출 |
| 예외 | `IllegalStateException` — IN_PROGRESS 이외 상태에서 호출 시 |

##### fail

| 항목 | 내용 |
|---|---|
| 시그니처 | `void fail()` |
| 파라미터 | - |
| 반환값 | void |
| 선행 조건 | `state == IN_PROGRESS` |
| 후행 조건 | `state = FAILED` |
| 호출 주체 | `applyResult()` 내부에서만 호출 |
| 예외 | `IllegalStateException` — IN_PROGRESS 이외 상태에서 호출 시 |

##### failCheck

| 항목 | 내용 |
|---|---|
| 시그니처 | `void failCheck()` |
| 파라미터 | - |
| 반환값 | void |
| 선행 조건 | `state == ACKNOWLEDGED` |
| 후행 조건 | `state = FAILED`. 체크 단계에서의 외부 체크 실패 확정 |
| 호출 주체 | `ProductOrder.registerCheckResult()` 내부에서만 호출 |
| 예외 | `IllegalStateException` — ACKNOWLEDGED 이외 상태에서 호출 시 |

##### cancel

| 항목 | 내용 |
|---|---|
| 시그니처 | `void cancel()` |
| 파라미터 | - |
| 반환값 | void |
| 선행 조건 | `state == DRAFT` 또는 `state == ACKNOWLEDGED` |
| 후행 조건 | `state = CANCELLED` |
| 호출 주체 | `ProductOrder.cancel()` 전파 시 호출 |
| 예외 | `IllegalStateException` — COMPLETED 또는 CANCELLED 상태에서 호출 시 |

##### applyResult

| 항목 | 내용 |
|---|---|
| 시그니처 | `void applyResult(OrderItemState result, String resultCode)` |
| 파라미터 | `result` — COMPLETED 또는 FAILED<br>`resultCode` — 외부 처리 결과 코드 |
| 반환값 | void |
| 선행 조건 | `state == IN_PROGRESS` |
| 후행 조건 | result == COMPLETED → `complete()` 호출<br>result == FAILED → `fail()` 호출 |
| 예외 | `IllegalArgumentException` — COMPLETED·FAILED 이외 result 전달 시<br>`IllegalStateException` — IN_PROGRESS 이외 상태에서 호출 시 |

##### retry

| 항목 | 내용 |
|---|---|
| 시그니처 | `void retry()` |
| 파라미터 | - |
| 반환값 | void |
| 선행 조건 | `state == FAILED` |
| 후행 조건 | `state = ACKNOWLEDGED` |
| 호출 주체 | `ProductOrder.retryFailedItems()` 내부에서만 호출. 외부 직접 호출 금지 |
| 예외 | `IllegalStateException` — FAILED 이외 상태에서 호출 시 |

##### addHistory

| 항목 | 내용 |
|---|---|
| 시그니처 | `void addHistory(OrderItemProcessingHistory history)` |
| 파라미터 | `history` — 추가할 처리 이력 (orderItemId·processedAt·processingStep·state·resultCode) |
| 반환값 | void |
| 선행 조건 | `history` != null |
| 후행 조건 | processingHistory 컬렉션에 이력 추가 |
| 예외 | - |

##### isTerminal

| 항목 | 내용 |
|---|---|
| 시그니처 | `boolean isTerminal()` |
| 파라미터 | - |
| 반환값 | `state`가 COMPLETED·FAILED·CANCELLED 중 하나이면 `true`, 그 외 `false` |
| 선행 조건 | - |
| 후행 조건 | 상태 변화 없음 (조회 전용) |
| 예외 | - |

---

## 2. 서비스 계층 (인터페이스)

---

### 2-1. ProductOrderCommandService

#### 클래스 개요

| 항목 | 내용 |
|---|---|
| 클래스명 | `ProductOrderCommandService` |
| 패키지 | `...composite.contract` |
| 유형 | Service Interface (Command) |
| 역할 | 주문 생성·수정·상태 전이·결과 수신 등 쓰기 연산 계약 정의. 타 모듈은 이 인터페이스만 의존한다. |
| 구현 클래스 | `ProductOrderCommandServiceImpl` |

#### 메서드 목록

| 메서드명 | 반환 타입 | 기능요구사항ID | 설명 |
|---|---|---|---|
| `createOrder` | `ProductOrder` | H001-0001 | 주문 생성 (DRAFT 상태) |
| `addOrderSet` | `ProductOrder` | H001-0001 | 기존 주문에 OrderSet 추가 |
| `addOrderItem` | `ProductOrder` | H001-0002 | OrderSet에 주문상품 추가 |
| `modifyOrder` | `ProductOrder` | H002-0001 | DRAFT 상태 주문 전체 항목 수정 (임시저장) |
| `modifyOrderSet` | `ProductOrder` | H002-0001 | OrderSet 수정 (채널/결제/관계상품) |
| `modifyOrderItem` | `ProductOrder` | H002-0002 | 주문상품 수정 (임시저장) |
| `deleteOrder` | `void` | H008-0001 | DRAFT 상태 주문 물리 삭제 |
| `submitOrder` | `ProductOrder` | H003-0001 | 주문 접수 (DRAFT → ACKNOWLEDGED) |
| `processOrder` | `ProductOrder` | H003-0002 | 처리 시작 (ACKNOWLEDGED → IN_PROGRESS → 오케스트레이션) |
| `cancelOrder` | `ProductOrder` | H007-0001 | 주문 취소 (DRAFT / ACKNOWLEDGED → CANCELLED) |
| `retryFailedItems` | `ProductOrder` | H006-0001 | 실패 item 재처리 요청 (FAILED → IN_PROGRESS) |
| `reportCheckResult` | `ProductOrder` | H009-0001 | 외부 비동기 체크결과 수신 |
| `registerItemResult` | `ProductOrder` | H004 / H005 | 외부 비동기 처리결과 수신 및 등록 |
| `saveProcessingHistory` | `void` | H010-0001 | 주문상품 처리내역 저장 |

#### 메서드 상세

##### createOrder

| 항목 | 내용 |
|---|---|
| 시그니처 | `ProductOrder createOrder(CreateOrderCommand command)` |
| 파라미터 | `command` — 주문 생성 커맨드 (id·tenantId·customerId·orderType·schedulingType·reservationDate·expiryDate·orderSets·relatedParties) |
| 반환값 | 생성된 `ProductOrder` (state = DRAFT) |
| 선행 조건 | CreateOrderValidatorChain 검증 통과 (필수 필드·예약일자) |
| 예외 | `BusinessException` — 검증 실패 시 |

##### addOrderSet

| 항목 | 내용 |
|---|---|
| 시그니처 | `ProductOrder addOrderSet(String orderId, OrderSet orderSet)` |
| 파라미터 | `orderId` — 대상 주문 ID<br>`orderSet` — 추가할 OrderSet |
| 반환값 | 추가 후 `ProductOrder` |
| 선행 조건 | 주문 존재. `state == DRAFT` |
| 후행 조건 | 주문의 orderSet 컬렉션에 추가. 상태 변화 없음 |
| 예외 | `IllegalArgumentException` — 주문 미존재 시 (NORDE0008)<br>`IllegalStateException` — DRAFT 이외 상태 (NORDE0006) |

##### addOrderItem

| 항목 | 내용 |
|---|---|
| 시그니처 | `ProductOrder addOrderItem(String orderId, String setId, ProductOrderItem item)` |
| 파라미터 | `orderId` — 대상 주문 ID<br>`setId` — 대상 OrderSet ID<br>`item` — 추가할 ProductOrderItem |
| 반환값 | 추가 후 `ProductOrder` |
| 선행 조건 | 주문·OrderSet 존재. `state == DRAFT`. `orderType == CHANGE` 시 해당 SET의 item이 0건이어야 함 |
| 후행 조건 | OrderSet의 productOrderItem 컬렉션에 추가. 상태 변화 없음 |
| 예외 | `IllegalArgumentException` — 주문·SET 미존재 시<br>`IllegalStateException` — DRAFT 이외 상태 / `CHANGE` 단건 제약 위반 (NORDE0002) |

##### modifyOrder

| 항목 | 내용 |
|---|---|
| 시그니처 | `ProductOrder modifyOrder(String orderId, UpdateOrderCommand command)` |
| 파라미터 | `orderId` — 수정 대상 주문 ID<br>`command` — 수정 커맨드 (customerId · orderType · schedulingType · reservationDate · relatedParties · orderRelationships · orderSets · notes). null 필드는 변경하지 않음 |
| 반환값 | 수정 후 `ProductOrder` |
| 선행 조건 | 주문 존재. `state == DRAFT` |
| 후행 조건 | command 내 null이 아닌 필드만 교체. 상태 변화 없음 |
| 예외 | `IllegalArgumentException` — 주문 미존재 시 (NORDE0008)<br>`IllegalStateException` — DRAFT 이외 상태에서 호출 시 |

##### modifyOrderSet

| 항목 | 내용 |
|---|---|
| 시그니처 | `ProductOrder modifyOrderSet(String orderId, String setId, UpdateOrderCommand command)` |
| 파라미터 | `orderId` — 대상 주문 ID<br>`setId` — 수정 대상 OrderSet ID<br>`command` — 채널·결제·관계상품 수정 커맨드 |
| 반환값 | 수정 후 `ProductOrder` |
| 선행 조건 | 주문·OrderSet 존재. `state == DRAFT` |
| 후행 조건 | 해당 OrderSet의 channel·orderPrice·relatedProductInfo 갱신. 상태 변화 없음 |
| 예외 | `IllegalArgumentException` — 주문·SET 미존재 시<br>`IllegalStateException` — DRAFT 이외 상태 |

##### modifyOrderItem

| 항목 | 내용 |
|---|---|
| 시그니처 | `ProductOrder modifyOrderItem(String orderId, String setId, String itemId, UpdateOrderCommand command)` |
| 파라미터 | `orderId` — 대상 주문 ID<br>`setId` — 대상 SET ID<br>`itemId` — 수정 대상 item ID<br>`command` — 상품 수정 커맨드 |
| 반환값 | 수정 후 `ProductOrder` |
| 선행 조건 | 주문·SET·item 존재. `state == DRAFT` |
| 후행 조건 | 해당 item의 수정 가능 필드 갱신. 상태 변화 없음 |
| 예외 | `IllegalArgumentException` — 주문·SET·item 미존재 시<br>`IllegalStateException` — DRAFT 이외 상태 |

##### deleteOrder

| 항목 | 내용 |
|---|---|
| 시그니처 | `void deleteOrder(String orderId)` |
| 파라미터 | `orderId` — 삭제 대상 주문 ID |
| 반환값 | void |
| 선행 조건 | 주문 존재. `state == DRAFT` |
| 후행 조건 | 저장소에서 주문 레코드 물리 제거 |
| 예외 | `IllegalArgumentException` — 주문 미존재 시 (NORDE0008)<br>`IllegalStateException` — DRAFT 이외 상태에서 호출 시 (NORDE0014) |

##### submitOrder

| 항목 | 내용 |
|---|---|
| 시그니처 | `ProductOrder submitOrder(String orderId)` |
| 파라미터 | `orderId` — 처리 요청 대상 주문 ID |
| 반환값 | 상태 전이 후 `ProductOrder` (state = ACKNOWLEDGED) |
| 선행 조건 | 주문 존재. OrderValidatorChain 검증 통과 (중복·자격·정책) |
| 후행 조건 | `state = ACKNOWLEDGED`. 처리 대기 상태로 전환. 오케스트레이션 미실행 |
| 예외 | `IllegalArgumentException` — 주문 미존재 시<br>`IllegalStateException` — DRAFT 이외 상태에서 호출 시<br>`BusinessException` — 비즈니스 정책 검증 실패 시 |

##### processOrder

| 항목 | 내용 |
|---|---|
| 시그니처 | `ProductOrder processOrder(String orderId)` |
| 파라미터 | `orderId` — 처리 시작 대상 주문 ID |
| 반환값 | 상태 전이 후 `ProductOrder` (state = IN_PROGRESS) |
| 선행 조건 | 주문 존재. `state == ACKNOWLEDGED` |
| 후행 조건 | `state = IN_PROGRESS` → `ProductOrderOrchestrationService.process()` 비동기 실행 |
| 예외 | `IllegalArgumentException` — 주문 미존재 시 (NORDE0008)<br>`IllegalStateException` — ACKNOWLEDGED 이외 상태에서 호출 시 (NORDE0015) |

##### cancelOrder

| 항목 | 내용 |
|---|---|
| 시그니처 | `ProductOrder cancelOrder(String orderId)` |
| 파라미터 | `orderId` — 취소 대상 주문 ID |
| 반환값 | 상태 전이 후 `ProductOrder` |
| 선행 조건 | 주문 존재. `state == DRAFT` 또는 `state == ACKNOWLEDGED` |
| 후행 조건 | `state = CANCELLED`. 모든 하위 item `state = CANCELLED` |
| 예외 | `IllegalArgumentException` — 주문 미존재 시 (NORDE0008)<br>`IllegalStateException` — IN_PROGRESS 이후 상태에서 호출 시 (NORDE0007) |

##### retryFailedItems

| 항목 | 내용 |
|---|---|
| 시그니처 | `ProductOrder retryFailedItems(String orderId)` |
| 파라미터 | `orderId` — 재처리 대상 주문 ID |
| 반환값 | 상태 전이 후 `ProductOrder` |
| 선행 조건 | 주문 존재. `state == FAILED` |
| 후행 조건 | FAILED 상태 item `state = ACKNOWLEDGED` → 주문 `state = IN_PROGRESS` → `ProductOrderOrchestrationService.process()` 비동기 실행 |
| 예외 | `IllegalArgumentException` — 주문 미존재 시 (NORDE0008)<br>`IllegalStateException` — FAILED 이외 상태에서 호출 시 (NORDE0012) |

##### reportCheckResult

| 항목 | 내용 |
|---|---|
| 시그니처 | `ProductOrder reportCheckResult(String orderId, CheckResultCallbackCommand command)` |
| 파라미터 | `orderId` — 주문 ID<br>`command` — 체크결과 커맨드 (setId·itemId·passed·checkCode) |
| 반환값 | 상태 반영 후 `ProductOrder` |
| 선행 조건 | 주문 존재. `state == ACKNOWLEDGED` |
| 후행 조건 | `passed == true` → 상태 변화 없음<br>`passed == false` → 해당 item `state = FAILED` → 주문 상태 자동 평가 |
| 예외 | `IllegalArgumentException` — 주문·item 미존재 시 |

##### registerItemResult

| 항목 | 내용 |
|---|---|
| 시그니처 | `ProductOrder registerItemResult(String orderId, ItemResultCallbackCommand command)` |
| 파라미터 | `orderId` — 주문 ID<br>`command` — 처리결과 커맨드 (setId·itemId·result·resultCode) |
| 반환값 | 상태 반영 후 `ProductOrder` |
| 선행 조건 | 주문 존재. `state == IN_PROGRESS` |
| 후행 조건 | item 상태 반영 → 주문 상태 자동 평가 |
| 예외 | `IllegalArgumentException` — 주문·item 미존재 시 |

##### saveProcessingHistory

| 항목 | 내용 |
|---|---|
| 시그니처 | `void saveProcessingHistory(String orderId, String itemId, OrderItemProcessingHistory history)` |
| 파라미터 | `orderId` — 주문 ID<br>`itemId` — 주문상품 ID<br>`history` — 저장할 처리내역 (processingStep·state·resultCode) |
| 반환값 | void |
| 선행 조건 | 주문·item 존재 |
| 후행 조건 | 해당 item의 processingHistory 컬렉션에 이력 추가 |
| 예외 | `IllegalArgumentException` — 주문·item 미존재 시 |

---

### 2-2. ProductOrderQueryService

#### 클래스 개요

| 항목 | 내용 |
|---|---|
| 클래스명 | `ProductOrderQueryService` |
| 패키지 | `...composite.contract` |
| 유형 | Service Interface (Query) |
| 역할 | 주문 조회 연산 계약 정의. CQRS 원칙에 따라 Command와 분리. |
| 구현 클래스 | `ProductOrderQueryServiceImpl` |

#### 메서드 목록

| 메서드명 | 반환 타입 | 기능요구사항ID | 설명 |
|---|---|---|---|
| `findById` | `Optional<ProductOrder>` | - | 주문 ID로 단건 조회 |
| `search` | `List<ProductOrder>` | R001-0001 | 복합 조건 다건 조회 (POST /search 대응). null 필드는 조건 제외 |
| `getOrderItemList` | `List<ProductOrderItem>` | R002-0001 | 주문 내 전체 주문상품 목록 조회 |
| `getOrderItemDetail` | `Optional<ProductOrderItem>` | R003-0001 | 주문상품 단건 상세 조회 |
| `getProcessingHistory` | `List<OrderItemProcessingHistory>` | R004-0001 | 주문상품 처리내역 조회 |
| `getValidationResult` | `Optional<ValidationResult>` | R005-0001 | 주문상품 체크결과 조회 |

#### 메서드 상세

##### findById

| 항목 | 내용 |
|---|---|
| 시그니처 | `Optional<ProductOrder> findById(String orderId)` |
| 파라미터 | `orderId` — 조회 대상 주문 ID |
| 반환값 | 존재 시 `Optional<ProductOrder>`, 미존재 시 `Optional.empty()` |
| 예외 | - |

##### search

| 항목 | 내용 |
|---|---|
| 시그니처 | `List<ProductOrder> search(SearchOrderQuery query)` |
| 파라미터 | `query` — 복합 조건 쿼리 객체 (tenantId · customerId · state · orderType · schedulingType). null 필드는 해당 조건 무시 |
| 반환값 | 조건에 일치하는 주문 목록. 없으면 빈 리스트 |
| 선행 조건 | - |
| 후행 조건 | 상태 변화 없음 (조회 전용) |
| 예외 | - |

##### getOrderItemList

| 항목 | 내용 |
|---|---|
| 시그니처 | `List<ProductOrderItem> getOrderItemList(String orderId)` |
| 파라미터 | `orderId` — 조회 대상 주문 ID |
| 반환값 | 해당 주문의 모든 OrderSet에 걸쳐 flatten된 `ProductOrderItem` 목록. 없으면 빈 리스트 |
| 선행 조건 | 주문 존재 |
| 후행 조건 | 상태 변화 없음 (조회 전용) |
| 예외 | `IllegalArgumentException` — 주문 미존재 시 (NORDE0008) |

##### getOrderItemDetail

| 항목 | 내용 |
|---|---|
| 시그니처 | `Optional<ProductOrderItem> getOrderItemDetail(String orderId, String itemId)` |
| 파라미터 | `orderId` — 주문 ID<br>`itemId` — 조회 대상 주문상품 ID |
| 반환값 | 존재 시 `Optional<ProductOrderItem>`, 미존재 시 `Optional.empty()` |
| 선행 조건 | 주문 존재 |
| 후행 조건 | 상태 변화 없음 (조회 전용) |
| 예외 | `IllegalArgumentException` — 주문 미존재 시 (NORDE0008) |

##### getProcessingHistory

| 항목 | 내용 |
|---|---|
| 시그니처 | `List<OrderItemProcessingHistory> getProcessingHistory(String orderId, String itemId)` |
| 파라미터 | `orderId` — 주문 ID<br>`itemId` — 조회 대상 주문상품 ID |
| 반환값 | 해당 주문상품의 처리 이력 목록. item 미존재 시 빈 리스트 |
| 선행 조건 | 주문 존재 |
| 후행 조건 | 상태 변화 없음 (조회 전용) |
| 예외 | `IllegalArgumentException` — 주문 미존재 시 (NORDE0008) |

##### getValidationResult

| 항목 | 내용 |
|---|---|
| 시그니처 | `Optional<ValidationResult> getValidationResult(String orderId, String itemId)` |
| 파라미터 | `orderId` — 주문 ID<br>`itemId` — 조회 대상 주문상품 ID |
| 반환값 | 존재 시 `Optional<ValidationResult>`, 미존재 또는 체크결과 없을 시 `Optional.empty()` |
| 선행 조건 | 주문 존재 |
| 후행 조건 | 상태 변화 없음 (조회 전용) |
| 예외 | `IllegalArgumentException` — 주문 미존재 시 (NORDE0008) |

---

## 3. 도메인 서비스 계층

---

### 3-1. ProductOrderStateMachine

#### 클래스 개요

| 항목 | 내용 |
|---|---|
| 클래스명 | `ProductOrderStateMachine` |
| 패키지 | `...composite.domain.statemachine` |
| 유형 | Domain Service (State Machine) |
| 역할 | ProductOrder의 상태 전이를 State Pattern으로 조율. 현재 상태에 맞는 핸들러를 선택하여 전이를 실행한다. 허용되지 않는 전이는 `IllegalStateException`을 발생시킨다. |
| 의존 핸들러 | `DraftState` / `AcknowledgedState` / `InProgressState` / `CompletedState` / `FailedState` / `CancelledState` / `RejectedState` |

#### 메서드 목록

| 메서드명 | 반환 타입 | 접근자 | 설명 |
|---|---|---|---|
| `submit` | `void` | public | DRAFT → ACKNOWLEDGED 전이 요청 |
| `cancel` | `void` | public | DRAFT / ACKNOWLEDGED → CANCELLED 전이 요청 |
| `retryFailedItems` | `void` | public | FAILED → IN_PROGRESS 전이 요청 |

#### 메서드 상세

##### submit

| 항목 | 내용 |
|---|---|
| 시그니처 | `void submit(ProductOrder order)` |
| 파라미터 | `order` — 상태 전이 대상 ProductOrder |
| 반환값 | void |
| 처리 방식 | 현재 `order.state` 기준 핸들러 조회 → `handler.submit(order)` 위임 → 핸들러 내에서 `order.state` 변경 |
| 예외 | `IllegalStateException` — DRAFT 이외 상태에서 호출 시 |

##### cancel

| 항목 | 내용 |
|---|---|
| 시그니처 | `void cancel(ProductOrder order)` |
| 파라미터 | `order` — 상태 전이 대상 ProductOrder |
| 반환값 | void |
| 처리 방식 | 현재 `order.state` 기준 핸들러 조회 → `handler.cancel(order)` 위임 |
| 예외 | `IllegalStateException` — IN_PROGRESS 이후 상태에서 호출 시 |

##### retryFailedItems

| 항목 | 내용 |
|---|---|
| 시그니처 | `void retryFailedItems(ProductOrder order)` |
| 파라미터 | `order` — 상태 전이 대상 ProductOrder |
| 반환값 | void |
| 처리 방식 | 현재 `order.state` 기준 핸들러 조회 → `handler.retryFailedItems(order)` 위임 → FAILED 상태 item에만 `retry()` 전파 후 `order.state = IN_PROGRESS` |
| 예외 | `IllegalStateException` — FAILED 이외 상태에서 호출 시 |

---

### 3-2. OrderItemStateMachine

#### 클래스 개요

| 항목 | 내용 |
|---|---|
| 클래스명 | `OrderItemStateMachine` |
| 패키지 | `...composite.domain.statemachine` |
| 유형 | Domain Service (State Machine) |
| 역할 | ProductOrderItem의 상태 전이를 State Pattern으로 조율. `ProductOrderStateMachine`이 item에 이벤트를 전파할 때 사용한다. |
| 의존 핸들러 | `ItemDraftState` / `ItemAcknowledgedState` / `ItemInProgressState` / `ItemCompletedState` / `ItemFailedState` / `ItemCancelledState` |

#### 메서드 목록

| 메서드명 | 반환 타입 | 접근자 | 설명 |
|---|---|---|---|
| `acknowledge` | `void` | public | DRAFT → ACKNOWLEDGED 전이 요청 |
| `dispatch` | `void` | public | ACKNOWLEDGED → IN_PROGRESS 전이 요청 |
| `applyResult` | `void` | public | IN_PROGRESS → COMPLETED / FAILED 전이 요청 |
| `cancel` | `void` | public | DRAFT / ACKNOWLEDGED → CANCELLED 전이 요청 |
| `retry` | `void` | public | FAILED → ACKNOWLEDGED 전이 요청 |

#### 메서드 상세

##### acknowledge

| 항목 | 내용 |
|---|---|
| 시그니처 | `void acknowledge(ProductOrderItem item)` |
| 파라미터 | `item` — 상태 전이 대상 ProductOrderItem |
| 반환값 | void |
| 처리 방식 | 현재 `item.state` 기준 핸들러 조회 → `handler.acknowledge(item)` 위임 |
| 예외 | `IllegalStateException` — DRAFT 이외 상태에서 호출 시 |

##### dispatch

| 항목 | 내용 |
|---|---|
| 시그니처 | `void dispatch(ProductOrderItem item)` |
| 파라미터 | `item` — 상태 전이 대상 ProductOrderItem |
| 반환값 | void |
| 처리 방식 | 현재 `item.state` 기준 핸들러 조회 → `handler.dispatch(item)` 위임 |
| 예외 | `IllegalStateException` — ACKNOWLEDGED 이외 상태에서 호출 시 |

##### applyResult

| 항목 | 내용 |
|---|---|
| 시그니처 | `void applyResult(ProductOrderItem item, OrderItemState result, String resultCode)` |
| 파라미터 | `item` — 상태 전이 대상 ProductOrderItem<br>`result` — COMPLETED 또는 FAILED<br>`resultCode` — 외부 처리 결과 코드 |
| 반환값 | void |
| 선행 조건 | `item.state == IN_PROGRESS` |
| 후행 조건 | result에 따라 `item.state = COMPLETED` 또는 `item.state = FAILED` |
| 예외 | `IllegalStateException` — IN_PROGRESS 이외 상태에서 호출 시<br>`IllegalArgumentException` — COMPLETED·FAILED 이외 result 전달 시 |

##### cancel

| 항목 | 내용 |
|---|---|
| 시그니처 | `void cancel(ProductOrderItem item)` |
| 파라미터 | `item` — 상태 전이 대상 ProductOrderItem |
| 반환값 | void |
| 처리 방식 | 현재 `item.state` 기준 핸들러 조회 → `handler.cancel(item)` 위임 |
| 예외 | `IllegalStateException` — COMPLETED 또는 CANCELLED 상태에서 호출 시 |

##### retry

| 항목 | 내용 |
|---|---|
| 시그니처 | `void retry(ProductOrderItem item)` |
| 파라미터 | `item` — 상태 전이 대상 ProductOrderItem |
| 반환값 | void |
| 처리 방식 | 현재 `item.state` 기준 핸들러 조회 → `handler.retry(item)` 위임 |
| 예외 | `IllegalStateException` — FAILED 이외 상태에서 호출 시 |

---

## 4. Application Layer — Validation / Scheduling / Processor

---

### 4-1. CreateOrderValidator

#### 클래스 개요

| 항목 | 내용 |
|---|---|
| 클래스명 | `CreateOrderValidator` |
| 패키지 | `...composite.application.validation` |
| 유형 | Interface |
| 역할 | 주문 생성 시점 입력값 검증 계약. 도메인 객체 생성 전 `CreateOrderCommand` 기준으로 실행되며, `CreateOrderValidatorChain`이 `order()` 오름차순으로 순차 호출한다. |
| 구현 클래스 | `RequiredFieldValidator` / `ReservationDateValidator` |

#### 메서드 목록

| 메서드명 | 반환 타입 | 접근자 | 설명 |
|---|---|---|---|
| `order` | `int` | public | 검증 실행 순서. 낮을수록 먼저 실행 |
| `validate` | `void` | public | 검증 수행. 실패 시 예외 발생 |

#### 메서드 상세

##### order

| 항목 | 내용 |
|---|---|
| 시그니처 | `int order()` |
| 반환값 | 검증 순서 정수. `CreateOrderValidatorChain`이 오름차순 정렬에 사용 |
| 예외 | - |

##### validate

| 항목 | 내용 |
|---|---|
| 시그니처 | `void validate(CreateOrderCommand command)` |
| 파라미터 | `command` — 주문 생성 커맨드 |
| 반환값 | void |
| 후행 조건 | 검증 통과 시 정상 반환. 실패 시 즉시 예외 발생 (fail-fast) |
| 예외 | `IllegalArgumentException` — 입력값 검증 실패 시 |

---

### 4-2. OrderValidator

#### 클래스 개요

| 항목 | 내용 |
|---|---|
| 클래스명 | `OrderValidator` |
| 패키지 | `...composite.application.validation` |
| 유형 | Interface |
| 역할 | 도메인 객체(`ProductOrder`) 기준 비즈니스 정책 검증 계약. `OrderValidatorChain`이 `order()` 오름차순으로 순차 호출한다. |
| 구현 클래스 | `DuplicateOrderValidator`(1) / `CustomerQualificationValidator`(2) / `ProductPolicyValidator`(3) / `ChangeOrderSingleItemValidator`(4) / `ReservationRevalidator`(4) |

#### 메서드 목록

| 메서드명 | 반환 타입 | 접근자 | 설명 |
|---|---|---|---|
| `order` | `int` | public | 검증 실행 순서. 낮을수록 먼저 실행 |
| `validate` | `void` | public | 검증 수행. 실패 시 예외 발생 |

#### 메서드 상세

##### order

| 항목 | 내용 |
|---|---|
| 시그니처 | `int order()` |
| 반환값 | 검증 순서 정수. `OrderValidatorChain`이 오름차순 정렬에 사용 |
| 예외 | - |

##### validate

| 항목 | 내용 |
|---|---|
| 시그니처 | `void validate(ProductOrder order)` |
| 파라미터 | `order` — 검증 대상 주문 |
| 반환값 | void |
| 후행 조건 | 검증 통과 시 정상 반환. 실패 시 즉시 예외 발생 (fail-fast) |
| 예외 | `IllegalStateException` — 비즈니스 정책 검증 실패 시 |

---

### 4-3. CreateOrderValidatorChain

#### 클래스 개요

| 항목 | 내용 |
|---|---|
| 클래스명 | `CreateOrderValidatorChain` |
| 패키지 | `...composite.application.validation` |
| 유형 | Class (`@Component`) |
| 역할 | `CreateOrderValidator` 목록을 `order()` 오름차순으로 정렬하여 순차 실행 (fail-fast). 주문 생성 시 `ProductOrderCommandServiceImpl`에서 호출한다. |
| 패턴 | Chain of Responsibility |

#### 메서드 목록

| 메서드명 | 반환 타입 | 접근자 | 설명 |
|---|---|---|---|
| `validate` | `void` | public | 등록된 모든 `CreateOrderValidator`를 순서대로 실행 |

#### 메서드 상세

##### validate

| 항목 | 내용 |
|---|---|
| 시그니처 | `void validate(CreateOrderCommand command)` |
| 파라미터 | `command` — 주문 생성 커맨드 |
| 반환값 | void |
| 선행 조건 | validators 목록이 생성자에서 `order()` 오름차순으로 정렬되어 있음 |
| 후행 조건 | 모든 검증 통과 시 정상 반환. 첫 번째 실패 시점에서 즉시 예외 전파 |
| 예외 | 각 구현체가 발생시키는 예외를 그대로 전파 |

---

### 4-4. OrderValidatorChain

#### 클래스 개요

| 항목 | 내용 |
|---|---|
| 클래스명 | `OrderValidatorChain` |
| 패키지 | `...composite.application.validation` |
| 유형 | Class |
| 역할 | `OrderValidator` 목록을 `order()` 오름차순으로 정렬하여 순차 실행 (fail-fast). `submitOrder` 시 비즈니스 검증용(`validatorChain`)과 예약 재검증용(`revalidatorChain`) 두 인스턴스로 `AppConfig`에서 구성된다. |
| 패턴 | Chain of Responsibility |

#### 메서드 목록

| 메서드명 | 반환 타입 | 접근자 | 설명 |
|---|---|---|---|
| `validate` | `void` | public | 등록된 모든 `OrderValidator`를 순서대로 실행 |

#### 메서드 상세

##### validate

| 항목 | 내용 |
|---|---|
| 시그니처 | `void validate(ProductOrder order)` |
| 파라미터 | `order` — 검증 대상 주문 |
| 반환값 | void |
| 선행 조건 | validators 목록이 생성자에서 `order()` 오름차순으로 정렬되어 있음 |
| 후행 조건 | 모든 검증 통과 시 정상 반환. 첫 번째 실패 시점에서 즉시 예외 전파 |
| 예외 | 각 구현체가 발생시키는 예외를 그대로 전파 |

---

### 4-5. OrderSchedulingHandler

#### 클래스 개요

| 항목 | 내용 |
|---|---|
| 클래스명 | `OrderSchedulingHandler` |
| 패키지 | `...composite.application.scheduling` |
| 유형 | Abstract Class |
| 역할 | 처리 시점 유형별 주문 처리 골격 정의. `execute()`가 고정 흐름을 제공하고, 하위 클래스가 `schedulingType()` / `canExecuteNow()` / `dispatchItems()`를 구체화한다. |
| 패턴 | Template Method |
| 구현 클래스 | `ImmediateOrderHandler` / `ReservationOrderHandler` / `ReservationSaleOrderHandler` |

#### 메서드 목록

| 메서드명 | 반환 타입 | 접근자 | 설명 |
|---|---|---|---|
| `schedulingType` | `SchedulingType` | public abstract | 이 핸들러가 처리할 SchedulingType 반환 |
| `canExecuteNow` | `boolean` | public abstract | 처리 가능 여부 최종 판단 (날짜 도래 여부 등) |
| `validateAtExecution` | `void` | protected | 실행 시점 비즈니스 재검증. 기본 구현은 skip (즉시 주문용) |
| `dispatchItems` | `void` | protected abstract | item 처리를 Processor로 위임 |
| `notifyResult` | `void` | protected | 처리 결과 고객 알림. 기본 구현은 stub |
| `execute` | `void` | public final | 처리 전체 골격 — 외부 진입점 |

#### 메서드 상세

##### execute (final)

| 항목 | 내용 |
|---|---|
| 시그니처 | `void execute(ProductOrder order)` |
| 파라미터 | `order` — 처리 대상 주문 |
| 반환값 | void |
| 처리 흐름 | 1. `validateAtExecution(order)`<br>2. `canExecuteNow(order)` → false이면 SKIP 로그 후 종료<br>3. `order.startProcess()` (ACKNOWLEDGED → IN_PROGRESS)<br>4. `dispatchItems(order)`<br>5. `notifyResult(order)` |
| 예외 | `validateAtExecution()` 또는 `dispatchItems()` 내부에서 발생하는 예외를 그대로 전파 |

##### schedulingType (abstract)

| 항목 | 내용 |
|---|---|
| 시그니처 | `SchedulingType schedulingType()` |
| 반환값 | 이 핸들러가 처리할 `SchedulingType` |
| 구현 예시 | `ImmediateOrderHandler` → `IMMEDIATE`, `ReservationOrderHandler` → `RESERVATION` |

##### canExecuteNow (abstract)

| 항목 | 내용 |
|---|---|
| 시그니처 | `boolean canExecuteNow(ProductOrder order)` |
| 파라미터 | `order` — 처리 가능 여부 판단 대상 주문 |
| 반환값 | 처리 가능하면 `true`, 날짜 미도래 등 불가하면 `false` |
| 구현 예시 | `ImmediateOrderHandler` → 항상 `true`<br>`ReservationOrderHandler` → `reservationDate.isAvailable(now)` |

##### validateAtExecution (protected)

| 항목 | 내용 |
|---|---|
| 시그니처 | `void validateAtExecution(ProductOrder order)` |
| 파라미터 | `order` — 재검증 대상 주문 |
| 반환값 | void |
| 기본 구현 | no-op (즉시 주문은 접수 시 이미 검증 완료) |
| 오버라이드 | `ReservationOrderHandler` / `ReservationSaleOrderHandler` — `revalidatorChain.validate(order)` 호출 |

##### dispatchItems (abstract)

| 항목 | 내용 |
|---|---|
| 시그니처 | `void dispatchItems(ProductOrder order)` |
| 파라미터 | `order` — item 처리 위임 대상 주문 |
| 반환값 | void |
| 구현 예시 | 모든 구현체 → `dispatcher.dispatch(order)` 위임 |

---

### 4-6. OrderItemProcessor

#### 클래스 개요

| 항목 | 내용 |
|---|---|
| 클래스명 | `OrderItemProcessor` |
| 패키지 | `...composite.application.processor` |
| 유형 | Interface |
| 역할 | 상품유형 × 주문유형 조합별 처리 전략 계약. `OrderItemDispatcher`가 `supports()` 기준으로 첫 번째 매칭 구현체를 선택하여 실행한다. |
| 패턴 | Strategy |
| 구현 클래스 | `AbstractOrderItemProcessor` (→ `MobileNewSubscriptionProcessor` / `MobileTerminationProcessor` / `WireNewSubscriptionProcessor` / `DefaultOrderItemProcessor`) |

#### 메서드 목록

| 메서드명 | 반환 타입 | 접근자 | 설명 |
|---|---|---|---|
| `supports` | `boolean` | public | 이 Processor가 처리 가능한 조합인지 판단 |
| `process` | `void` | public | 실제 처리 수행 |

#### 메서드 상세

##### supports

| 항목 | 내용 |
|---|---|
| 시그니처 | `boolean supports(ProductType productType, OrderType orderType)` |
| 파라미터 | `productType` — 상품 유형<br>`orderType` — 주문 유형 |
| 반환값 | 처리 가능한 조합이면 `true` |
| 구현 예시 | `MobileNewSubscriptionProcessor` → `MOBILE + NEW_SUBSCRIPTION`<br>`DefaultOrderItemProcessor` → 항상 `true` (fallback) |

##### process

| 항목 | 내용 |
|---|---|
| 시그니처 | `void process(ProductOrderItem item, ProductOrder order)` |
| 파라미터 | `item` — 처리 대상 주문상품<br>`order` — 소속 주문 |
| 반환값 | void |
| 후행 조건 | item 상태 반영 및 처리 이력 기록 |

---

### 4-7. AbstractOrderItemProcessor

#### 클래스 개요

| 항목 | 내용 |
|---|---|
| 클래스명 | `AbstractOrderItemProcessor` |
| 패키지 | `...composite.application.processor` |
| 유형 | Abstract Class |
| 역할 | `OrderItemProcessor` 공통 전처리·후처리 골격 제공. 하위 클래스는 `doProcess()`만 구현하면 이력 기록·상태 반영이 자동 처리된다. |
| 패턴 | Template Method |
| 구현 인터페이스 | `OrderItemProcessor` |
| 구현 클래스 | `MobileNewSubscriptionProcessor` / `MobileTerminationProcessor` / `WireNewSubscriptionProcessor` / `DefaultOrderItemProcessor` |

#### 메서드 목록

| 메서드명 | 반환 타입 | 접근자 | 설명 |
|---|---|---|---|
| `process` | `void` | public final | 처리 전체 골격 — 외부 진입점 |
| `preProcess` | `void` | protected | 공통 전처리. 처리 시작 이력(`ProcessingStep.VALIDATION`) 기록 |
| `doProcess` | `void` | protected abstract | 상품유형별 특화 처리. 하위 클래스에서 구현 |
| `postProcess` | `void` | protected | 공통 후처리. 처리 결과 이력 기록 및 `order.registerItemResult()` 호출 |

#### 메서드 상세

##### process (final)

| 항목 | 내용 |
|---|---|
| 시그니처 | `void process(ProductOrderItem item, ProductOrder order)` |
| 파라미터 | `item` — 처리 대상 주문상품<br>`order` — 소속 주문 |
| 반환값 | void |
| 처리 흐름 | 1. `preProcess(item, order)` — 이력 시작 기록<br>2. `doProcess(item, order)` — 상품별 특화 처리<br>3. 성공: `postProcess(item, order, true, null)`<br>4. 실패: `postProcess(item, order, false, errorMessage)` 후 예외 재전파 |
| 예외 | `doProcess()` 내부 예외를 catch 후 `postProcess()` 실행 뒤 재전파 |

##### preProcess (protected)

| 항목 | 내용 |
|---|---|
| 시그니처 | `void preProcess(ProductOrderItem item, ProductOrder order)` |
| 반환값 | void |
| 후행 조건 | `item.processingHistory`에 `ProcessingStep.VALIDATION / resultCode="START"` 이력 추가 |

##### doProcess (abstract)

| 항목 | 내용 |
|---|---|
| 시그니처 | `void doProcess(ProductOrderItem item, ProductOrder order)` |
| 반환값 | void |
| 구현 예시 | `MobileNewSubscriptionProcessor` → 번호할당·계약생성<br>`MobileTerminationProcessor` → 위약금·환급 계산<br>`WireNewSubscriptionProcessor` → 설치일정·장비배정<br>`DefaultOrderItemProcessor` → 로그 출력 (fallback) |
| 예외 | 구현체별 처리 실패 시 예외 발생 → `process()`가 catch하여 `postProcess()` 실행 후 재전파 |

##### postProcess (protected)

| 항목 | 내용 |
|---|---|
| 시그니처 | `void postProcess(ProductOrderItem item, ProductOrder order, boolean success, String errorMessage)` |
| 파라미터 | `item` — 처리 완료 주문상품<br>`order` — 소속 주문<br>`success` — 처리 성공 여부<br>`errorMessage` — 실패 시 오류 메시지 (성공 시 null) |
| 반환값 | void |
| 후행 조건 | `item.processingHistory`에 `ProcessingStep.COMPLETED` 이력 추가<br>`order.registerItemResult(setId, itemId, COMPLETED\|FAILED, resultCode)` 호출 |
