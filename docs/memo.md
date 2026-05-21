# State Pattern
같은 메서드명인데 상태마다 로직이 다르다
           ↓
  State Pattern 도입 시점

  

# 주문 확인사항

- 주문서당 요청채널은 1:1 ??


- 상세정보입력 항목마다 저장하고 다음/이전 이동하면서 수정이 가능하고 저장된 내용 불러오는 형식인지?
- 주문검증/정책 내용 TBD

- 처리요청 후 주문계약단위로 처리결과가 바로 리턴되나? 바로 상태보여줄 수 있는지?
- 단말기 갤럭기S26 256G, 블랙 이런 선택옵션도 주문상품테이블에 가지고 있나?
- 가입 내역 내 조회결과/현재결과 차이가 뭐야


  [UC-01] 주문 CRUD          — H001(생성) + H002(수정) + H007(취소/삭제)
  [UC-02] 접수 흐름          — H003-0001(submitOrder) → ACKNOWLEDGED
  [UC-03] 처리 오케스트레이션 — H003-0002(processOrder) → 외부모듈 위임  ← 핵심
  [UC-04] 비동기 콜백 수신   — H009(체크결과) + H004/H005(처리결과 완료/실패)
  [UC-05] 재처리             — H006(retryFailedItems)
  [UC-06] 조회               — R001~R005 (단순하므로 한 장으로)




-------------------------------------

효율적인 AI 시대 설계자 워크플로우 (권장)

  ① 결정 먼저, 문서 나중
     "무엇을 왜 결정했는가"를 CLAUDE.md / ADR 형태로 선기록
     → AI가 이 결정을 기반으로 모든 하위 산출물 생성

  ② 다이어그램은 대화로 설계, 파일로 고정
     PlantUML을 직접 타이핑하지 않고
     "이 플로우를 다이어그램으로 표현해줘" → 검토 → 확정

  ③ 코드와 문서를 동시 생성
     "이 시퀀스 다이어그램 기반으로 Java 메서드 스텁 만들어줘"
     → 분리된 두 작업이 하나로 통합

  ④ 검증은 AI에게 위임
     "이 코드가 CLAUDE.md의 설계 원칙을 위반하는지 확인해줘"
     → 설계자는 결과 판단만

  ---
  이 프로젝트에 대입하면

  현재까지 진행한 방식이 사실 이미 AI 시대 방식에 가깝습니다.

  ┌────────────────────┬────────────────────┬───────────────────────┐
  │        항목        │     전통 방식      │      이 프로젝트      │
  ├────────────────────┼────────────────────┼───────────────────────┤
  │ 아키텍처 결정 기록 │ 별도 회의록        │ CLAUDE.md (ADR 역할)  │
  ├────────────────────┼────────────────────┼───────────────────────┤
  │ 시퀀스 다이어그램  │ 설계자가 직접 작성 │ AI와 대화로 생성·보정 │
  ├────────────────────┼────────────────────┼───────────────────────┤
  │ 코드 검증          │ 코드 리뷰          │ AI가 설계 원칙 대조   │
  ├────────────────────┼────────────────────┼───────────────────────┤
  │ 문서 동기화        │ 수동               │ 아직 미해결           │
  └────────────────────┴────────────────────┴───────────────────────┘

  아직 빠진 한 고리: 코드 변경 시 다이어그램·설계서 자동 동기화 — 이게 앞서 제안한 에이전트들이 채울 영역입니다.

  ---
  핵심 한 줄 요약

  ▎ 전통 설계자는 "문서를 잘 쓰는 사람"이었고,
  ▎ AI 시대 설계자는 "AI에게 올바른 결정을 내리도록 맥락을 정확히 전달하는 사람" 입니다.

  CLAUDE.md에 핵심 결정을 명확하게 기록해두는 것, 지금 이 프로젝트에서 하고 있는 그 작업이 가장 중요한 설계 행위입니다.

-------------------------------------

