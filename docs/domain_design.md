# 차세대 BSS 주문 도메인 설계 정의서

> 기준 표준: TMF622 Product Ordering Management API v5  
> 아키텍처: Service Based Architecture (SBA)

---

## 1. 문서 개요

### 1-1. 목적 및 범위

본 문서는 차세대 BSS 주문 도메인의 핵심 도메인 모델을 정의한다.  
DDD(Domain-Driven Design) 원칙에 따라 Aggregate·Entity·Value Object를 설계하고,  
상태 전이·처리 우선순위·서비스 인터페이스를 명세하여 구현의 기준서로 활용한다.

**범위**

| 구분 | 포함 여부 | 비고 |
|---|---|---|
| 도메인 모델 (Aggregate / Entity / VO) | O | §4 |
| 상태 전이 정의 | O | §5 |
| 처리 우선순위 규칙 | O | §6 |
| 서비스 인터페이스 | O | §7, §8 |
| API 설계 (TMF622 기준) | O | §9 |
| 패키지 구조 | O | §10 |
| DB 스키마 / 쿼리 설계 | X | 별도 문서 |
| 인프라 / 배포 구성 | X | 별도 문서 |

### 1-2. 용어 정의

| 용어 | 정의 |
|---|---|
| Aggregate | 하나의 트랜잭션 경계로 묶이는 도메인 객체 군. ProductOrder가 루트 |
| Entity | 고유 식별자(id)로 동일성을 판단하는 도메인 객체 |
| Value Object (VO) | 식별자 없이 값으로 동일성을 판단하는 불변 객체 |
| ProductOrder | 주문 전체를 관리하는 Aggregate Root |
| OrderSet | 하나의 번들(SET) 단위 — 채널·결제·관계상품을 독립 관리 |
| ProductOrderItem | OrderSet 내 개별 계약대상 상품 단위 |
| orderType | ProductOrder 레벨 업무 분류 (가입 / 변경 / 해지 등) |
| contractChangeCode | ProductOrderItem 레벨 상세 업무 코드 (NEW_SUBSCRIPTION 등) |
| TMF622 | TM Forum Product Ordering Management API v5 표준 |
| SBA | Service Based Architecture |

### 1-3. 참조 문서

| 문서명 | 위치 |
|---|---|
| 기능 요구사항 정의서 | `docs/requrirements.md` |
| 인터페이스 설계서 (API 명세) | `docs/interface_design.md` |
| SKT NOVA REST API 설계 가이드 | `docs/REST_API_GUIDE.md` |
| TMF622 Product Ordering Management API v5 | TM Forum 공식 사이트 |

### 1-4. 변경 이력

| 버전 | 일자 | 변경 내용 | 작성자 |
|---|---|---|---|
| 0.1 | 2026-04-23 | 초안 작성 — OrderSet 구조 반영, 타입 명시, ProductOrder 메서드 정의 | - |
| 0.2 | 2026-04-24 | ACKNOWLEDGED → CANCELLED 취소 경로 추가, expiryDate 예약 적용 | - |
| 0.3 | 2026-04-24 | 변경 단건 처리 제약 비즈니스 규칙 추가 | - |
| 0.4 | 2026-04-25 | DeviceRef 실제 테이블 속성 반영, OneTimePayment 정리 | - |
| 0.5 | 2026-04-25 | orderType ProductOrder 레벨로 이동, contractChangeCode 신설 | - |
| 0.6 | 2026-04-26 | RelatedParty 재설계, ContactInfo 제거 | - |
| 0.7 | 2026-04-27 | creationDate·cancellationDate·cancellationReason 추가, orderDate 제거 | - |
| 0.8 | 2026-04-28 | ProductOrderItem 실테이블 속성 반영 | - |
| 0.9 | 2026-04-29 | §5 처리 우선순위 규칙 contractChangeCode 기반으로 재작성 | - |
| 1.0 | 2026-04-30 | 문서 개요(§1) 추가, 섹션 번호 정비 | - |
| 1.1 | 2026-05-13 | submitOrder/processOrder 분리 — ACKNOWLEDGED→IN_PROGRESS 자동 전이 제거, processOrder 명시적 처리 시작으로 분리. §5-1·§7-1 반영 | - |
| 1.2 | 2026-05-14 | §5-1 상태전이 흐름도 현행화 — submitOrder/processOrder 두 단계 주석 추가, ACKNOWLEDGED 대기 구간 설명 보강. §10-3 패키지 구조 반영 (엔드포인트 8개, processOrder 처리 흐름 분리, dto 파일 추가) | - |
| 1.3 | 2026-05-18 | 소스 기준 현행화 — §4-3 ProductOrderItem 필드·메서드 정비, §4-4 Characteristic 위치 수정, §4-5 Channel 필드 재정의, §4-6 OrderPrice 필드명 수정, §4-10 BillingAccount 재정의, §4-11 OneTimePayment 재정의, §4-15 RelatedParty 필드명 수정, §4-17 OrderItemProcessingHistory 전면 수정, §5-2 OrderSet 상태값 수정 | - |
| 1.4 | 2026-05-19 | PARTIAL 상태 제거 — item 하나라도 FAILED 시 주문 FAILED로 단순화. OrderSet 상태관리 제거(SetProcessingState·evaluateState 삭제). §5-1·§5-3·§5-4·§5-5 반영 | - |
| 1.5 | 2026-05-21 | 소스 기준 현행화 — validateDeletion() 도메인 가드 메서드 추가(§4-1). OrderSet setProcessingState 필드 제거(§4-2). OrderItemStateMachine을 ProductOrder 내부에서 활용하도록 변경(§5-4). State Pattern 구현 클래스 허용 이벤트 및 설명 정정(§5-4) | - |

