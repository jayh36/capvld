# 설계 패턴 보고 스크립트

> 대상 패턴 4종: State Pattern (domain) · Validator Chain · Template Method · Strategy (application)

---

## 들어가며

설계 패턴은 두 레이어에 걸쳐 적용됩니다.

- **도메인 레이어**: State Pattern — 주문 상태 전이 규칙을 도메인 내부에 캡슐화
- **application 레이어**: Validator Chain · Template Method · Strategy — 검증·스케줄링·아이템 처리의 변동 축을 분리

---

## ⓪ State Pattern — `domain/statemachine/`

**변동 축: 주문 상태별 허용 이벤트 및 전이 규칙**

### 도입 목적

주문 상태는 9종(DRAFT / ACKNOWLEDGED / IN_PROGRESS / COMPLETED / FAILED / PARTIAL / CANCELLED / REJECTED)이며,  
각 상태마다 허용되는 이벤트가 다릅니다. 이를 서비스 레이어에서 조건문으로 처리하면 아래 문제가 발생합니다.

```java
// 나쁜 예 — 상태 분기 코드가 서비스 전반에 산재
if (order.getState() == DRAFT) {
    if (event == SUBMIT) { ... }
    else if (event == CANCEL) { ... }
} else if (order.getState() == ACKNOWLEDGED) { ... }
// 상태 추가 시 모든 분기를 수정해야 함
```

State Pattern은 **각 상태를 독립된 클래스로 분리**하여,  
상태 전이 규칙을 해당 상태 클래스 안에 완전히 캡슐화합니다.

### 구조

```
ProductOrderStateHandler (인터페이스)
  └── submit() / startProcess() / cancel() / reject()
      complete() / fail() / partialFail() / retryFailedItems()

상태 구현체 (각 클래스가 허용 이벤트만 구현, 나머지는 IllegalStateException)
  ├── DraftState         — submit · cancel 허용
  ├── AcknowledgedState  — startProcess · cancel · reject 허용
  ├── InProgressState    — complete · fail · partialFail 허용
  ├── FailedState        — retryFailedItems 허용
  ├── PartialState       — retryFailedItems 허용
  ├── CompletedState     — (터미널, 모든 이벤트 거부)
  ├── CancelledState     — (터미널, 모든 이벤트 거부)
  └── RejectedState      — (터미널, 모든 이벤트 거부)

ProductOrderStateMachine (조율자)
  └── ProductOrder에 현재 상태 핸들러를 주입하고 전이 실행
```

ProductOrderItem도 동일한 구조로 `OrderItemStateHandler` / `OrderItemStateMachine`을 별도 적용합니다.

### 이점

| 이점 | 설명 |
|---|---|
| **불법 전이 즉시 차단** | 허용되지 않는 이벤트 호출 시 `IllegalStateException` 발생 — 잘못된 전이가 런타임에 즉시 드러남 |
| **도메인 규칙 캡슐화** | 상태전이 매트릭스(§5-5)가 각 State 클래스에 1:1로 코드화 — 외부에서 `state` 직접 변경 불가 |
| **조건문 제거** | 서비스·컨트롤러에 상태 분기 코드가 없음 — 비즈니스 흐름 가독성 향상 |
| **OCP 준수** | 새 상태 추가 시 새 State 클래스만 추가. 기존 상태 클래스 무수정 |
| **단위 테스트 용이** | 각 상태 클래스를 독립적으로 테스트 가능 — 전이 규칙이 한 곳에 집중 |

---

## application/ 레이어 패턴

> 패키지: `internal/function/productorder/composite/application/`

주문 처리 로직은 **검증 → 스케줄링 → 아이템 처리** 세 단계로 나뉩니다.  
각 단계마다 서로 다른 변동 축이 존재하기 때문에, 독립적으로 확장할 수 있도록 세 가지 패턴을 적용했습니다.

---

## ① Validator Chain — `application/validation/`

**변동 축: 검증 시점 (생성 vs 제출) 및 검증 규칙의 추가·변경**

주문 검증은 두 시점으로 분리됩니다.

- **생성 시점** (`CreateOrderValidatorChain`): 요청 입력값 구조 검증.  
  필수 필드, 예약일자 유효성을 순서대로 확인합니다.

- **제출 시점** (`OrderValidatorChain`): 비즈니스 정책 검증.  
  중복 주문, 고객 가입 자격, 상품 정책, 변경 단건 제한을 순차 실행합니다.