com.skt.bss.nova.ord.pord.capvld
"Apple / WWDC 스타일
AppConfig의 해당 메서드를 중심으로 설명합니다.


@Bean
public ProductOrderOrchestrationService orchestrationService(
        OrderItemDispatcher dispatcher,
        @Qualifier("revalidatorChain") OrderValidatorChain revalidatorChain) {
    return new ProductOrderOrchestrationService(List.of(
            new ImmediateOrderHandler(dispatcher),
            new ReservationOrderHandler(dispatcher, revalidatorChain),
            new ReservationSaleOrderHandler(dispatcher, revalidatorChain)
    ));
}
파라미터 2개가 왜 필요한가

ProductOrderOrchestrationService는 OrderSchedulingHandler 3개를 리스트로 들고 있습니다. 그런데 각 Handler가 생성될 때 필요한 의존성이 있습니다.


ImmediateOrderHandler       → dispatcher 필요
ReservationOrderHandler     → dispatcher + revalidatorChain 필요
ReservationSaleOrderHandler → dispatcher + revalidatorChain 필요
Handler들이 직접 Bean이 아니라 new로 생성되기 때문에, Handler에게 넘겨줄 재료들을 메서드 파라미터로 Spring에게 요청하는 것입니다.

@Qualifier("revalidatorChain")이 왜 필요한가

OrderValidatorChain 타입의 Bean이 두 개 등록되어 있습니다.


@Bean("orderValidatorChain")  // submit 시점 검증용 (4개 Validator)
@Bean("revalidatorChain")     // 예약 실행 시점 재검증용 (1개 Validator)
파라미터 타입만으론 어느 Bean인지 구분이 안 되므로, @Qualifier("revalidatorChain")으로 예약 재검증용을 명시적으로 지정합니다.

ImmediateOrderHandler는 즉시 처리라 재검증이 필요 없어서 dispatcher만 받고, 예약 계열 핸들러는 실행 시점에 revalidatorChain.validate(order)를 추가로 호출합니다.




#### 구현 방식

**① `@Async` — 백그라운드 진입**

submit() 호출 즉시 202를 반환하고, 실제 처리는 별도 스레드에서 실행한다.

```java
@PostMapping("/product-orders/{id}/submit")
public ResponseEntity<?> submit(@PathVariable String id) {
    orderService.submit(id);          // ACKNOWLEDGED 전이 (동기)
    orderProcessor.processOrder(id);  // @Async — 즉시 반환, 백그라운드 실행
    return ResponseEntity.accepted().build(); // 202
}

@Async
public CompletableFuture<Void> processOrder(String orderId) {
    // 내부에서 병렬 직접 호출
    ...
}
```

**② `CompletableFuture.allOf()` — 내부 병렬 호출**

독립적인 서비스(계약·빌링·번호자원)를 순차가 아닌 동시에 호출하여 처리 시간을 단축한다.

```java
@Async
public CompletableFuture<Void> processOrder(String orderId) {

    CompletableFuture<ContractResult> contractFuture =
        CompletableFuture.supplyAsync(() -> contractPort.process(orderId), executor);

    CompletableFuture<BillingResult> billingFuture =
        CompletableFuture.supplyAsync(() -> billingPort.process(orderId), executor);

    CompletableFuture.allOf(contractFuture, billingFuture)
        .thenRun(() -> orderService.complete(orderId))      // 전체 성공
        .exceptionally(ex -> {
            orderService.fail(orderId, ex.getMessage());    // 실패
            return null;
        });

    return CompletableFuture.completedFuture(null);
}
```

**순차 vs 병렬 처리 시간 비교**

```
순차:  계약(2초) → 빌링(1초) → 번호(1초) = 4초
병렬:  계약(2초) ┐
       빌링(1초) ┤ 동시 실행
       번호(1초) ┘ = 2초 (가장 오래 걸리는 것 기준)
```

#### 주의사항