---

## 2. 설계 원칙

| 원칙 | 내용 |
|---|---|
| 표준 준수 | TMF622 API v5 계약을 외부 인터페이스 기준으로 채택 |
| Aggregate 단위 관리 | ProductOrder가 모든 하위 항목의 생명주기를 관장하는 단일 집합체 |
| 상태 캡슐화 | 상태전이 로직은 도메인 내부에서만 수행, 외부는 행위만 요청 |
| 레이어 분리 | presentation → contract → domain → infra 단방향 의존. 레이어 경계를 넘는 직접 참조 금지 |
| TMF 확장 | 비표준 항목은 `@type` / `characteristic` 패턴 또는 확장 엔티티로 표현 |

---

## 3. 도메인 모델 전체 구조

기획 요구사항의 구조를 기준으로 한다.  

```
ProductOrder  (Aggregate Root)                       ← 주문
│
├── OrderRelationship[]                              ← 주문 간 관계 (공통)
├── RelatedParty[]                                   ← 명의고객 / 대리인 / 연락처 등 (공통)
│
└── OrderSet[]                                       ← SET 블록 (N개)
      │
      ├── ProductOrderItem[]                         ← 계약대상 상품 (N개)
      │      ├── Characteristic[]                   ← 상품유형별 상세 속성
      │      ├── ProductOrderItemRelationship[]     ← 상품 간 관계
      │      ├── BillingAccount                     ← 청구/납부 계정
      │      ├── OneTimePayment                     ← 일회성 수납
      │      ├── NumberResourceRef[]                ← 번호자원 관계
      │      ├── DeviceRef                          ← 단말 관계
      │      ├── Place[]                            ← 배송/설치 주소
      │      └── OrderItemProcessingHistory[]       ← 처리내역 이력
      │
      ├── Channel                                    ← 채널 및 적용 시점 (SET별)
      ├── OrderPrice                                 ← 결제/환불 정보 (SET별)
      └── RelatedProductInfo                         ← 관계상품 정보 (SET별)
```

---

## 4. Aggregate 정의

### 4-1. ProductOrder (Aggregate Root)

**역할**: 주문 전체의 최상위 집합체. 공통 정보(주문 기본, 관계자, 연락처)와 N개의 OrderSet을 포함한다.

#### 필드

| 항목 | 타입 | 설명 |
|---|---|---|
| id | String | 주문 고유 식별자 |
| tenantId | String | 테넌트 구분자 |
| customerId | String | 명의고객 번호 — 주문의 주체가 되는 고객 ID |
| orderType | OrderType | 주문 유형 — 가입 / 변경 / 해지·결제취소 / 일시정지 / 정지해제 / 이용권구매 |
| state | ProductOrderState | 주문 상태 (§5 상태전이 참조) |
| schedulingType | SchedulingType | 즉시 / 예약 / 예약판매 |
| reservationDate | DateRange | 예약 처리 가능 일자 (단일: 예약 / 범위: 예약판매) |
| expiryDate | LocalDateTime | 주문 삭제 예정일 (생성일 +7일, 예약·예약판매는 처리가능일 +7일) |
| orderDate | LocalDateTime | 주문 생성 일시 |
| completionDate | LocalDateTime | 처리 완료 일시 |
| relatedParty | List\<RelatedParty\> | 주문 관계자 목록 (명의고객·대리인·연락처 포함) |
| orderRelationship | List\<OrderRelationship\> | 연관 주문 관계 |
| orderSet | List\<OrderSet\> | SET 블록 목록 (N개) |
| note | List\<Note\> | 비고 / 처리 메모 — TMF622 Note (author·date·text) |

#### 메서드

**생성**

| 메서드 | 파라미터 | 반환 | 역할 |
|---|---|---|---|
| create() | command: CreateOrderCommand | ProductOrder | DRAFT 상태로 Aggregate 최초 생성. 정적 팩토리 메서드로 상태머신 적용 대상 아님 |
| saveTemp() | customerId, orderType, schedulingType, reservationDate, updatedSets, updatedParties, updatedRelationships, updatedNotes | void | DRAFT 상태에서만 주문 전체 항목 수정 및 임시저장. null 파라미터는 해당 필드를 변경하지 않음. DRAFT 이외 상태에서 호출 시 `IllegalStateException`. ※ 서비스 레이어(`ProductOrderCommandService`)에서는 `UpdateOrderCommand`로 감싸 `saveTemp(orderId, command)` 2개 파라미터로 호출 |

**상태 전이**

