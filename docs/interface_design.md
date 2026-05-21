# 차세대 BSS 주문 도메인 — 인터페이스 설계서 (API 명세)

> 기준 표준: TMF622 Product Ordering Management API v5  
> URI 스타일: 소문자 + 하이픈 + 복수형 (SKT NOVA REST API 가이드 준수)  
> 아키텍처: Service Based Architecture (SBA)  
> 작성일: 2026-04-30  
> 상태: 초안 (Draft v0.2)

---

## 목차

1. [문서 개요](#1-문서-개요)
2. [API 설계 원칙](#2-api-설계-원칙)
3. [공통 규약](#3-공통-규약)
4. [API 목록](#4-api-목록)
5. [API 상세 명세](#5-api-상세-명세)
6. [외부 연계 인터페이스 (Outbound)](#6-외부-연계-인터페이스-outbound)
7. [미결정 사항 (TBD)](#7-미결정-사항-tbd)

---

## 1. 문서 개요

### 1-1. 목적 및 범위

주문 생성·수정·처리요청·취소·결과등록 등 주문 생명주기 전반의 API 명세를 제공하며,  
내부 서비스(도메인 설계서)와 외부 호출자(채널 시스템, 처리 모듈) 사이의 계약서 역할을 한다.

**범위**

| 구분 | 포함 여부 | 비고 |
|---|---|---|
| 주문 CRUD API | O | 생성 / 조회 / 수정 |
| 주문 상태 행위 API | O | submit, cancel, retry |
| 사용자 인증/로그인 | X | 별도 인증(공통) 담당 |

### 1-2. 용어 정의

| 용어 | 정의 |
|---|---|
| ProductOrder | 주문 전체를 관리하는 최상위 집합체 (Aggregate Root) |
| OrderSet | 하나의 주문상품들의 묶음 단위 — 채널·결제·관계상품을 SET별로 독립 관리 |
| ProductOrderItem | OrderSet 내 개별 계약대상 상품 단위 |
| orderType | ProductOrder 레벨 업무 분류 (가입 / 변경 / 해지 등) |
| contractChangeCode | ProductOrderItem 레벨 상세 업무 코드 (신규가입 / 요금제변경 / 즉시해지 등) |
| DRAFT | 주문 임시저장 상태 — 수정 가능, 처리 미요청 |
| ACKNOWLEDGED | 처리 요청 완료 — 서명 완료, 수정 불가 |
| TMF622 | TM Forum Product Ordering Management API v5 표준 |
| ODA | TM Forum Open Digital Architecture |

### 1-3. 참조 문서

| 문서명 | 위치 |
|---|---|
| 차세대 BSS 주문 도메인 설계 정의서 | `docs/domain_design.md` |
| 기능 요구사항 정의서 | `docs/requrirements.md` |
| SKT NOVA REST API 설계 가이드 | `docs/REST_API_GUIDE.md` |
| TMF622 Product Ordering Management API v5 | TM Forum 공식 사이트 |


### 1-4. 변경 이력

| 버전 | 일자 | 변경 내용 | 작성자 |
|---|---|---|---|
| 0.1 | 2026-04-30 | 초안 작성 | - |
| 0.2 | 2026-04-30 | REST API 가이드 반영 — URI 하이픈·복수형, 에러 모델, 이벤트 구독 경로, 응답 구조 정합 | - |
| 0.3 | 2026-05-12 | DELETE API 추가, saveTemp 전체 필드 수정 확장, 다건 조회 GET→POST /search 변경, NORDE0014 추가, 에러 코드 체계 정합(NORDE0008) | - |
| 0.4 | 2026-05-13 | submitOrder/processOrder 분리 — POST /process API 신규 추가, NORDE0015 추가, §2-5 처리 흐름 반영 | - |
| 0.5 | 2026-05-19 | PATCH 수정 가능 필드 현행화 — SET 레벨(channel·order-price·related-product-info) 및 Item 레벨(place·billing-account·device-ref·item-characteristic·number-resource) 추가 | - |

---

## 2. 설계 원칙

### 2-1. Base URL 및 버전

```
/api/api/v1/product-ordering
```

| 구분 | 규칙 | 예시 |
|---|---|---|
| 경로 버전 | 최상위에 명시 | `/api/api/v1/product-ordering/product-orders` |
| 마이너 변경 | 헤더 협상 | `Accept: application/json; version=1.1` 또는 `X-API-Version: 1.1` |
| 폐기 | Deprecation / Sunset 헤더, 6개월 사전 공지 | `Sunset: 2027-04-30` |

### 2-2. URI 규칙 (NOVA REST API 가이드 준수)

| 규칙 | 내용 | 예시 |
|---|---|---|
| 표기법 | **소문자 + 하이픈 + 복수형** | `product-orders`, `order-items` |
| 도메인 세그먼트 | ODA 기능 컴포넌트명 | `product-ordering` |
| 단일 리소스 | `/{resource-plural}/{id}` | `/product-orders/{id}` |
| 하위 컬렉션 | `/{id}/{sub-resource-plural}` | `/product-orders/{id}/order-items` |
| 액션/상태 전이 | `POST /{id}/{action-name}` (하이픈, 콜론 지양) | `/product-orders/{id}/submit` |

> 경로는 소문자·하이픈으로 단순화하되, 응답 바디와 스키마의 리소스 타입은 TMF 표기(`@type: "ProductOrder"`)를 유지한다.

### 2-3. HTTP 메서드 규칙

| 메서드 | 용도 | 멱등성 | Content-Type |
|---|---|---|---|
| POST | 리소스 생성, 상태 행위 트리거 | X (Idempotency-Key로 보완) | `application/json` |
| GET | 리소스 조회 | O | - |
| PATCH | 리소스 부분 수정 (DRAFT 상태만 가능) | O | `application/merge-patch+json` |
| PUT | 전체 교체 (특정 하위 리소스) | O | `application/json` |

### 2-4. TMF622 확장 방식

| 확장 방식 | 대상 | 예시 |
|---|---|---|
| `@type` 필드 | 리소스 유형 명시 | `"@type": "ProductOrder"` |
| `item-characteristic[]` | 상품유형별 상세 속성 | `{"name": "phone-number", "value": "010-..."}` |

### 2-5. 처리 흐름 — 직접 호출 방식 (@Async)

주문 submit 이후 처리는 Long-running 작업(2초 초과 예상)이므로, 클라이언트에게는 202 Accepted를 즉시 반환하고 내부 처리는 `@Async` 기반 비동기로 진행한다.  
**서비스 간 통신은 이벤트 브로커 없이 모듈 의존성 기반 직접 호출 방식을 사용한다.**

#### 처리 흐름

```
[클라이언트]  POST /product-orders/{id}/submit
              → 202 Accepted 즉시 반환 (DRAFT → ACKNOWLEDGED 전이)

[클라이언트]  POST /product-orders/{id}/process   ← 명시적 처리 시작 요청
              → 202 Accepted 즉시 반환 (ACKNOWLEDGED → IN_PROGRESS 전이)

[내부 흐름]   ProductOrderOrchestration (@Async)
              │
              ├── 전체 성공 → COMPLETED 전이
              ├── 전체 실패 → FAILED 전이
              └── 일부 실패 → PARTIAL 전이

[클라이언트]  GET /product-orders/{id} 으로 현재 상태 확인
```


---

## 3. 공통 규약

### 3-1. 요청 공통 헤더

| 헤더명 | 필수 | 설명 | 예시 |
|---|---|---|---|
| `Authorization` | O | OAuth 2.1 Bearer JWT | `Bearer eyJhbGci...` |
| `X-Tenant-Id` | O | 테넌트 구분자 | `SKT` |
| `X-Correlation-Id` | O | 요청 추적 ID (UUIDv4) | `550e8400-e29b-41d4-a716-446655440000` |
| `Idempotency-Key` | 조건부 | 멱등 POST (주문 생성·submit) 중복 방지 | `idem-20260430-00001` |
| `Content-Type` | 조건부 | Body 있는 요청 시 필수 | `application/json` / `application/merge-patch+json` |
| `Accept` | - | 응답 형식 | `application/json` |
| `Accept-Language` | - | 응답 메시지 언어 | `ko-KR` (기본), `en-US` |

### 3-2. 응답 공통 구조

모든 응답은 `ApiResult<T>` 엔벨롭 패턴으로 반환한다.

| 필드 | 타입 | 설명 |
|---|---|---|
| `success` | Boolean | API 호출 성공 여부 |
| `code` | String | 메시지 코드 (성공 시 `NORDN0001`) |
| `message` | String | 메시지 텍스트 |
| `status` | Integer | HTTP 상태 코드 (Gateway 200 일괄처리 대비 body에도 표출) |
| `timestamp` | String (ISO 8601) | 응답 생성 시각 (`YYYY-MM-DDTHH:mm:ss±hh:mm`) |
| `traceId` | String | 요청 단위 추적 식별자 (OpenTelemetry) |
| `data` | Object \| Array \| null | 실제 페이로드 |

**성공 — 단건**
```json
{
  "success": true,
  "code": "NORDN0001",
  "message": "정상적으로 처리되었습니다.",
  "status": 200,
  "timestamp": "2026-04-30T10:00:00+09:00",
  "traceId": "550e8400e29b41d4a716446655440000",
  "data": {
    "@type": "ProductOrder",
    "id": "550e8400-e29b-41d4-a716-446655440001",
    "href": "/api/v1/product-ordering/product-orders/550e8400-e29b-41d4-a716-446655440001",
    "state": "DRAFT",
    ...
  }
}
```

**성공 — 페이징 목록**
```json
{
  "success": true,
  "code": "NORDN0001",
  "message": "정상적으로 처리되었습니다.",
  "status": 200,
  "timestamp": "2026-04-30T10:00:00+09:00",
  "traceId": "550e8400e29b41d4a716446655440000",
  "data": {
    "total": 157,
    "current": 1,
    "size": 20,
    "pages": 8,
    "records": [
      { "@type": "ProductOrder", "id": "550e8400-...", "state": "DRAFT" },
      ...
    ]
  }
}
```

**성공 — 결과 없음 (페이징)**
```json
{
  "success": true,
  "code": "NORDN0001",
  "message": "정상적으로 처리되었습니다.",
  "status": 200,
  "timestamp": "2026-04-30T10:00:00+09:00",
  "traceId": "550e8400e29b41d4a716446655440000",
  "data": {
    "total": 0,
    "current": 1,
    "size": 20,
    "pages": 0,
    "records": []
  }
}
```

### 3-3. 오류 응답 구조

ProblemDetail (RFC 9457) 기반으로 반환한다.

| 필드 | 타입 | 설명 |
|---|---|---|
| `type` | String | 오류 유형 URI (`urn:problem-type:{예외클래스}`) |
| `title` | String | 오류 요약 |
| `detail` | String | 오류 상세 메시지 |
| `instance` | String | 오류 발생 요청 경로 (URI Path) |
| `status` | Integer | HTTP 상태 코드 (4xx / 5xx) |
| `success` | Boolean | `false` 고정 |
| `code` | String | 메시지 코드 (`NORDE####`) |
| `message` | String | 메시지 텍스트 |
| `timestamp` | String (ISO 8601) | 오류 발생 시각 |
| `traceId` | String | 요청 단위 추적 식별자 |

```json
{
  "type": "urn:problem-type:com.skt.bss.nova.ord.pord.capvld.exception.BusinessException",
  "title": "Unprocessable Entity",
  "detail": "동일 고객의 동일 상품에 대한 ACKNOWLEDGED 상태 주문이 이미 존재합니다.",
  "instance": "/api/v1/product-ordering/product-orders",
  "status": 422,
  "success": false,
  "code": "NORDE0004",
  "message": "중복 주문이 존재합니다.",
  "timestamp": "2026-04-30T10:00:00+09:00",
  "traceId": "550e8400e29b41d4a716446655440000"
}
```

**에러 코드 체계** — `N(시스템) + ORD(도메인) + E/N(유형) + 0001(일련번호)` = 9자리

| 코드 | 메시지 상수 | 설명 | HTTP |
|---|---|---|---|
| `NORDE0001` | `REQUIRED_FIELD` | 필수 필드 누락 | 400 |
| `NORDE0002` | `ORDER_ITEM_EXCEEDED_LIMIT` | 변경 주문 item 2건 이상 | 400 |
| `NORDE0003` | `REQUIRED_RESERVATION_DATE` | 예약 주문 시 reservation-date 누락 | 400 |
| `NORDE0004` | `DUPLICATE_ORDER` | 중복 주문 | 422 |
| `NORDE0005` | `CUSTOMER_QUALIFICATION_NOT_MET` | 고객 자격 미충족 | 422 |
| `NORDE0006` | `MODIFICATION_NOT_ALLOWED_AFTER_ACKNOWLEDGE` | ACKNOWLEDGED 이후 수정 불가 | 409 |
| `NORDE0007` | `ORDER_VERSION_MISMATCH` | ETag 불일치 (낙관적 잠금 실패) | 412 |
| `NORDE0008` | `ORDER_NOT_FOUND` | 존재하지 않는 주문 | 404 |
| `NORDE0009` | `ORDER_ALREADY_ACKNOWLEDGED` | DRAFT 아닌 상태에서 submit 시도 | 409 |
| `NORDE0010` | `REQUIRED_SUBMIT_VALUES` | submit 필수값 검증 실패 | 422 |
| `NORDE0011` | `ORDER_CANCEL_NOT_ALLOWED_IN_PROGRESS` | IN_PROGRESS 이후 취소 불가 | 409 |
| `NORDE0012` | `ORDER_CANCEL_NOT_ALLOWED_AFTER_RESERVATION` | 예약 처리가능일 이후 취소 불가 | 409 |
| `NORDE0013` | `ORDER_RETRY_NOT_ALLOWED_STATE` | FAILED / PARTIAL 이외 상태에서 retry 불가 | 409 |
| `NORDE0014` | `DELETE_NOT_ALLOWED_STATE` | DRAFT 이외 상태에서 삭제 시도 | 409 |
| `NORDE0015` | `PROCESS_NOT_ALLOWED_STATE` | ACKNOWLEDGED 이외 상태에서 처리 시작 시도 | 409 |

### 3-4. HTTP 상태 코드

> Gateway에서 HTTP 상태를 200으로 일괄 처리할 수 있으므로, 실제 HTTP 상태 코드는 응답 바디의 `status` 필드에도 함께 표출한다.

| 코드 | 의미 | 사용 시점 |
|---|---|---|
| 200 OK | 성공 | GET, PATCH, PUT 성공 |
| 201 Created | 생성 성공 | POST 주문 생성 성공. 응답 헤더에 `Location` 포함 |
| 202 Accepted | 비동기 처리 수락 | submit, retry 등 Long-running 행위 트리거 |
| 204 No Content | 삭제 성공 | DELETE 주문 삭제 성공. 응답 바디 없음 |
| 400 Bad Request | 요청 형식 오류 | 필수 파라미터 누락, 타입 오류 |
| 401 Unauthorized | 인증 실패 | 토큰 없음·만료 |
| 403 Forbidden | 권한 없음 | 허용되지 않는 채널·스코프 |
| 404 Not Found | 리소스 없음 | 존재하지 않는 주문 ID |
| 409 Conflict | 상태 충돌 | 허용되지 않는 상태 전이 시도 |
| 412 Precondition Failed | ETag 불일치 | 낙관적 잠금 실패 |
| 422 Unprocessable Entity | 비즈니스 검증 실패 | 중복 주문, 자격 미충족 등 |
| 429 Too Many Requests | 레이트 리밋 초과 | 게이트웨이에서 표준화 |
| 500 Internal Server Error | 서버 오류 | 예상치 못한 내부 오류 |

---

## 4. API 목록

**Base Path**: `/api/v1/product-ordering`
**주문 (product-orders)**
| # | Method | URI | 기능 | 응답 코드 |
|---|---|---|---|---|
| 1 | POST | `/product-orders` | 주문 생성 (DRAFT) | 201 Created |
| 2 | POST | `/product-orders/search` | 주문 다건 조회 | 200 OK |
| 3 | GET | `/product-orders/{id}` | 주문 단건 조회 | 200 OK |
| 4 | PATCH | `/product-orders/{id}` | 주문 수정 (DRAFT 상태만) | 200 OK |
| 5 | POST | `/product-orders/{id}/submit` | 주문 접수 (DRAFT → ACKNOWLEDGED) | 202 Accepted |
| 6 | POST | `/product-orders/{id}/process` | 주문 처리 시작 (ACKNOWLEDGED → IN_PROGRESS) | 202 Accepted |
| 7 | POST | `/product-orders/{id}/cancel` | 주문 취소 | 200 OK |
| 8 | POST | `/product-orders/{id}/retry` | 실패 item 재처리 요청 | 202 Accepted |
| 9 | GET | `/product-orders/{id}/order-sets/{setId}/validation-result` | 주문상품 체크결과 조회 | 200 OK |
| 10 | DELETE | `/product-orders/{id}` | 주문 삭제 (DRAFT 상태만) | 204 No Content |

---

## 5. API 상세 명세

---

### 5-1. 주문 생성

| 항목 | 내용 |
|---|---|
| Method | POST |
| URI | `/api/v1/product-ordering/product-orders` |
| 기능 | 주문 생성 (DRAFT 상태로 저장) |
| 요구사항 | H001-0001 |
| 처리 방식 | 동기 (201 Created) |

#### 요청 스키마 (Request Body)

| 필드 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `@type` | String | O | `"ProductOrder"` 고정 |
| `order-type` | String | O | `가입` / `변경` / `해지·결제취소` / `일시정지` / `정지해제` / `이용권구매` |
| `scheduling-type` | String | O | `즉시` / `예약` / `예약판매` |
| `reservation-date` | Object | 조건부 | `scheduling-type`이 `예약`·`예약판매`일 때 필수 |
| `reservation-date.start-date` | String | 조건부 | 예약 처리 가능 시작일 (ISO 8601) |
| `reservation-date.end-date` | String | 조건부 | 예약판매 처리 가능 종료일 (ISO 8601) |
| `customer-id` | String | O | 명의고객 번호 |
| `related-party` | Array | O | 주문 관계자 목록 |
| `related-party[].order-party-seq` | Integer | O | 주문고객관계순번 |
| `related-party[].order-party-class-code` | String | O | `명의고객` / `법정대리인` / `실사용자` / `법인위임대리인` / `신청자` / `세금계산서사업자` |
| `related-party[].customer-id` | String | - | 고객번호 (비회원 시 null) |
| `related-party[].customer-contact` | String | - | 고객연락처 |
| `related-party[].party-relation-detail-code` | String | - | 고객관계상세구분코드 (코드값 미정 — TBD) |
| `related-party[].party-name` | String | O | 관계자명 |
| `related-party[].party-phone` | String | - | 관계자 연락전화번호 |
| `related-party[].customer-type-code` | String | O | `INDIVIDUAL` (개인) / `CORPORATION` (법인) |
| `order-set` | Array | O | SET 블록 목록 (1개 이상) |
| `order-set[].channel` | Object | O | 채널 및 적용 시점 |
| `order-set[].channel.channel-type` | String | O | `INTERNAL` / `EXTERNAL` |
| `order-set[].channel.channel-code` | String | O | `T_WORLD` / `T_GATE` / `B_WORLD` 등 |
| `order-set[].channel.effective-date-type` | String | O | `즉시` / `예약` |
| `order-set[].channel.effective-date` | String | 조건부 | `effective-date-type=예약` 시 필수 |
| `order-set[].order-price` | Object | - | 결제 정보 |
| `order-set[].order-price.original-price.amount` | Number | - | 정가 금액 |
| `order-set[].order-price.original-price.currency-code` | String | - | 통화 코드 (`KRW`) |
| `order-set[].order-price.discount-amount.amount` | Number | - | 할인 금액 |
| `order-set[].order-price.discount-amount.currency-code` | String | - | 통화 코드 (`KRW`) |
| `order-set[].order-price.final-price.amount` | Number | - | 실결제 금액 |
| `order-set[].order-price.final-price.currency-code` | String | - | 통화 코드 (`KRW`) |
| `order-set[].order-price.payment-method` | String | - | 카드 / 계좌이체 등 |
| `order-set[].order-price.payment-type` | String | - | `일시불` / `할부` |
| `order-set[].related-product-info` | Object | - | 관계상품 정보 |
| `order-set[].related-product-info.required` | Boolean | - | 관계상품 필요 여부 |
| `order-set[].related-product-info.contract-id` | String | 조건부 | 관계상품 계약 ID (`required=true` 시 필수) |
| `order-set[].related-product-info.change-detail` | String | - | 변화 상세 |
| `order-set[].product-order-item` | Array | O | 주문상품 목록 (1개 이상) |
| `order-set[].product-order-item[].contract-change-code` | String | O | ContractChangeCode (domain_design.md §6 참조) |
| `order-set[].product-order-item[].product-type` | String | O | `이동전화` / `기기상품` / `유선상품` / `기술상품` / `제휴상품` |
| `order-set[].product-order-item[].product-offering.id` | String | O | 주문 대상 상품 ID |
| `order-set[].product-order-item[].contract-id` | String | 조건부 | 변경·해지 시 기계약 번호 필수 |
| `order-set[].product-order-item[].item-characteristic` | Array | 조건부 | 상품유형별 필수 속성 |
| `order-set[].product-order-item[].item-characteristic[].name` | String | O | 속성명 (상품유형별 상이 — domain_design.md 참조) |
| `order-set[].product-order-item[].item-characteristic[].value` | String | O | 속성값 |
| `order-relationship` | Array | - | 연관 주문 정보 (복사·연계 주문 시) |
| `order-relationship[].relationship-type` | String | 조건부 | `COPY` / `RELATED` 등 |
| `order-relationship[].order-id` | String | 조건부 | 연관 주문 ID |
| `note` | Array\<String\> | - | 비고 |

> **PATCH 전용 추가 필드** — 주문 수정(`PATCH`) 시에만 사용 가능한 수정 가능 항목

**주문 레벨**

| 필드 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `customer-id` | String | - | 명의고객 번호 |
| `order-type` | String | - | 주문 유형 |
| `scheduling-type` | String | - | 처리 시점 유형 (`즉시` / `예약` / `예약판매`) |
| `reservation-date` | Object | 조건부 | `scheduling-type`이 `예약`·`예약판매`로 변경될 때 필수 |
| `reservation-date.start-date` | String | 조건부 | 예약 처리 가능 시작일 (ISO 8601) |
| `reservation-date.end-date` | String | 조건부 | 예약판매 처리 가능 종료일 (ISO 8601) |
| `related-party` | Array | - | 주문 관계자 목록 전체 교체 |
| `order-relationship` | Array | - | 연관 주문 관계 목록 전체 교체 |
| `order-relationship[].relationship-type` | String | 조건부 | 관계 유형 |
| `order-relationship[].related-order-id` | String | 조건부 | 연관 주문 ID |
| `note` | Array | - | 비고 목록 전체 교체 |
| `note[].author` | String | - | 작성자 |
| `note[].text` | String | O | 비고 내용 |

**SET 레벨** (`order-set[]` 내 수정 가능 항목)

| 필드 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `order-set[].channel` | Object | - | 채널 및 서비스 적용 시점 |
| `order-set[].channel.channel-code` | String | 조건부 | 채널 코드 (`T_WORLD` 등) |
| `order-set[].channel.channel-detail` | String | - | 채널 상세 |
| `order-set[].channel.requested-apply-date` | String | - | 서비스 적용 요청 일시 (ISO 8601) |
| `order-set[].order-price` | Object | - | 결제/환불 정보 |
| `order-set[].order-price.payment-method` | String | - | 결제 수단 |
| `order-set[].order-price.payment-type` | String | - | 결제 유형 |
| `order-set[].order-price.original-amount` | Number | - | 정가 금액 |
| `order-set[].order-price.discount-amount` | Number | - | 할인 금액 |
| `order-set[].order-price.actual-amount` | Number | - | 실결제 금액 (미입력 시 정가 - 할인 자동 계산) |
| `order-set[].related-product-info` | Object | - | 관계상품 정보 |
| `order-set[].related-product-info.required` | Boolean | - | 관계상품 필수 여부 |
| `order-set[].related-product-info.related-contract-id` | String | - | 관계 계약 번호 |
| `order-set[].related-product-info.change-detail` | String | - | 변경 상세 내용 |

**Item 레벨** (`product-order-item[]` 내 수정 가능 항목)

| 필드 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `product-order-item[].place[]` | Array | 조건부 | 배송/설치 주소 목록. 기기·유선상품 시 필요 |
| `product-order-item[].place[].role` | String | O | 주소 역할 (`배송` / `설치`) |
| `product-order-item[].place[].post-code` | String | - | 우편번호 |
| `product-order-item[].place[].street-address` | String | O | 도로명 주소 |
| `product-order-item[].place[].detail-address` | String | - | 상세 주소 |
| `product-order-item[].billing-account` | Object | 조건부 | 청구/납부 계정. 후불 상품 시 필요 |
| `product-order-item[].billing-account.id` | String | O | 청구계정 ID |
| `product-order-item[].billing-account.name` | String | - | 청구계정명 |
| `product-order-item[].billing-account.payment-method` | String | - | 납부 방법 |
| `product-order-item[].device-ref` | Object | 조건부 | 단말 정보. 기기상품·이동전화(단말 포함) 시 필요 |
| `product-order-item[].device-ref.device-type-code` | String | - | 단말 유형 코드 |
| `product-order-item[].device-ref.category-code` | String | - | 카테고리 코드 |
| `product-order-item[].device-ref.model-code` | String | O | 모델 코드 |
| `product-order-item[].device-ref.serial-number` | String | - | 일련번호 |
| `product-order-item[].device-ref.provisioning-type` | String | - | 개통 방식 |
| `product-order-item[].item-characteristic[]` | Array | 조건부 | 상품유형별 상세 속성 목록 |
| `product-order-item[].item-characteristic[].name` | String | O | 속성명 |
| `product-order-item[].item-characteristic[].value` | String | O | 속성값 |
| `product-order-item[].item-characteristic[].value-type` | String | - | 값 유형 (기본 `string`) |
| `product-order-item[].number-resource[]` | Array | 조건부 | 번호자원 목록. 이동전화·유선상품 시 필요 |
| `product-order-item[].number-resource[].resource-type` | String | O | 자원 유형 |
| `product-order-item[].number-resource[].number` | String | O | 번호 |
| `product-order-item[].number-resource[].usim-number` | String | - | USIM 번호 |

> null 또는 필드 미전송 시 해당 필드는 변경하지 않음 (Partial Update)

#### 비즈니스 규칙

- `order-type=변경`이면 전체 `product-order-item` 합산이 1건을 초과할 수 없다.
- `scheduling-type=예약`이면 `reservation-date.start-date`는 현재 시각 이후여야 한다.
- 동일 고객·동일 상품에 `ACKNOWLEDGED` 이상 상태의 주문이 존재하면 중복 주문으로 거부 (`422`).
- (추가옵션) 동일 `Idempotency-Key`로 재요청 시 기존 주문을 그대로 반환한다 (`201` 또는 `200`).

#### 요청 예시

```json
{
  "@type": "ProductOrder",
  "order-type": "가입",
  "scheduling-type": "즉시",
  "customer-id": "CUST-001",
  "related-party": [
    {
      "order-party-seq": 1,
      "order-party-class-code": "명의고객",
      "customer-id": "CUST-001",
      "party-name": "홍길동",
      "party-phone": "010-1234-5678",
      "customer-type-code": "INDIVIDUAL"
    }
  ],
  "order-set": [
    {
      "channel": {
        "channel-type": "INTERNAL",
        "channel-code": "T_WORLD",
        "effective-date-type": "즉시"
      },
      "product-order-item": [
        {
          "contract-change-code": "NEW_SUBSCRIPTION",
          "product-type": "이동전화",
          "product-offering": { "id": "PO-5G-PREMIER", "name": "5G 프리미어" },
          "item-characteristic": [
            { "name": "numbering-type", "value": "신규" },
            { "name": "rate-plan-code", "value": "5G_PREMIER_100" },
            { "name": "commitment-period", "value": "24" }
          ]
        }
      ]
    }
  ]
}
```

#### 응답 (201 Created)

```
Location: /api/v1/product-ordering/product-orders/550e8400-e29b-41d4-a716-446655440001
```
```json
{
  "success": true,
  "code": "NORDN0001",
  "message": "정상적으로 처리되었습니다.",
  "status": 201,
  "timestamp": "2026-04-30T10:00:00+09:00",
  "traceId": "550e8400e29b41d4a716446655440000",
  "data": {
    "@type": "ProductOrder",
    "id": "550e8400-e29b-41d4-a716-446655440001",
    "href": "/api/v1/product-ordering/product-orders/550e8400-e29b-41d4-a716-446655440001",
    "state": "DRAFT",
    "order-type": "가입",
    "scheduling-type": "즉시",
    "customer-id": "CUST-001",
    "created-date": "2026-04-30T10:00:00+09:00",
    "expiry-date": "2026-05-07T10:00:00+09:00",
    "related-party": [ ... ],
    "order-set": [ ... ]
  }
}
```

#### 오류 케이스

| HTTP | 에러 코드 | 메시지 상수 | 원인 |
|---|---|---|---|
| 400 | `NORDE0001` | `REQUIRED_FIELD` | 필수 필드 누락 |
| 400 | `NORDE0002` | `ORDER_ITEM_EXCEEDED_LIMIT` | `order-type=변경`인데 item 2건 이상 |
| 400 | `NORDE0003` | `REQUIRED_RESERVATION_DATE` | `scheduling-type=예약`인데 `reservation-date` 없음 |
| 422 | `NORDE0004` | `DUPLICATE_ORDER` | 중복 주문 |
| 422 | `NORDE0005` | `CUSTOMER_QUALIFICATION_NOT_MET` | 고객 자격 미충족 |

---

### 5-2. 주문 다건 조회

| 항목 | 내용 |
|---|---|
| Method | POST |
| URI | `/api/v1/product-ordering/product-orders/search` |
| 기능 | 조건 기반 주문 다건 조회 |
| 요구사항 | R001-0001 |
| 처리 방식 | 동기 (200 OK) |

> **GET 대신 POST를 사용하는 이유**  
> 복합 조건 검색 시 URL 길이 제한(약 2,048자)을 초과할 수 있고, 고객번호 등 민감 정보가  
> 서버 접근 로그에 평문으로 기록되는 문제를 방지하기 위해 POST Request Body를 사용한다.

#### 요청 스키마 (Request Body)

null 필드는 해당 조건을 무시합니다 (모든 필드 null이면 전체 조회).

| 필드 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `tenant-id` | String | - | 테넌트 ID |
| `customer-id` | String | - | 고객번호 |
| `state` | String | - | 주문 상태 (`DRAFT` / `ACKNOWLEDGED` / `IN_PROGRESS` / `COMPLETED` / `FAILED` / `PARTIAL` / `CANCELLED` / `REJECTED`) |
| `order-type` | String | - | 주문 유형 |
| `scheduling-type` | String | - | `즉시` / `예약` / `예약판매` |

#### 요청 예시

```json
{
  "customer-id": "CUST-001",
  "state": "DRAFT"
}
```

#### 응답 (200 OK)

```json
{
  "success": true,
  "code": "NORDN0001",
  "message": "정상적으로 처리되었습니다.",
  "status": 200,
  "timestamp": "2026-04-30T10:00:00+09:00",
  "traceId": "550e8400e29b41d4a716446655440000",
  "data": [
    {
      "@type": "ProductOrder",
      "id": "550e8400-e29b-41d4-a716-446655440001",
      "href": "/api/v1/product-ordering/product-orders/550e8400-e29b-41d4-a716-446655440001",
      "state": "DRAFT",
      "order-type": "가입",
      "customer-id": "CUST-001",
      "created-date": "2026-04-30T10:00:00+09:00"
    }
  ]
}
```

---

### 5-3. 주문 단건 조회

| 항목 | 내용 |
|---|---|
| Method | GET |
| URI | `/api/v1/product-ordering/product-orders/{id}` |
| 기능 | 주문 상세 조회 (OrderSet·ProductOrderItem 전체 포함) |
| 요구사항 | R003-0001 |

#### Path 파라미터

| 파라미터 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `id` | String (UUIDv4) | O | 주문 ID |

#### 쿼리 파라미터

| 파라미터 | 설명 |
|---|---|
| `fields` | 응답 필드 선택 |

#### 오류 케이스

| HTTP | 에러 코드 | 원인 |
|---|---|---|
| 404 | `NORDE0008` | 존재하지 않는 주문 ID |

---

### 5-4. 주문 수정

| 항목 | 내용 |
|---|---|
| Method | PATCH |
| URI | `/api/v1/product-ordering/product-orders/{id}` |
| 기능 | 주문 수정 (DRAFT 상태만 가능) |
| Content-Type | `application/merge-patch+json` |
| 요구사항 | H002-0001, H002-0002 |

#### 비즈니스 규칙

- `DRAFT` 상태에서만 수정 가능. `ACKNOWLEDGED` 이상 상태에서 호출 시 `409` 반환.
- 수정 후 Validation이 재수행된다.
- `ETag` 헤더를 이용한 낙관적 잠금을 지원한다. ETag 불일치 시 `412` 반환.

#### 오류 케이스

| HTTP | 에러 코드 | 메시지 상수 | 원인 |
|---|---|---|---|
| 409 | `NORDE0006` | `MODIFICATION_NOT_ALLOWED_AFTER_ACKNOWLEDGE` | DRAFT 아닌 상태에서 수정 시도 |
| 412 | `NORDE0007` | `ORDER_VERSION_MISMATCH` | ETag 불일치 (낙관적 잠금 실패) |
| 404 | `NORDE0008` | `ORDER_NOT_FOUND` | 존재하지 않는 주문 ID |

---

### 5-5. 주문 처리 요청 (Submit)

| 항목 | 내용 |
|---|---|
| Method | POST |
| URI | `/api/v1/product-ordering/product-orders/{id}/submit` |
| 기능 | 처리 요청 — DRAFT → ACKNOWLEDGED 전이. 서명 완료, 이후 수정 불가 |
| 요구사항 | H003-0001 |
| 처리 방식 | 비동기 (202 Accepted) |

#### 비즈니스 규칙

- 필수값(고객번호·채널·테넌트ID) 검증 후 전이.
- 전이 성공 시 모든 하위 `ProductOrderItem` 상태가 `ACKNOWLEDGED`로 전파.
- `DRAFT` 이외 상태에서 호출 시 `409` 반환.

#### 응답 (202 Accepted)

```json
{
  "success": true,
  "code": "NORDN0001",
  "message": "정상적으로 처리되었습니다.",
  "status": 202,
  "timestamp": "2026-04-30T10:00:00+09:00",
  "traceId": "550e8400e29b41d4a716446655440000",
  "data": {
    "@type": "ProductOrder",
    "id": "550e8400-e29b-41d4-a716-446655440001",
    "href": "/api/v1/product-ordering/product-orders/550e8400-e29b-41d4-a716-446655440001",
    "state": "ACKNOWLEDGED"
  }
}
```

#### 오류 케이스

| HTTP | 에러 코드 | 메시지 상수 | 원인 |
|---|---|---|---|
| 409 | `NORDE0009` | `ORDER_ALREADY_ACKNOWLEDGED` | DRAFT 아닌 상태에서 submit 시도 |
| 422 | `NORDE0010` | `REQUIRED_SUBMIT_VALUES` | 필수값 검증 실패 |

---

### 5-6. 주문 취소

| 항목 | 내용 |
|---|---|
| Method | POST |
| URI | `/api/v1/product-ordering/product-orders/{id}/cancel` |
| 기능 | 주문 취소 — DRAFT 또는 ACKNOWLEDGED 상태에서만 가능 |
| 요구사항 | H007-0001 |

#### 요청 스키마 (Request Body)

| 필드 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `cancellation-reason` | String | O | 취소 사유 |

#### 비즈니스 규칙

- `DRAFT`, `ACKNOWLEDGED` 상태에서만 취소 가능. `IN_PROGRESS` 이후 불가.
- 예약·예약판매 주문은 `reservation-date.start-date` 이전까지만 취소 가능.
- 취소 성공 시 모든 하위 `ProductOrderItem` 상태가 `CANCELLED`로 전파.

#### 응답 (200 OK)

```json
{
  "success": true,
  "code": "NORDN0001",
  "message": "정상적으로 처리되었습니다.",
  "status": 200,
  "timestamp": "2026-04-30T11:00:00+09:00",
  "traceId": "550e8400e29b41d4a716446655440000",
  "data": {
    "@type": "ProductOrder",
    "id": "550e8400-e29b-41d4-a716-446655440001",
    "state": "CANCELLED",
    "cancellation-date": "2026-04-30T11:00:00+09:00",
    "cancellation-reason": "고객 요청"
  }
}
```

#### 오류 케이스

| HTTP | 에러 코드 | 메시지 상수 | 원인 |
|---|---|---|---|
| 409 | `NORDE0011` | `ORDER_CANCEL_NOT_ALLOWED_IN_PROGRESS` | IN_PROGRESS 이후 취소 시도 |
| 409 | `NORDE0012` | `ORDER_CANCEL_NOT_ALLOWED_AFTER_RESERVATION` | 예약 처리가능일 이후 취소 시도 |
| 404 | `NORDE0008` | `ORDER_NOT_FOUND` | 존재하지 않는 주문 ID |

---

### 5-7. 실패 item 재처리 요청 (Retry)

| 항목 | 내용 |
|---|---|
| Method | POST |
| URI | `/api/v1/product-ordering/product-orders/{id}/retry` |
| 기능 | FAILED / PARTIAL 주문의 실패 item을 재처리 요청 |
| 요구사항 | H006-0001 |
| 처리 방식 | 비동기 (202 Accepted) |

#### 비즈니스 규칙

- `FAILED` 또는 `PARTIAL` 상태 주문에서만 호출 가능. 그 외 상태에서 호출 시 `409` 반환.
- `FAILED` 상태인 `ProductOrderItem`을 `ACKNOWLEDGED`로 초기화하고 주문을 `IN_PROGRESS`로 전이.
- 신규 주문을 생성하지 않으며, 동일 주문 내에서 재처리 오케스트레이션을 재시작한다.

#### 응답 (202 Accepted)

```json
{
  "success": true,
  "code": "NORDN0001",
  "message": "정상적으로 처리되었습니다.",
  "status": 202,
  "timestamp": "2026-04-30T10:00:00+09:00",
  "traceId": "550e8400e29b41d4a716446655440000",
  "data": {
    "@type": "ProductOrder",
    "id": "550e8400-e29b-41d4-a716-446655440001",
    "href": "/api/v1/product-ordering/product-orders/550e8400-e29b-41d4-a716-446655440001",
    "state": "IN_PROGRESS"
  }
}
```

#### 오류 케이스

| HTTP | 에러 코드 | 메시지 상수 | 원인 |
|---|---|---|---|
| 409 | `NORDE0013` | `ORDER_RETRY_NOT_ALLOWED_STATE` | FAILED / PARTIAL 이외 상태에서 retry 시도 |
| 404 | `NORDE0008` | `ORDER_NOT_FOUND` | 존재하지 않는 주문 ID |

---

### 5-8. 주문상품 체크결과 조회

| 항목 | 내용 |
|---|---|
| Method | GET |
| URI | `/api/v1/product-ordering/product-orders/{id}/order-sets/{setId}/validation-result` |
| 기능 | 주문상품 체크결과 조회 |
| 요구사항 | R005-0001 |

#### 응답 (200 OK)

```json
{
  "success": true,
  "code": "NORDN0001",
  "message": "정상적으로 처리되었습니다.",
  "status": 200,
  "timestamp": "2026-04-30T10:05:00+09:00",
  "traceId": "550e8400e29b41d4a716446655440000",
  "data": {
    "total": 2,
    "current": 1,
    "size": 20,
    "pages": 1,
    "records": [
      {
        "item-id": "550e8400-e29b-41d4-a716-item-001",
        "result-code": "OK",
        "checked-at": "2026-04-30T10:05:00+09:00",
        "details": []
      }
    ]
  }
}
```

---

### 5-9. 주문 삭제

| 항목 | 내용 |
|---|---|
| Method | DELETE |
| URI | `/api/v1/product-ordering/product-orders/{id}` |
| 기능 | DRAFT 상태 주문 물리 삭제 |
| 요구사항 | H008-0001 |
| 처리 방식 | 동기 (204 No Content) |

#### Path 파라미터

| 파라미터 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `id` | String (UUIDv4) | O | 주문 ID |

#### 비즈니스 규칙

- `DRAFT` 상태에서만 삭제 가능. `ACKNOWLEDGED` 이상 상태에서 호출 시 `409` 반환.
- 삭제는 물리적 제거(hard delete)이며, 이력이 남지 않는다. 이력 보존이 필요한 경우 `cancel()`을 사용한다.
- 삭제 성공 시 응답 바디 없이 `204 No Content`를 반환한다.

#### 응답 (204 No Content)

응답 바디 없음.

#### 오류 케이스

| HTTP | 에러 코드 | 메시지 상수 | 원인 |
|---|---|---|---|
| 409 | `NORDE0014` | `DELETE_NOT_ALLOWED_STATE` | DRAFT 이외 상태에서 삭제 시도 |
| 404 | `NORDE0008` | `ORDER_NOT_FOUND` | 존재하지 않는 주문 ID |

---

## 6. 외부 모듈 인터페이스

주문 도메인이 의존하는 타 모듈 서비스 목록이다. 모듈 의존성으로 추가된 서비스 빈을 직접 주입·호출한다 (HTTP 없음).

| 타 모듈 서비스 | 연계 대상 | 호출 시점 | 방식 | 관련 TMF |
|---|---|---|---|---|
| `ApiProductCatalogService` | 상품 카탈로그 서비스 | 주문 생성·수정 — 상품 유효성 확인 | 동기 직접 호출 (모듈 의존성) | TMF620 |
| `ApiCustomerService` | 고객 서비스 | 주문 생성 — 고객 자격·인증 확인 | 동기 직접 호출 (모듈 의존성) | TMF629 |
| `ApiContractService` | 계약 서비스 | submit 이후 계약 처리 위임 | 동기 직접 호출 (모듈 의존성) | TMF622 |
| `ApiBillingService` | 빌링 서비스 | 청구·납부 계정 조회, 수납 처리 | 동기 직접 호출 (모듈 의존성) | TMF678 |
| `ApiNumberResourceService` | 번호자원 서비스 | 이동전화·유선 가입 — 번호 할당 | 동기 직접 호출 (모듈 의존성) | TMF639 |
| `ApiNotificationService` | 알림 서비스 | COMPLETED / FAILED / CANCELLED 전이 시 고객 알림 | 동기 직접 호출 (모듈 의존성) | - |

> 각 서비스의 세부 인터페이스는 해당 도메인 설계서를 참조한다.

---



## 7. 미결정 사항 (TBD)

| # | 항목 | 내용 |
|---|---|---|
| 1 | `party-relation-detail-code` 코드값 | 대리인·명의고객 간 관계 구분 코드 목록 미정 |
| 2 | 외부 채널 OAuth scope 세부 정의 | IAM 시스템 설계서 확정 후 반영 필요 |
| 3 | Webhook 서명 방식 확정 | HMAC-SHA256 알고리즘·키 배포 방식 미정 |
| 4 | 게이트웨이 TMF 경로 리라이트 필요 여부 | 외부 파트너 TMF 표준 경로 요구 시 리버스 프록시 매핑 검토 |