| 항목 | 내용 |
|---|---|
| 스레드 풀 설정 | `@Async` 전용 `ThreadPoolTaskExecutor` 설정 필수. 기본 `SimpleAsyncTaskExecutor`는 스레드를 무제한 생성하므로 사용 금지 |
| 트랜잭션 경계 | `@Async` 메서드는 호출자의 트랜잭션을 이어받지 않음. submit()의 DB 커밋 완료 후 비동기 진입 필요 |
| 예외 처리 | `CompletableFuture`의 예외는 `.exceptionally()` 없이는 묵살됨. 반드시 핸들러 등록 |
| 타임아웃 | 외부 서비스 무응답 방지를 위해 `RestTemplate` / `WebClient` 타임아웃 설정 필수 |

> 클라이언트 상태 확인은 **polling 방식**이 유일한 수단이다.  
> 내부 서비스 간 이벤트 브로커(Kafka 등)는 현재 아키텍처에서 사용하지 않는다.


### ApplicationEvent가 실제로 유용한 경우
딱 한 가지 상황이 있습니다. 트랜잭션 커밋 후에 실행해야 할 때입니다.

```java
// 트랜잭션 안에서 직접 호출하면 문제 발생 가능
public void complete(...) {
    order.complete();
    orderRepository.save(order);      // ← 여기서 롤백되면?
    notificationService.send(order);  // ← 알림은 이미 나가버림
}

// @TransactionalEventListener 사용 시
// → DB 커밋 성공 확인 후에만 알림 발송 보장
```



---- 
백업

## 7. 서비스 정의

### 7-1. ProductOrderCommandService

| 메서드 | 기능 요구사항 | 설명 |
|---|---|---|
| createOrder | H001-0001 | 주문 + OrderSet + ProductOrderItem 일괄 생성 |
| addOrderSet | H001-0001 | 기존 주문에 OrderSet 추가 |
| addOrderItem | H001-0002 | OrderSet에 주문상품 추가. `ProductOrder.orderType=변경` 시 이미 item이 존재하면 예외 처리 |
| modifyOrder | H002-0001 | 주문 수정 (임시저장) |
| modifyOrderSet | H002-0001 | OrderSet 수정 (채널/결제/관계상품) |
| modifyOrderItem | H002-0002 | 주문상품 수정 (임시저장) |
| submitOrder | H003-0001 | 주문 처리 요청 → DRAFT → ACKNOWLEDGED. 처리 대기 상태로 전환 |
| processOrder | H003-0002 | 명시적 처리 시작 → ACKNOWLEDGED → IN_PROGRESS. 처리 모듈 오케스트레이션 위임 |
| deleteOrder | H008-0001 | DRAFT 상태 주문 물리 삭제. DRAFT 이외 상태에서 호출 시 409 |
| cancelOrder | H007-0001 | 주문 취소 → ProductOrder.cancel() |
| retryFailedItems | H006-0001 | 실패 item 재처리 요청 → ProductOrder.retryFailedItems() |
| registerItemResult | H004/H005 | 처리 결과 등록 → ProductOrder.registerItemResult() |
| reportCheckResult | H009-0001 | 외부 시스템 비동기 체크결과 수신. 실패 시 해당 item FAILED 전이 |
| saveProcessingHistory | H010-0001 | 주문상품 처리내역 저장 |

### 7-2. ProductOrderQueryService

| 메서드 | 기능 요구사항 | 설명 |
|---|---|---|
| search | R001-0001 | 복합 조건 다건 조회. null 필드는 조건 제외. POST /search API와 대응 |
| getOrderItemList | R002-0001 | 주문상품 목록 조회 |
| getOrderItemDetail | R003-0001 | 주문상품 상세 조회 (OrderSet 포함) |
| getProcessingHistory | R004-0001 | 주문상품 처리내역 조회 |
| getValidationResult | R005-0001 | 주문상품 체크결과 조회 |