| 메서드 | 파라미터 | 선행조건 | 상태 전이 | 효과 |
|---|---|---|---|---|
| submit() | - | 필수값(고객번호·채널·테넌트ID) 검증 통과 | DRAFT → ACKNOWLEDGED | 서명 완료, 이후 수정 불가. 모든 하위 `ProductOrderItem.acknowledge()` 호출 |
| startProcess() | - | validation 통과 | ACKNOWLEDGED → IN_PROGRESS | OrderSet별 처리 모듈 위임 시작 |
| cancel() | - | DRAFT 또는 ACKNOWLEDGED 상태에서만 가능 (IN_PROGRESS 이후 불가). 예약·예약판매의 경우 `reservationDate` 시작일 이전까지만 취소 가능 | DRAFT / ACKNOWLEDGED → CANCELLED | 모든 하위 `ProductOrderItem.cancel()` 호출 (DRAFT / ACKNOWLEDGED → CANCELLED) |
| reject() | - | validation 실패 판정 | ACKNOWLEDGED → REJECTED | 처리 불가 사유 기록 |
| retryFailedItems() | - | FAILED 상태에서만 가능 | FAILED → IN_PROGRESS | FAILED 상태 item에 `retry()` 전파 후 주문을 IN_PROGRESS로 전이. 재처리 오케스트레이션 트리거 |

**처리 결과 등록**

| 메서드 | 파라미터 | 반환 | 역할 |
|---|---|---|---|
| registerItemResult() | setId: String, itemId: String, result: OrderItemState, resultCode: String | void | 처리 모듈로부터 개별 주문상품 결과 수신. item.applyResult() 호출 후 evaluateAndUpdateState() 자동 실행 |
| evaluateAndUpdateState() | - (private) | void | 전체 item 터미널 상태 확인 후 ProductOrder.state 자동 전이 |

> `evaluateAndUpdateState()` 전이 규칙  
> - 터미널 미달 item 존재 → 상태 변경 없음 (IN_PROGRESS 유지)  
> - 하나라도 FAILED → state = `FAILED`  
> - 전체 COMPLETED → state = `COMPLETED`  
> - `evaluateAndUpdateState()`는 `registerItemResult()` 내에서만 호출되며 외부 직접 호출 금지

**기타**

| 메서드 | 파라미터 | 반환 | 역할 |
|---|---|---|---|
| isExpired() | - | boolean | 현재 시각 기준 expiryDate 초과 여부 확인 |
| validateDeletion() | - | void | DRAFT 상태가 아니면 IllegalStateException. deleteOrder() 호출 전 ServiceImpl에서 사용. StateMachine 경유하지 않음 |

**비즈니스 규칙**
- `orderType`이 `변경`인 경우, 주문 전체의 `ProductOrderItem`은 단건(1개)만 허용한다 (다건 변경 불가).
- `state`가 `ACKNOWLEDGED` 이상이면 주문 내용 수정 불가.
- `cancel()`은 `IN_PROGRESS` 이전 상태(`DRAFT`, `ACKNOWLEDGED`)에서만 가능하며, `IN_PROGRESS` 이후에는 불가.
- 예약·예약판매(`schedulingType = 예약 / 예약판매`) 주문의 경우, `reservationDate` 시작일 이전까지만 `cancel()` 가능.
- `expiryDate` 초과 시 `CANCELLED` 자동 전이.
- `COMPLETED` 전이는 모든 `OrderSet.setProcessingState`가 `COMPLETED`일 때만 가능.
- 물리 삭제(`deleteOrder`)는 `DRAFT` 상태에서만 허용한다. `ACKNOWLEDGED` 이상 상태에서는 삭제 불가 — `cancel()` 사용.

---

### 4-2. OrderSet

**역할**: 하나의 번들(SET)을 나타내는 중간 집합체.  
계약대상 상품과 채널, 결제, 관계상품 정보를 SET 단위로 독립 관리한다.  
하나의 주문에 N개의 OrderSet이 존재할 수 있다.

| 항목 | 타입 | 설명 |
|---|---|---|
| setId | String | SET 고유 식별자 |
| productOrderItem | List\<ProductOrderItem\> | 계약대상 상품 목록 (N개) (§4-3 참조) |
| channel | Channel | 이 SET의 요청 채널 및 적용 시점 (§4-5 참조) |
| orderPrice | OrderPrice | 이 SET의 결제/환불 정보 (§4-6 참조) |
| relatedProductInfo | RelatedProductInfo | 이 SET의 관계상품 정보 (§4-7 참조) |

---

### 4-3. ProductOrderItem (Entity)

**역할**: OrderSet 내 개별 계약대상 상품 단위.

| 항목 | 타입 | 설명 |
|---|---|---|
| id | String | 주문상품 번호 |
| setId | String | 소속 OrderSet ID |
| state | OrderItemState | 처리 상태 (아래 상태표 참조) |
| contractChangeCode | ContractChangeCode | 계약변경코드 — 업무유형 내 상세 구분 (아래 코드표 참조) |
| productType | ProductType | 이동전화 / 기기 / 유선 / 기술 / 제휴 |
| productOffering | ProductOfferingRef | 주문 대상 상품 참조 (상품 ID, 상품명) |
| contractId | String (nullable) | 기계약 번호 — 변경·해지 시 참조, 가입은 없음 |
| validationResult | ValidationResult (nullable) | 주문상품 체크결과 — H009 저장 후 반영 |
| characteristic | List\<Characteristic\> | 상품유형별 상세 속성 키-값 목록 (§4-4 참조) |
| itemRelationship | List\<ProductOrderItemRelationship\> | 상품 간 관계 목록 (§4-9 참조) |
| billingAccount | BillingAccount (nullable) | 청구/납부 계정 — 후불 상품 시 존재 (§4-10 참조) |
| oneTimePayment | OneTimePayment (nullable) | 일회성 수납 — 즉납 수납이 있는 경우 (§4-11 참조) |
| numberResource | List\<NumberResourceRef\> (nullable) | 번호자원 참조 — 이동전화·유선상품 (§4-12 참조) |
| deviceRef | DeviceRef (nullable) | 단말 참조 — 기기상품·이동전화(단말 포함 시) (§4-13 참조) |
| place | List\<Place\> (nullable) | 배송/설치 주소 — 기기·유선상품 (§4-14 참조) |
| processingHistory | List\<OrderItemProcessingHistory\> | 처리 단계별 이력 (§4-17 참조) |