각 Validator는 `order()` 값으로 실행 순서를 선언하고,  
Chain이 오름차순으로 순회하며 **fail-fast** 방식으로 처리합니다.  
새로운 검증 규칙이 필요하면 `CreateOrderValidator` 또는 `OrderValidator`를 구현한 클래스를 추가하기만 하면 됩니다.

```
CreateOrderValidatorChain
  order=1  RequiredFieldValidator        (customerId · orderType · 아이템 존재)
  order=2  ReservationDateValidator      (예약 주문 시 reservationDate 유효성)

OrderValidatorChain
  order=1  DuplicateOrderValidator       (중복 주문 차단)
  order=2  CustomerQualificationValidator(고객 가입 자격)
  order=3  ProductPolicyValidator        (상품 정책)
  order=4  ChangeOrderSingleItemValidator(변경 주문 단건 제한)
```

---

## ② Template Method — `application/scheduling/`

**변동 축: SchedulingType (즉시 / 예약 / 예약판매)**

주문 처리 흐름의 골격은 항상 동일합니다.  
다만 "지금 처리할 수 있는가"를 판단하는 조건만 스케줄링 유형마다 다릅니다.

추상 클래스 `OrderSchedulingHandler`가 `execute()` 안에 처리 순서를 고정합니다.

```
execute()  ← 골격 (변경 금지)
  1. validateAtExecution()   실행 시점 재검증 (예약 재확인 등)
  2. canExecuteNow()         ← 서브클래스 구현  (예약일 도래 여부)
  3. order.startProcess()    ACKNOWLEDGED → IN_PROGRESS 상태 전이
  4. dispatchItems()         OrderItemDispatcher → Processor 위임
  5. notifyResult()          처리 결과 통보
```

서브클래스는 `canExecuteNow()`만 재정의합니다.

- `ImmediateOrderHandler` — 항상 true, 즉시 처리
- `ReservationOrderHandler` — 처리가능일(reservationDate) 도래 여부 확인
- `ReservationSaleOrderHandler` — 예약판매 특화 정책 적용

새로운 스케줄링 유형이 추가되면 `OrderSchedulingHandler`를 상속한 클래스를 추가하면 됩니다.

---

## ③ Strategy — `application/processor/`

**변동 축: ProductType × ContractChangeCode 조합**

아이템별 실제 처리 로직은 상품 유형과 계약 변경 코드 조합에 따라 달라집니다.  
`OrderItemProcessor` 인터페이스의 `supports()` 메서드로 각 Processor가 자신의 처리 대상을 선언합니다.

```java
boolean supports(ProductType productType, ContractChangeCode code);
```

`OrderItemDispatcher`가 아이템마다 Processor 목록을 순회해 `supports()=true`인 것을 선택합니다.  
일치하는 Processor가 없으면 `DefaultOrderItemProcessor`(fallback)가 처리합니다.

각 Processor는 `AbstractOrderItemProcessor`를 상속해 처리 3단계를 구현합니다.

```
preProcess()   번호자원 예약, 사전 처리
doProcess()    핵심 계약 처리  ← 서브클래스 필수 구현
postProcess()  결과 등록 → order.registerItemResult() → evaluateAndUpdateState()
```

현재 구현체:

| Processor | 대상 |
|---|---|
| `MobileNewSubscriptionProcessor` | 이동전화 신규가입 — 번호 할당 · 계약 생성 |
| `MobileTerminationProcessor` | 이동전화 해지 — 위약금 · 환급 계산 |
| `WireNewSubscriptionProcessor` | 유선 신규가입 — 설치 일정 · 장비 배정 |
| `DefaultOrderItemProcessor` | fallback — 전용 Processor 없는 경우 |

새로운 상품 유형 처리가 필요하면 `AbstractOrderItemProcessor`를 상속한 클래스를 추가하고  
`supports()`에 조건을 선언하면 됩니다. 기존 코드 변경 없이 확장 가능합니다.

---

## 마무리

| 레이어 | 패턴 | 패키지 | 확장 방법 |
|---|---|---|---|
| domain | State Pattern | `statemachine/handler/` | State 구현 클래스 추가 |
| application | Validator Chain | `validation/` | Validator 구현 클래스 추가 + `order()` 선언 |
| application | Template Method | `scheduling/` | `OrderSchedulingHandler` 상속 + `canExecuteNow()` 구현 |
| application | Strategy | `processor/` | `AbstractOrderItemProcessor` 상속 + `supports()` 선언 |

네 패턴 모두 **기존 코드를 수정하지 않고 클래스 추가만으로** 확장됩니다.  
도메인 레이어부터 application 레이어까지 OCP(Open-Closed Principle)를 일관되게 적용한 결과입니다.