### 7-3. 주문 자체 유효성 검증 설계

주문 도메인 내부 검증은 외부 체크모듈 호출과 별도로 **3계층**으로 구분한다.

| 계층 | 검증 유형 | 외부 의존 | 구현 위치 | 실패 응답 |
|---|---|---|---|---|
| **L1** | 필드 형식·필수값 | 없음 | `presentation/dto` — Jakarta Validation (`@NotBlank` 등) | 400 |
| **L2** | 도메인 불변 규칙 | 없음 | `domain/` Entity 메서드 (`validateForSubmit()` 등) | 400 / 409 |
| **L3** | 비즈니스 정책 규칙 | DB 조회 또는 타 모듈 | `application/validation/` — `OrderValidator` 구현체 | 422 |

#### L2 — 도메인 불변 규칙 (Entity 내부)

외부 의존 없이 객체 상태만으로 판단 가능한 규칙. 상태 전이 메서드 호출 시 내부에서 실행된다.

| 규칙 | 검증 메서드 | 에러 상수 |
|---|---|---|
| `customerId` 필수 | `validateForSubmit()` | `REQUIRED_CUSTOMER_ID` |
| `orderSets` 1개 이상 | `validateForSubmit()` | `REQUIRED_ORDER_SETS` |
| `orderType=변경` 시 item 단건 제약 | `validateForSubmit()` | `ORDER_ITEM_EXCEEDED_LIMIT` |
| `schedulingType=예약` 시 `reservationDate` 필수 | `validateForSubmit()` | `REQUIRED_RESERVATION_DATE` |

#### L3 — 비즈니스 정책 검증 (OrderValidator)

DB 조회 또는 타 모듈 호출이 필요한 검증. `OrderValidator` 인터페이스로 통일하고 Spring이 전체 목록을 주입한다.  
`ProductOrderCommandServiceImpl`에서 `order()` 값 오름차순으로 순차 실행한다.

```java
public interface OrderValidator {
    void validate(ProductOrder order);  // 실패 시 BusinessException
    int order();                         // 실행 순서 (낮을수록 먼저)
}
```

| 구현체 | order() | 검증 내용 | 의존 |
|---|---|---|---|
| `DuplicateOrderValidator` | 1 | 동일 고객·상품 ACKNOWLEDGED 이상 주문 중복 여부 | DB 조회 |
| `CustomerQualificationValidator` | 2 | 고객 자격·연령 제한·가입 가능 여부 | `ApiCustomerService` |
| `ProductPolicyValidator` | 3 | 상품 코드·요금제 유효성·판매 가능 여부 | `ApiProductCatalogService` |
| `ReservationRevalidator` | 4 | 예약 처리가능일 도래 시 조건 재확인 | DB + 타 모듈 |

> `ReservationRevalidator`는 `ReservationOrderHandler.validateAtExecution()` 에서도 재사용한다.

#### 3계층 처리 흐름

```
[요청 수신]
    │
    ▼
L1  ProductOrderReq (@Validated)
    → 형식·필수값 오류 시 즉시 400 반환
    │
    ▼
L3  OrderValidator[] (order 순서대로 실행)
    → 중복·자격·정책 위반 시 422 반환
    │
    ▼
L2  ProductOrder.submit() → validateForSubmit()
    → 도메인 불변 규칙 위반 시 400 / 409 반환
    │
    ▼
    상태 전이 + 오케스트레이션
```

---

## 8. 타 모듈 서비스 연동

주문 처리 중 타 모듈의 기능이 필요한 경우, 해당 모듈이 제공하는 `Api*Service` 인터페이스를 의존성 주입받아 직접 호출한다.  
각 외부 모듈은 `{module}-core-starter` 라이브러리를 통해 `Api*Service` 빈을 자동 등록하며,  
주문 모듈은 해당 라이브러리를 `build.gradle.kts`에 `implementation` 의존성으로 추가하여 사용한다.