#### 메서드

**생성**

| 메서드 | 파라미터 | 반환 | 역할 |
|---|---|---|---|
| create() | command: CreateOrderItemCommand | ProductOrderItem | DRAFT 상태로 Entity 최초 생성. 정적 팩토리 메서드로 상태머신 적용 대상 아님 |
| saveTemp() | command: UpdateOrderItemCommand | void | DRAFT 상태에서만 주문상품 내용 수정 및 임시저장. DRAFT 이외 상태에서 호출 시 `IllegalStateException` |
| retry() | - | void | FAILED 상태 item을 ACKNOWLEDGED로 초기화. `ProductOrder.retryFailedItems()` 내부에서만 호출 |

**상태 전이**

| 메서드 | 파라미터 | 반환 | 역할 |
|---|---|---|---|
| acknowledge() | - | void | ProductOrder.submit() 전파 시 호출. DRAFT → ACKNOWLEDGED |
| startProcess() | - | void | 처리 모듈 위임 시 호출. ACKNOWLEDGED → IN_PROGRESS |
| applyResult() | state: OrderItemState, resultCode: String | void | registerItemResult()로부터 위임받아 state 반영. COMPLETED → complete(), FAILED → fail() |
| failCheck() | - | void | 체크 단계(ACKNOWLEDGED)에서 외부 체크 실패 확정 시 호출. ACKNOWLEDGED → FAILED |
| cancel() | - | void | ProductOrder.cancel() 전파 시 호출. DRAFT / ACKNOWLEDGED → CANCELLED |
| retry() | - | void | FAILED → ACKNOWLEDGED 복귀. ProductOrder.retryFailedItems() 내부에서만 호출 |
| isTerminal() | - | boolean | 현재 state가 터미널 상태(COMPLETED\|FAILED\|CANCELLED)인지 반환 |

**ProductOrderItem 처리 상태**

| 상태 코드 | 설명 |
|---|---|
| DRAFT | 작성 중 — ProductOrder draft 단계에서 item 생성 직후 초기 상태 |
| ACKNOWLEDGED | 처리 대기 — ProductOrder.submit() 전파 후 처리 모듈 할당 전 |
| IN_PROGRESS | 처리 중 — 처리 모듈에 위임됨 |
| COMPLETED | 처리 완료 |
| FAILED | 처리 실패 |
| CANCELLED | 취소 — ProductOrder.cancel() 시 전파 |

**ContractChangeCode (계약변경코드 가칭)**

| 코드 | 적용 orderType | 처리 우선순위 그룹 | 설명 |
|---|---|---|---|
| IMMEDIATE_TERMINATION | 해지·결제취소 | 1 (해지·취소) | 즉시 해지 |
| SCHEDULED_TERMINATION | 해지·결제취소 | 1 (해지·취소) | 예약 해지 |
| PAYMENT_CANCEL | 해지·결제취소 | 1 (해지·취소) | 결제 취소 |
| RATE_PLAN_CHANGE | 변경 | 2 (변경) | 요금제 변경 |
| ADDON_CHANGE | 변경 | 2 (변경) | 부가서비스 변경 |
| NEW_SUBSCRIPTION | 가입 | 3 (가입·구매) | 신규 가입 |
| MNP | 가입 | 3 (가입·구매) | 번호이동 가입 |
| DEVICE_PURCHASE | 가입 | 3 (가입·구매) | 기기 구매 |
| OPTION_SUBSCRIPTION | 가입 | 3 (가입·구매) | 옵션·부가서비스 가입 |
| PASS_PURCHASE | 이용권구매 | 3 (가입·구매) | 이용권 상품 구매 |
| REGULAR_SUSPENSION | 일시정지 | 4 (정지·해제) | 일반 정지 (1회 3개월, 연 6개월 한도) |
| LONG_TERM_SUSPENSION | 일시정지 | 4 (정지·해제) | 장기 정지 (특별 사유·증빙 필요) |
| RESUME | 정지해제 | 4 (정지·해제) | 정지 해제 |

---

### 4-4. Characteristic (Value Object)

**역할**: 상품유형별 상세 속성을 key-value 형태로 표현한다.  
TMF622 characteristic 패턴 기반이며 `domain` 패키지에 위치하고, `ProductOrderItem`이 컬렉션으로 보유한다.

