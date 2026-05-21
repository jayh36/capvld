# REST API URI 규칙

> 모든 에이전트는 API 엔드포인트 생성 시 이 규칙을 준수해야 합니다.

---

## 기본 표기 규칙

| 구분 | 규칙 | 예시 |
|------|------|------|
| URI 세그먼트 | kebab-case | `common-cd-group`, `order-item` |
| 메서드명 | camelCase | `processSomething`, `calculatePrice` |

---

## URI 기본 구조

```
/api/{version}/{component}/{module}/...
```

| 세그먼트 | 설명 | 예시 |
|----------|------|------|
| `{version}` | API 버전 | `v1`, `v2` |
| `{component}` | 컴포넌트명 | `order`, `payment` |
| `{module}` | 모듈명 | `backend`, `frontend` |

---

## 서비스 유형별 URI 패턴

### 1. Biz Service

```
[POST] /api/{version}/{component}/{module}/{business명}/{BizService-method명}
```

**예시**
```
[POST] /api/v1/order/backend/order-processing/calculateDiscount
```

---

### 2. Process Service (외부 Call Activity가 있을 때만)

```
[POST] /api/{version}/{component}/{module}/{process명}/{ProcessService-method명}
```

**예시**
```
[POST] /api/v1/payment/backend/payment-process/executePayment
```

---

### 3. Integration Service (외부 Call Activity가 있을 때만)

```
[POST] /api/{version}/{component}/{module}/{integration명}/{IntegrationService-method명}
```

**예시**
```
[POST] /api/v1/billing/backend/ebs-integration/syncInvoice
```

---

### 4. Entity Group CRUD (composite 기본 CRUD)

> BE-SDK 자동 생성 영역. 개발자가 직접 추가하지 않음.

#### URI 구조

| 유형 | 패턴 | 적용 |
|------|------|------|
| Entity Group + Entity | `/api/{version}/{component}/{module}/{entity-group}/{entity}` | 엔티티그룹에 하위 엔티티가 여럿 |
| Entity Group 단독 | `/api/{version}/{component}/{module}/{entity-group}` | 엔티티그룹이 단일 엔티티로 구성 |

> 아래 `{resource}`는 유형에 따라 `{entity-group}/{entity}` 또는 `{entity-group}` 으로 치환합니다.

#### CRUD 메서드 매핑

| 기능 | Method | URI | 비고 |
|------|--------|-----|------|
| 단건 조회 (QueryString PK) | GET | `/.../{resource}` | QueryString에 PK |
| 단건 조회 (단일 PK) | GET | `/.../{resource}/{id}` | |
| 단건 조회 (복합 PK) | GET | `/.../{resource}?param1=v1&param2=v2` | 복합 PK는 QueryParameter 사용 |
| 다건 조회 | POST | `/.../{resource}/search?param1=v1` | QueryParam 조합 가능 |
| 페이징 조회 | POST | `/.../{resource}/page?param1=v1` | SDK `PageInfo<T>` 반환 |
| 생성 | POST | `/.../{resource}` | |
| 수정 | PATCH | `/.../{resource}` | |
| 삭제 | DELETE | `/.../{resource}` | |
| 멀티 CUD | POST | `/.../{resource}/bulk` | |
| 태스크형 | POST | `/.../{resource}/{method명}` | 리소스 CRUD가 아닌 절차 수행 |

**예시 — Entity Group + Entity**
```
[GET]    /api/v1/order/backend/order-group/order-item          ← 단건 조회
[POST]   /api/v1/order/backend/order-group/order-item/search   ← 다건 조회
[POST]   /api/v1/order/backend/order-group/order-item          ← 생성
[POST]   /api/v1/order/backend/order-group/order-item/confirm  ← 태스크형
```

**예시 — Entity Group 단독**
```
[GET]    /api/v1/order/backend/order-group          ← 단건 조회
[POST]   /api/v1/order/backend/order-group/search   ← 다건 조회
[POST]   /api/v1/order/backend/order-group          ← 생성
[POST]   /api/v1/order/backend/order-group/approve  ← 태스크형
```

---

## Audit 필드

BE-SDK가 자동으로 주입하는 필드 4가지입니다. **CUD 요청/응답 DTO 및 쿼리(SQL)에 포함하지 않습니다.**

| 필드명 | 타입 | 설명 |
|--------|------|------|
| `firstRegistDtm` | `LocalDateTime` | 등록일시 — 최초 INSERT 시 자동 설정 |
| `firstRegistrId` | `String` | 등록자 ID — 최초 INSERT 시 자동 설정 |
| `finalChgDtm` | `LocalDateTime` | 수정일시 — UPDATE 시 자동 갱신 |
| `finalChgrId` | `String` | 수정자 ID — UPDATE 시 자동 갱신 |

> `AuditMetaObjectHandler`가 MyBatis Plus 레벨에서 자동 처리합니다. In/Out DTO, Req/Res DTO, XML 쿼리 모두 이 필드를 제외합니다.

---

## 페이징 응답 객체

페이징 조회(`/page`) 엔드포인트의 응답은 SDK의 `PageInfo<T>`를 사용합니다.

```java
// com.skt.bss.nova.nvp.be.sdk.platformkernel.foundation.page.PageInfo
record PageInfo<T>(
    long total,    // 전체 레코드 수
    long current,  // 현재 페이지 번호
    long size,     // 페이지 크기
    long pages,    // 총 페이지 수
    List<T> records // 현재 페이지 데이터
) {}
```

---

## URI 설계 체크리스트

- [ ] 세그먼트는 kebab-case (소문자 + 하이픈)
- [ ] 메서드명은 camelCase
- [ ] 조회는 GET, 생성/액션은 POST, 부분수정은 PATCH, 삭제는 DELETE
- [ ] 다건/페이징 조회는 POST + `/search` or `/page` suffix
- [ ] 멀티 CUD는 POST + `/bulk` suffix
- [ ] 태스크형(절차 수행)은 POST + `/{method명}` suffix
- [ ] Biz/Process/Integration은 서비스 유형별 URI 패턴 적용
- [ ] composite 기본 CRUD URI는 BE-SDK 생성 그대로 유지