### 8-1. 연동 대상 모듈 목록

| 인터페이스 | 역할 | 제공 모듈 |
|---|---|---|
| `ApiContractService` | 계약 생성/조회 요청 | 계약 모듈 |
| `ApiProductCatalogService` | 상품 유효성 확인, 상품 정보 조회 | 상품 카탈로그 모듈 |
| `ApiCustomerService` | 고객 정보 조회, 본인인증 확인 | 고객 모듈 |
| `ApiBillingService` | 청구/납부 계정 조회, 수납 처리 | 빌링 모듈 |
| `ApiNumberResourceService` | 번호자원 조회 및 할당 | 번호자원 모듈 |
| `ApiNotificationService` | 처리 결과 알림 발송 | 알림 모듈 |

### 8-2. 호출 방식

```java
// ProductOrderCommandServiceImpl 예시
@Service
@RequiredArgsConstructor
public class ProductOrderCommandServiceImpl implements ProductOrderCommandService {

    private final ApiContractService       apiContractService;      // 계약 모듈
    private final ApiProductCatalogService apiCatalogService;       // 카탈로그 모듈
    private final ApiCustomerService       apiCustomerService;      // 고객 모듈
    private final ApiBillingService        apiBillingService;       // 빌링 모듈
    private final ApiNumberResourceService apiNumberResourceService; // 번호자원 모듈
}
```

> 타 모듈 서비스는 `application/` 레이어에서만 호출한다. `domain/` 레이어는 외부 모듈에 의존하지 않는다.

---

## 9. API 설계 (TMF622 기준)

### 9-1. 엔드포인트

```
# 주문 CRUD
POST   /tmf-api/productOrderingManagement/v5/productOrder
POST   /tmf-api/productOrderingManagement/v5/productOrder/search
GET    /tmf-api/productOrderingManagement/v5/productOrder/{id}
PATCH  /tmf-api/productOrderingManagement/v5/productOrder/{id}
DELETE /tmf-api/productOrderingManagement/v5/productOrder/{id}

# 주문 상태 행위
POST   /tmf-api/productOrderingManagement/v5/productOrder/{id}/submit
POST   /tmf-api/productOrderingManagement/v5/cancelProductOrder
POST   /tmf-api/productOrderingManagement/v5/rejectProductOrder

# BSS 확장 API
POST   /tmf-api/productOrderingManagement/v5/productOrder/{id}/retry
GET    /tmf-api/productOrderingManagement/v5/productOrder/{id}/orderSet/{setId}/item/{itemId}/processingHistory
GET    /tmf-api/productOrderingManagement/v5/productOrder/{id}/orderSet/{setId}/validationResult
POST   /tmf-api/productOrderingManagement/v5/productOrder/{id}/orderSet/{setId}/item/{itemId}/result

# 이벤트 구독 (TMF630)
POST   /tmf-api/productOrderingManagement/v5/hub
DELETE /tmf-api/productOrderingManagement/v5/hub/{id}
```

### 9-2. 주문 다건 조회 Request Body

다건 조회는 `POST /productOrder/search`로 Request Body를 사용한다.  
null 필드는 조건에서 제외된다 (전체 null = 전체 조회).

```json
{
  "tenantId":       "테넌트 ID",
  "customerId":     "고객번호",
  "state":          "주문 상태 (DRAFT / ACKNOWLEDGED / IN_PROGRESS / COMPLETED / FAILED / PARTIAL / CANCELLED / REJECTED)",
  "orderType":      "주문 유형 (ProductOrder.orderType)",
  "schedulingType": "주문 시점 (즉시 / 예약 / 예약판매)"
}
```

### 9-3. 응답 JSON 구조 예시

#### 예시 1 — 홍길동 주문 (SET 2개)