| 항목 | 타입 | 설명 |
|---|---|---|
| name | String | 속성명 |
| value | String | 속성값 |
| valueType | String (nullable) | string / integer / boolean |

**업무유형별 필수 characteristic key**

| 상품유형 | 필수 key |
|---|---|
| 이동전화 | numberingType, phoneNumber, usimSerialNumber, ratePlanCode, commitmentPeriod |
| 기기상품 | deviceModelClassCode, deviceCategoryId, deviceModelId, deviceProvisionTypeCode |
| 유선상품 | serviceType, equipmentCode, installAddress, installScheduleDate |
| 기술상품 | ratePlanCode, commitmentPeriod, serviceStartDate, connectionType |
| 제휴상품 | partnerName, serviceType, ratePlanCode, startDate |

---

### 4-5. Channel (Value Object) — SET 레벨

**역할**: 해당 SET의 요청 채널과 서비스 적용 시점. SET마다 독립적으로 존재한다.

| 항목 | 타입 | 설명 |
|---|---|---|
| channelCode | String | 채널 코드 (T_WORLD / T_GATE / B_WORLD / CUSTOMER_CENTER 등) |
| channelDetail | String | 채널 상세 구분 |
| requestedApplyDate | LocalDateTime (nullable) | 서비스 반영 요청 일시 |

---

### 4-6. OrderPrice (Value Object) — SET 레벨

**역할**: 해당 SET의 결제 및 환불 정보. SET마다 결제 수단과 방식이 다를 수 있다.

| 항목 | 타입 | 설명 |
|---|---|---|
| paymentMethod | String | 카드 / 계좌이체 등 지불 수단 |
| paymentType | String | 일시불 / 할부 |
| originalAmount | BigDecimal | 혜택 적용 전 금액 (정가 총합, 단위: 원) |
| discountAmount | BigDecimal | 할인 금액 |
| actualAmount | BigDecimal (nullable) | 실 결제 금액. null이면 `originalAmount - discountAmount` 자동 계산 |

---

### 4-7. RelatedProductInfo (Value Object) — SET 레벨

**역할**: 해당 SET과 연관된 타 계약/상품 정보. 결합할인, 번들 연동 등 SET 간 관계 표현.

| 항목 | 타입 | 설명 |
|---|---|---|
| hasRelatedProduct | boolean | 관계상품 존재 여부 |
| relatedContractId | List\<String\> | 연관 계약 ID 목록 (다건 가능) |
| changeDetail | String (nullable) | 주문 처리로 인한 변경 내용 |

---

### 4-8. OrderRelationship (Value Object) — ProductOrder 레벨

**역할**: 주문 간 연관 관계 표현 (원주문 참조).

| 항목 | 타입 | 설명 |
|---|---|---|
| relationshipType | OrderRelationshipType | ORIGINAL(교환/반품/취소의 원주문) — 복합키 구성 요소 |
| orderId | String | 연관 주문 ID (외부 참조 키) — 복합키 구성 요소 |

> **복합키**: `(productOrderId, orderId, relationshipType)` 세 값의 조합으로 관계를 유일하게 식별한다. 인조 식별자 불필요.

---

### 4-9. ProductOrderItemRelationship (Value Object) — ProductOrderItem 레벨

**역할**: 주문상품 간의 관계를 표현한다.  
단말·보험·혜택 연동, 교환/반품의 원주문상품 참조 등 상품 처리 시 필요한 연관 관계를 관리한다.

| 항목 | 타입 | 설명 |
|---|---|---|
| relationshipType | ItemRelationshipType | 관계 유형 (아래 유형표 참조) — 복합키 구성 요소 |
| relatedItemId | String | 관계 대상 주문상품 번호 (외부 참조 키) — 복합키 구성 요소 |

> **복합키**: `(item_id, relatedItemId, relationshipType)` 세 값의 조합으로 관계를 유일하게 식별한다. 인조 식별자 불필요.

**관계 유형 (ItemRelationshipType)**

| 유형 코드 | 설명 |
|---|---|
| DEVICE | 단말 관계 — 요금제·약정과 연관된 단말 주문상품 참조 |
| INSURANCE | 보험 관계 — 단말과 연관된 보험 상품 참조 |
| BENEFIT | 혜택 관계 — 혜택을 부여하거나 혜택을 받는 상품 참조 |
| ORIGINAL | 원주문상품 관계 — 교환/반품 처리 시 원천이 되는 주문상품 참조 |

---

### 4-10. BillingAccount (Value Object) — ProductOrderItem 레벨

**역할**: 해당 주문상품의 청구 및 납부 계정 정보.  
후불 상품 가입 시 존재하며, 계좌이체 취소 시 동일 계좌 환급에 활용된다.

| 항목 | 타입 | 설명 |
|---|---|---|
| id | String | 청구 계정 번호 |
| name | String | 청구 계정명 |
| paymentMethod | String | 납부 수단 (카드 / 계좌이체 등) |

---

### 4-11. OneTimePayment (Value Object) — ProductOrderItem 레벨

**역할**: 해당 주문상품의 일회성 수납 정보.  
즉납 수납이 필요한 경우에만 존재하며, 기기 구매 초기 납부 등에 사용된다.