```json
{
  "@type": "ProductOrder",
  "id": "ORD-20260423-0001",
  "state": "ACKNOWLEDGED",
  "orderType": "가입",
  "schedulingType": "즉시",
  "orderDate": "2026-04-23T10:00:00+09:00",
  "expiryDate": "2026-04-30T23:59:59+09:00",
  "relatedParty": [
    {
      "orderPartySeq": 1,
      "orderPartyClassCode": "명의고객",
      "customerId": "CUS-001",
      "customerContact": "010-9999-1234",
      "partyName": "홍길동",
      "partyPhone": "010-9999-1234",
      "customerTypeCode": "INDIVIDUAL"
    }
  ],
  "orderSet": [
    {
      "@type": "OrderSet",
      "setId": "SET-A",
      "setProcessingState": "PROCESSING",
      "productOrderItem": [
        {
          "id": "ITEM-001",
          "productType": "이동전화",
          "contractChangeCode": "NEW_SUBSCRIPTION",
          "contractId": null,
          "priority": 2,
          "productOffering": { "id": "PO-5G-PREMIER", "name": "5G 프리미어" },
          "itemCharacteristic": [
            { "name": "phoneNumber",   "value": "010-1234-5678" },
            { "name": "ratePlanCode",  "value": "5G_PREMIER_100" },
            { "name": "numberingType", "value": "신규" }
          ],
          "billingAccount": {
            "billingAccountId": "BA-20001",
            "paymentAccountId": "PA-30001",
            "billingType": "후불"
          },
          "numberResourceRef": [
            { "resourceType": "전화번호", "value": "010-1234-5678", "resourceId": "NR-010-1234-5678" },
            { "resourceType": "USIM",   "value": "8982010001234567890", "resourceId": "NR-USIM-0001" }
          ]
        },
        {
          "id": "ITEM-002",
          "productType": "이동전화",
          "contractChangeCode": "OPTION_SUBSCRIPTION",
          "contractId": null,
          "priority": 1,
          "productOffering": { "id": "PO-COMMIT-24", "name": "24개월 선택약정" },
          "itemCharacteristic": [
            { "name": "commitmentPeriod", "value": "24" },
            { "name": "discountRate",     "value": "25" }
          ]
        },
        {
          "id": "ITEM-003",
          "productType": "기기상품",
          "contractChangeCode": "DEVICE_PURCHASE",
          "contractId": null,
          "priority": 3,
          "productOffering": { "id": "PO-S25-256", "name": "갤럭시 S25 256GB" },
          "itemCharacteristic": [
            { "name": "deviceModelClassCode",    "value": "무선" },
            { "name": "deviceCategoryId",        "value": "SMARTPHONE" },
            { "name": "deviceModelId",           "value": "SM-S931N" },
            { "name": "deviceProvisionTypeCode", "value": "판매" }
          ],
          "place": [
            { "placeType": "배송주소", "addressId": "ADDR-9988" }
          ]
        }
      ],
      "channel": {
        "channelType": "INTERNAL",
        "channelCode": "T_WORLD",
        "effectiveDateType": "즉시",
        "effectiveDate": "2026-04-23T10:00:00+09:00"
      },
      "orderPrice": {
        "originalPrice": 1439000,
        "discountAmount": 320000,
        "finalPrice": 1119000,
        "paymentMethod": "삼성카드",
        "paymentType": "할부"
      },
      "relatedProductInfo": {
        "hasRelatedProduct": true,
        "relatedContractId": [],
        "changeDetail": "SET-B 인터넷 결합할인 월 10,000원 적용 예정"
      }
    },
    {
      "@type": "OrderSet",
      "setId": "SET-B",
      "setProcessingState": "ACTION_REQUIRED",
      "productOrderItem": [
        {
          "id": "ITEM-004",
          "productType": "유선상품",
          "contractChangeCode": "NEW_SUBSCRIPTION",
          "contractId": null,
          "priority": 1,
          "productOffering": { "id": "PO-GIGA-500", "name": "광랜 500M" },
          "itemCharacteristic": [
            { "name": "serviceType",     "value": "광랜" },
            { "name": "equipmentCode",   "value": "ONT-500" },
            { "name": "installSchedule", "value": "2026-04-28T14:00:00+09:00" }
          ],
          "place": [
            { "placeType": "설치주소", "addressId": "ADDR-7711" }
          ]
        }
      ],
      "channel": {
        "channelType": "INTERNAL",
        "channelCode": "CUSTOMER_CENTER",
        "effectiveDateType": "예약",
        "effectiveDate": "2026-04-28T14:00:00+09:00"
      },
      "orderPrice": {
        "originalPrice": 44000,
        "discountAmount": 10000,
        "finalPrice": 34000,
        "paymentMethod": "국민은행 자동이체",
        "paymentType": "일시불"
      },
      "relatedProductInfo": {
        "hasRelatedProduct": true,
        "relatedContractId": [],
        "changeDetail": "SET-A 이동전화 결합할인 월 10,000원 적용 예정"
      }
    }
  ]
}
```

---

#### 예시 2 — 기기상품 단독구매 (갤럭시 S25 256GB + 단말분실파손보험, 회선 미연결)

```json
{
  "@type": "ProductOrder",
  "id": "ORD-20260428-0001",
  "state": "ACKNOWLEDGED",
  "orderType": "가입",
  "schedulingType": "즉시",
  "orderDate": "2026-04-28T10:00:00+09:00",
  "expiryDate": "2026-05-05T23:59:59+09:00",
  "relatedParty": [
    {
      "orderPartySeq": 1,
      "orderPartyClassCode": "명의고객",
      "customerId": "CUS-100",
      "customerContact": "010-1111-2222",
      "partyName": "김철수",
      "partyPhone": "010-1111-2222",
      "customerTypeCode": "INDIVIDUAL"
    }
  ],
  "orderSet": [
    {
      "@type": "OrderSet",
      "setId": "SET-A",
      "setProcessingState": "PROCESSING",
      "productOrderItem": [
        {
          "id": "ITEM-001",
          "productType": "기기상품",
          "contractChangeCode": "DEVICE_PURCHASE",
          "contractId": null,
          "priority": 1,
          "productOffering": { "id": "PO-S25-256", "name": "갤럭시 S25 256GB" },
          "itemCharacteristic": [
            { "name": "deviceModelClassCode",    "value": "WIRELESS" },
            { "name": "deviceCategoryId",        "value": "SMARTPHONE" },
            { "name": "deviceModelId",           "value": "SM-S931N" },
            { "name": "deviceProvisionTypeCode", "value": "SALE" }
          ],
          "deviceRef": {
            "deviceModelClassCode": "WIRELESS",
            "deviceCategoryId": "SMARTPHONE",
            "deviceModelId": "SM-S931N",
            "deviceProvisionTypeCode": "SALE"
          },
          "itemRelationship": [
            { "relationshipType": "INSURANCE", "relatedItemId": "ITEM-002" }
          ],
          "billingAccount": {
            "billingAccountId": "BA-10001",
            "paymentAccountId": "PA-20001",
            "billingType": "후불"
          },
          "place": [
            {
              "placeType": "배송주소",
              "addressId": "ADDR-3344",
              "addressDetail": "101동 202호",
              "contactName": "김철수",
              "contactPhone": "010-1111-2222"
            }
          ]
        },
        {
          "id": "ITEM-002",
          "productType": "제휴상품",
          "contractChangeCode": "OPTION_SUBSCRIPTION",
          "contractId": null,
          "priority": 2,
          "productOffering": { "id": "PO-INS-DEVICE-001", "name": "단말분실파손보험" },
          "itemCharacteristic": [
            { "name": "partnerName",  "value": "삼성화재" },
            { "name": "serviceType",  "value": "단말보험" },
            { "name": "ratePlanCode", "value": "INS-DEVICE-STD" },
            { "name": "startDate",    "value": "2026-04-28" }
          ],
          "itemRelationship": [
            { "relationshipType": "DEVICE", "relatedItemId": "ITEM-001" }
          ]
        }
      ],
      "channel": {
        "channelType": "INTERNAL",
        "channelCode": "T_WORLD",
        "effectiveDateType": "즉시",
        "effectiveDate": "2026-04-28T10:00:00+09:00"
      },
      "orderPrice": {
        "originalPrice": 1489000,
        "discountAmount": 0,
        "finalPrice": 1489000,
        "paymentMethod": "신한카드",
        "paymentType": "할부"
      },
      "relatedProductInfo": {
        "hasRelatedProduct": false,
        "relatedContractId": [],
        "changeDetail": null
      }
    }
  ]
}
```
## 11. TMF622 표준 vs 확장 항목 요약