| 항목 | 타입 | 설명 |
|---|---|---|
| paymentMethod | String | 결제 수단 (카드 / 계좌이체 등) |
| amount | BigDecimal | 수납 금액 (단위: 원) |
| receiptId | String | 수납 영수증 ID |

---

### 4-12. NumberResourceRef (Value Object) — ProductOrderItem 레벨

**역할**: 해당 주문상품에 연결된 번호자원 참조 정보.  
이동전화·유선상품에서 사용되며, 전화번호·USIM·회선번호 등 복수 존재 가능.

| 항목 | 타입 | 설명 |
|---|---|---|
| resourceType | NumberResourceType | 전화번호 / USIM / 회선번호 |
| value | String | 자원 번호 값 |
| resourceId | String (nullable) | 번호자원 시스템 내 식별자 |

---

### 4-13. DeviceRef (Value Object) — ProductOrderItem 레벨

**역할**: 주문상품과 단말 간의 관계 정보 (주문단말관계).  
기기상품 또는 이동전화(단말 포함 시) 주문상품에 존재한다.

| 항목 | 타입 | 설명 |
|---|---|---|
| deviceModelClassCode | DeviceModelClassCode | 단말 모델 구분 — WIRELESS(무선) / WIRED(유선) |
| deviceCategoryId | String | 단말 카테고리 ID (예: 스마트폰, 태블릿 등) |
| deviceModelId | String | 단말 모델 ID (상품 카탈로그 기준) |
| deviceProvisionTypeCode | DeviceProvisionType | 단말 제공 유형 — SALE(판매) / LEASE(임대) / SELF_PROVIDED(자급) |

---

### 4-14. Place (Value Object) — ProductOrderItem 레벨

**역할**: 해당 주문상품의 배송 또는 설치 주소.  
기기상품(배송)·유선상품(설치) 주문상품에서 복수 존재 가능.

| 항목 | 타입 | 설명 |
|---|---|---|
| placeType | PlaceType | 배송주소 / 설치주소 |
| addressId | String | 주소 체계 식별자 |
| addressDetail | String (nullable) | 주소 상세 (동/호수 등) |
| contactName | String (nullable) | 수령인 / 설치 담당자 명 |
| contactPhone | String (nullable) | 수령인 / 설치 담당자 연락처 |

---

### 4-15. RelatedParty (Value Object) — ProductOrder 레벨

**역할**: 주문과 관련된 당사자 정보. 명의고객·대리인·연락처 정보를 통합하여 관리한다.

| 항목 | 타입 | 설명 |
|---|---|---|
| orderPartySeq | Long | 주문고객관계순번 — 복수 관계자 식별 순번 |
| orderPartyClassCode | String | 주문고객관계구분코드 — 명의고객 / 법정대리인 / 실사용자 / 법인위임대리인 / 신청자 / 세금계산서사업자 |
| customerId | String (nullable) | 고객번호 — 비회원 주문 시 null |
| name | String | 관계자명 |
| role | String | 관계자 역할 (customer / agent 등) |
| partyRelationDetailCode | String (nullable) | 고객관계상세구분코드 — 대리인·명의고객 간 관계 |
| partyPhone | String (nullable) | 관계자연락전화번호 |
| customerTypeCode | String (nullable) | 개인법인구분코드 — INDIVIDUAL(개인) / CORPORATION(법인) |
| customerContact | String (nullable) | 고객연락처 |

---

### 4-17. OrderItemProcessingHistory — ProductOrderItem 레벨

**역할**: 주문상품 처리 단계별 이력 관리. class 타입(불변 Entity)이며 Builder 패턴으로 생성한다.

| 항목 | 타입 | 설명 |
|---|---|---|
| id | String | 이력 고유 식별자 (UUID) |
| orderId | String | 소속 주문 ID |
| itemId | String | 소속 주문상품 ID |
| step | ProcessingStep | 처리 단계 코드 (아래 코드표 참조) |
| success | boolean | 처리 성공 여부 |
| resultCode | String (nullable) | 처리 결과 코드 |
| resultMessage | String (nullable) | 처리 결과 메시지 |
| processedAt | LocalDateTime | 처리 일시 (생성 시 자동 설정) |

**ProcessingStep 코드값**

| 코드 | 설명 |
|---|---|
| VALIDATION | 유효성 검증 |
| CONTRACT_CREATION | 계약 생성 |
| NUMBER_RESOURCE_ALLOCATION | 번호자원 할당 (이동전화/유선) |
| PAYMENT_PROCESSING | 결제 처리 |
| BENEFIT_LINKAGE | 혜택 연계 확인 |
| EXTERNAL_SYSTEM_INTEGRATION | 후속 시스템 연동 |
| NOTIFICATION | 고객 알림 |
| COMPLETED | 처리 완료 |

---

## 5. 상태 전이 정의

### 5-1. ProductOrder 상태 전이

```
         ① submitOrder()                    ② processOrder()
              │                                    │
[DRAFT] ──[submit()]──▶ [ACKNOWLEDGED] ──[startProcess()]──▶ [IN_PROGRESS]
   │                       │                                        │
[cancel()]            [cancel()]                       ┌────────────┴────────────┐
   │                  [validate fail]                  ▼                         ▼
   ▼                       │                      [COMPLETED]               [FAILED]
[CANCELLED] ◀──────────────┤                                          [retryFailedItems()]
                            ▼                                                    │
                        [REJECTED]                                               ▼
                                                                           [IN_PROGRESS]

[DRAFT] ──[delete()]──▶ ● (물리 삭제 — 저장소에서 영구 제거)
```

> ① `submitOrder()` — `POST /product-orders/{id}/submit`. DRAFT → ACKNOWLEDGED 전이. 서명 완료 후 처리 대기 상태로 전환.  
> ② `processOrder()` — `POST /product-orders/{id}/process`. ACKNOWLEDGED → IN_PROGRESS 전이. **명시적 처리 시작 요청이며 자동 전이 아님.** 외부 시스템 또는 운영자가 처리 시작 시점을 제어한다.

| 현재 상태 | 행위 | 다음 상태 | 조건 / 트리거 |
|---|---|---|---|
| DRAFT | submit() | ACKNOWLEDGED | 필수값 검증 통과 — `submitOrder()` API 호출 |
| DRAFT | cancel() | CANCELLED | DRAFT 상태. 예약·예약판매의 경우 `reservationDate` 시작일 이전까지만 취소 가능 |
| DRAFT | delete() | ● (물리 삭제) | `state == DRAFT`. ACKNOWLEDGED 이상에서는 불가 — `cancel()` 사용 |
| ACKNOWLEDGED | startProcess() | IN_PROGRESS | `processOrder()` API 명시적 호출. `submit()` 완료 후 자동 전이 아님 |
| ACKNOWLEDGED | cancel() | CANCELLED | IN_PROGRESS 이전까지만 가능. 예약·예약판매의 경우 `reservationDate` 시작일 이전까지만 취소 가능 |
| ACKNOWLEDGED | reject() | REJECTED | validation 실패 |
| IN_PROGRESS | complete() | COMPLETED | 전체 item COMPLETED |
| IN_PROGRESS | fail() | FAILED | 하나라도 item FAILED |
| FAILED | retryFailedItems() | IN_PROGRESS | FAILED item을 ACKNOWLEDGED로 초기화 후 재처리 |

> `complete()` / `fail()`은 `evaluateAndUpdateState()` 내에서만 호출된다.  
> `delete()`는 상태 전이가 아닌 물리 삭제이며, `DRAFT` 상태에서만 허용된다. 이후 상태의 주문은 `cancel()`로 처리한다.  
> ACKNOWLEDGED 상태는 `submitOrder()` 완료 후 처리 대기 구간이다. `processOrder()` 호출 전까지 이 상태를 유지하며, 이 구간에서 `cancel()` 또는 외부 validation 실패(`reject()`)가 가능하다.

---

### 5-2. ProductOrderItem 상태 전이

```
[DRAFT] ──[acknowledge()]──▶ [ACKNOWLEDGED] ──[dispatch()]──▶ [IN_PROGRESS]
  │                                │                                 │
[cancel()]                    [cancel()]        ┌───────────────────┴──────────────┐
  │                                │            ▼                                  ▼
  ▼                                ▼       [COMPLETED]                         [FAILED]
[CANCELLED] ◀──────────────────────┘
```

---

### 5-4. State Pattern 구현 클래스

상태전이 로직을 State Pattern으로 캡슐화한다.  
각 상태 클래스는 자신이 허용하지 않는 이벤트에 대해 `IllegalStateException`을 던진다.

**ProductOrder 상태머신 구성 클래스**

| 클래스 | 구분 | 허용 이벤트 | 설명 |
|---|---|---|---|
| `ProductOrderStateHandler` | 인터페이스 | submit / startProcess / cancel / reject / retryFailedItems | 상태별 이벤트 핸들러 계약 정의 |
| `DraftState` | 구현체 | submit, cancel | DRAFT 상태 처리. 나머지 이벤트는 예외 |
| `AcknowledgedState` | 구현체 | startProcess, cancel, reject | ACKNOWLEDGED 상태 처리. IN_PROGRESS 전환 전까지 cancel 허용 |
| `InProgressState` | 구현체 | 없음 | 모든 이벤트 거부. complete/fail은 StateMachine 경유 없이 evaluateAndUpdateState() 내부에서 직접 처리 |
| `CompletedState` | 구현체 (터미널) | 없음 | 모든 이벤트 거부 |
| `FailedState` | 구현체 | retryFailedItems | FAILED 상태 처리. retryFailedItems() 호출 시 IN_PROGRESS 전이 허용 |
| `CancelledState` | 구현체 (터미널) | 없음 | 모든 이벤트 거부 |
| `RejectedState` | 구현체 (터미널) | 없음 | 모든 이벤트 거부 |
| `ProductOrderStateMachine` | 조율자 | - | ProductOrderCommandServiceImpl(Application)에서 사용. 현재 상태에 맞는 핸들러를 선택해 ProductOrder 도메인 메서드에 위임 |

**ProductOrderItem 상태머신 구성 클래스**