| 구분 | 항목 | 처리 방식 |
|---|---|---|
| TMF 표준 | ProductOrder, ProductOrderItem, RelatedParty, OrderRelationship | 표준 그대로 사용 |
| TMF 표준 | ProductOrderItem의 characteristic, place | 표준 그대로 사용 |
| TMF 확장 | OrderSet (계약대상상품·채널/결제/관계상품을 SET 단위로 보유) | 확장 엔티티 도입 |
| TMF 확장 | ProductOrder의 orderType (주문 유형) | ProductOrder 레벨 확장 |
| TMF 확장 | ProductOrderItem의 contractChangeCode, productType, contractId, validationResult | item 레벨 확장 |
| TMF 확장 | ProductOrderItem의 billingAccount (청구/납부 계정) | item 레벨 확장 — 후불 상품 시 존재 |
| TMF 확장 | ProductOrderItem의 oneTimePayment (일회성 수납) | item 레벨 확장 — 즉납 수납 시 존재 |
| TMF 확장 | ProductOrderItem의 numberResourceRef (번호자원 참조) | item 레벨 확장 — 이동전화·유선상품 |
| TMF 확장 | ProductOrderItem의 deviceRef (주문단말관계 — 단말모델구분·카테고리·모델·제공유형) | item 레벨 확장 — 기기상품·이동전화(단말 포함) |
| TMF 확장 | RelatedProductInfo (관계상품 정보) | OrderSet 내 확장 |
| TMF 확장 | RelatedParty 확장 (orderPartySeq, orderPartyClassCode, customerId, customerContact, partyRelationDetailCode, partyPhone, customerTypeCode) | 대리인·연락처 정보 통합, ContactInfo 대체 |
| TMF 확장 | OrderItemProcessingHistory (처리 단계 이력) | ProductOrderItem 내 확장 |
| TMF 확장 | tenantId, schedulingType, expiryDate | 필드 확장 |

---

## 12. 미결정 사항 및 후속 결정 필요 항목

| 항목 | 현황 | 결정 필요 내용 |
|---|---|---|
| 서비스 간 연동 방식 | 미정 | 이벤트(Kafka 등) vs 서비스 직접 호출 |
| SET 실패 처리 정책 | 미정 | Hard Bundle(전체 롤백) vs Soft Bundle(부분 처리 허용) |
| 예약 주문 트리거 | 미정 | DB Polling / Scheduler / 외부 이벤트 수신 방식 |
| 멀티테넌트 격리 수준 | 미정 | Row-level 필터 vs Schema 분리 |
| 체크결과 시점 | 미정 | 저장 후 조회 방식 vs PATCH 실시간 validation 응답 방식 |
| 주문 만료 자동 취소 | 미정 | Batch 처리 vs 조회 시점 상태 판단 방식 |
| SET 간 결합할인 연동 시점 | 미정 | 주문 완료 후 계약 생성 시 연동 vs 주문 처리 중 실시간 연동 |
| `partyRelationDetailCode` 코드값 | 미정 | 대리인-명의고객 간 관계 코드 정의 필요 (예: 부모/자녀/배우자/직원 등) |

---