| 클래스 | 구분 | 허용 이벤트 | 설명 |
|---|---|---|---|
| `OrderItemStateHandler` | 인터페이스 | acknowledge / dispatch / applyResult / cancel / retry | 상태별 이벤트 핸들러 계약 정의 |
| `ItemDraftState` | 구현체 | acknowledge, cancel | 작성 중 상태 처리. draft 단계 item 생성 직후 초기 상태 |
| `ItemAcknowledgedState` | 구현체 | dispatch, cancel | 처리 대기 상태 처리. ProductOrder.cancel() 전파 시 cancel 허용 |
| `ItemInProgressState` | 구현체 | applyResult | 처리 중 상태. 결과 등록만 허용 |
| `ItemCompletedState` | 구현체 (터미널) | 없음 | 모든 이벤트 거부 |
| `ItemFailedState` | 구현체 | retry | FAILED 상태 처리. retry() 호출 시 ACKNOWLEDGED 전이 허용 (retryFailedItems() 전파) |
| `ItemCancelledState` | 구현체 (터미널) | 없음 | 모든 이벤트 거부 |
| `OrderItemStateMachine` | 조율자 | - | ProductOrder(Domain) 내부에서 사용. ProductOrderItem 상태 전이를 핸들러에 위임 |

---

### 5-5. 상태전이 매트릭스

**ProductOrder**

| 현재 상태 \ 이벤트 | submit() | startProcess() | cancel() | reject() | complete() | fail() | retryFailedItems() | delete() |
|---|---|---|---|---|---|---|---|---|
| DRAFT | ACKNOWLEDGED | ❌ | CANCELLED | ❌ | ❌ | ❌ | ❌ | ● 물리 삭제 |
| ACKNOWLEDGED | ❌ | IN_PROGRESS | CANCELLED | REJECTED | ❌ | ❌ | ❌ | ❌ |
| IN_PROGRESS | ❌ | ❌ | ❌ | ❌ | COMPLETED | FAILED | ❌ | ❌ |
| COMPLETED | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| FAILED | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | IN_PROGRESS | ❌ |
| CANCELLED | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| REJECTED | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |

> ❌ = 해당 상태에서 허용되지 않는 이벤트, `IllegalStateException` 발생  
> `complete()` / `fail()`은 `evaluateAndUpdateState()` 내부에서만 호출. item 중 하나라도 FAILED 이면 FAILED  
> `retryFailedItems()`는 FAILED 주문의 실패 item을 ACKNOWLEDGED로 초기화 후 재처리 트리거  
> `delete()`는 상태 전이가 아닌 물리 삭제. DRAFT 이외 상태에서 호출 시 `IllegalStateException` (NORDE0014)

**ProductOrderItem**

| 현재 상태 \ 이벤트 | acknowledge() | dispatch() | applyResult(COMPLETED) | applyResult(FAILED) | cancel() | retry() |
|---|---|---|---|---|---|---|
| DRAFT | ACKNOWLEDGED | ❌ | ❌ | ❌ | CANCELLED | ❌ |
| ACKNOWLEDGED | ❌ | IN_PROGRESS | ❌ | ❌ | CANCELLED | ❌ |
| IN_PROGRESS | ❌ | ❌ | COMPLETED | FAILED | ❌ | ❌ |
| COMPLETED | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| FAILED | ❌ | ❌ | ❌ | ❌ | ❌ | ACKNOWLEDGED |
| CANCELLED | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |

> `retry()`는 `ProductOrder.retryFailedItems()` 호출 시 FAILED 상태 item에만 전파

---

## 6. 처리 우선순위 규칙

동일 OrderSet 내 복수의 `ProductOrderItem` 처리 순서는 `ProductOrderItem.contractChangeCode` 기반의 그룹 우선순위와 동일 그룹 내 세부 규칙에 따라 결정한다.

> `ProductOrder.orderType`은 주문 전체의 업무 분류 목적으로만 사용하며, 개별 아이템 처리 순서 결정에 관여하지 않는다.

### 6-1. contractChangeCode 그룹 우선순위

요구사항의 "해지 > 변경 > 가입" 다건 처리 원칙을 코드 레벨로 구체화한다.  
동일 주문 내에서도 자동해지·자동가입 등 서로 다른 그룹의 아이템이 공존할 수 있으므로, 우선순위는 `contractChangeCode` 기준으로 판정한다.

| 처리 우선순위 그룹 | 대상 ContractChangeCode |
|---|---|
| 1 — 해지·취소 (최우선) | IMMEDIATE_TERMINATION, SCHEDULED_TERMINATION, PAYMENT_CANCEL |
| 2 — 변경 | RATE_PLAN_CHANGE, ADDON_CHANGE |
| 3 — 가입·구매 | NEW_SUBSCRIPTION, MNP, DEVICE_PURCHASE, OPTION_SUBSCRIPTION, PASS_PURCHASE |
| 4 — 정지·해제 | REGULAR_SUSPENSION, LONG_TERM_SUSPENSION, RESUME |

### 6-2. 동일 그룹 내 세부 규칙

| 순위 | 규칙 | 설명 |
|---|---|---|
| 0순위 | contractChangeCode 그룹 우선순위 | §6-1 그룹 번호 오름차순 처리 |
| 1순위 | 혜택 부여 상품 우선 | 동일 그룹 내 다른 상품에 혜택을 제공하는 상품 먼저 |
| 2순위 | 선납 우선 | 상호 크로스 혜택 제공 시 선납 상품 우선 |1
| 3순위 | FIFO | 주문에 추가된 순서 |

> 이 규칙은 `OrderItemPriorityService`에서 도메인 로직으로 구현한다.

---

