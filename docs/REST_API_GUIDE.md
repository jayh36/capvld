“소문자 + 하이픈 + 복수형” URI 규칙과 ODA 기능 컴포넌트 기반 도메인 세그먼트를 반영한 표준 가이드 초안

---

## 1. 목적 및 범위

- 목적: SKT 차세대 BSS에서 일관된 URI 스타일과 설계 원칙을 확립하여 상호운용성, 가독성, 운영 안정성을 강화합니다.
- 범위:
  - ODA 기능 컴포넌트 기반 도메인 세그먼트 정의
  - “소문자 + 하이픈 + 복수형” URI 규칙
  - 리소스 모델링(eTOM/TAM 정합)
  - 메서드, 상태코드, 페이징, 필터링, 정렬
  - 표준 데이터 표현 및 오류 모델
  - 보안, 인증, 인가
  - 버전 관리, 폐기
  - 이벤트/비동기
  - OpenAPI 문서화
  - 품질, 성능, 테스트, 관측성
  - 배포, 릴리스, 호환성

---

## 2. 레퍼런스와 표준 정합

- TM Forum ODA: Customer, Product, Service, Resource, Party, Agreement, Billing, Revenue, Trouble Ticket 등
- TMF Open API: TMF620, TMF622, TMF629, TMF639, TMF641, TMF645, TMF688 등
- eTOM/TAM: L2C, P2R, C2M 프로세스 흐름 매핑
- OAS(OpenAPI 3.0/3.1), CloudEvents 1.0, HTTP/1.1/2

---

## 3. 도메인 및 리소스 모델링 원칙

- 도메인 세그먼트(ODA 기능 컴포넌트 기반):
  - 예: /customer-management, /product-catalog, /product-ordering, /service-ordering, /service-catalog, /service-inventory, /resource-inventory, /billing-management, /agreement-management, /party-management, /trouble-ticketing
- 리소스 명명 규칙:
  - 명사형, 복수형, 소문자, 하이픈 사용
  - 예: product-offerings, product-orders, customers, services, service-orders, resources, billing-accounts, agreements, parties, trouble-tickets
- 관계/하위 컬렉션:
  - /product-ordering/product-orders/{id}/order-items
  - /customer-management/customers/{id}/billing-accounts
- 식별자:
  - 서버 생성 불변 id(UUIDv4 권장)
  - external-id, 비즈니스 키는 보조 필드
- 공통 메타데이터:
  - href, last-update, lifecycle-status, valid-for(TimePeriod)
  - TMF 메타: @type, @baseType, @schemaLocation, @referredType
- 업데이트:
  - PATCH 중심(merge-patch+json), PUT은 전체 교체 시에만 사용

---

## 4. URI, 메서드, 쿼리 설계 규칙

- URI 스타일(강제):
  - 소문자 + 하이픈 + 복수형, 도메인/리소스/하위 컬렉션 모두 동일 규칙 적용
- 기본 패턴:
  - 컬렉션: /{domain}/{resource-plural}
  - 단일: /{domain}/{resource-plural}/{id}
  - 하위 컬렉션: /{domain}/{resource-plural}/{id}/{sub-resource-plural}
- 액션/상태 전이:
  - 표준 메서드로 상태 전이를 우선 모델링
  - 불가 시 POST /{id}/{action-name} 형태(하이픈 사용)
    - 예: POST /service-ordering/service-orders/{id}/cancel
- 페이징:
  - limit(default 20, max 200), offset
  - 응답 헤더 X-Total-Count 또는 바디 meta.total
- 필터/검색/정렬/필드 선택(소문자·하이픈):
  - ?status=active&customer-id=...&created-from=...&created-to=...
  - 부분 매칭: ?name-contains=fiber, ?external-id-startswith=SKT-
  - 정렬: ?sort=-created-date,name
  - 필드 선택: ?fields=id,name,status
- include(확장 최소화):
  - ?include=relations 허용하되 과도한 확장은 금지
- 예시 경로:
  - /product-catalog/product-offerings
  - /product-ordering/product-orders
  - /customer-management/customers
  - /service-catalog/service-specifications
  - /service-ordering/service-orders
  - /resource-inventory/resources
  - /billing-management/billing-accounts

---

## 5. 응답 형식 및 표준 헤더

- 콘텐츠 타입:
  - application/json; charset=utf-8
  - PATCH: application/merge-patch+json
- 표준 헤더:
  - 추적: X-Correlation-Id
  - 테넌트: X-Tenant-Id
  - 멱등: Idempotency-Key
  - 캐시: ETag, Last-Modified, Cache-Control
  - 버전: Accept 또는 X-API-Version
- 링크(HATEOAS) 권장:
  - self, related
- 국제화:
  - Accept-Language(ko-KR 기본, en-US 지원)

---

## 6. HTTP 상태코드 표준

- 성공: 200, 201(Location+href), 202, 204, 304
- 클라이언트 오류: 400, 401, 403, 404, 409, 412, 422, 429
- 서버/게이트웨이 오류: 500, 502, 503, 504

---

## 7. 표준 오류 응답 모델

- 구조:
  - @type="Error", code, reason, message, status, referenceError, details(field, issue, value), timestamp, correlationId
- 예시:
  - {  
      
    "@type": "Error",  
      
    "code": "CUST-VAL-001",  
      
    "reason": "Invalid field",  
      
    "message": "[customer.name](http://customer.name)은 필수입니다.",  
      
    "status": 400,  
      
    "details": [{"field":"name","issue":"required"}],  
      
    "correlationId": "b7c1...",  
      
    "timestamp": "2025-11-02T09:10:00Z"  
      
    }

---

## 8. 보안, 인증, 인가

- 전송 보안:
  - HTTPS 필수, 내부 서비스 간 mTLS 권장
- 인증:
  - OAuth 2.1/OpenID Connect 기반 JWT
  - 권장 클레임: sub, iss, aud, iat, exp, jti, scope, roles, tenantId
  - 키 회전(KID) 및 JWK 공개
- 인가:
  - RBAC + ABAC, 최소 권한 스코프(product.read 등)
- 비밀 관리:
  - AWS Secrets Manager/Parameter Store, 온프레미스 Vault
- 입력/플랫폼 보안:
  - JSON 스키마 검증, 인젝션 방지, 요청 본문 제한(예: 1MB)
- 감사/로깅:
  - PII 마스킹, 표준 감사 이벤트 정의

---

## 9. 버전 관리 및 폐기 정책

- 메이저 버전:
  - /v1/{domain}/{resource-plural}
- 마이너/패치:
  - Accept 헤더 또는 X-API-Version로 협상
- 폐기:
  - Deprecation/Sunset 헤더 제공, 최소 6개월 사전 공지와 이중 운영

---

## 10. 이벤트 및 비동기 처리

- 표준:
  - TMF Event 패턴 + CloudEvents 1.0
- 이벤트 필드:
  - id, source, type, specversion, subject, time, data(@type 포함)
- 채널:
  - HTTP Webhook, Kafka(MSK/온프레), SNS/SQS
- 구독 API:
  - /event-subscriptions (TMF688 정합)
  - 필터: event-type, resource-type, event-category
- 전달 보장:
  - at-least-once, idempotency-key를 통한 중복 처리
  - Webhook 시 서명 검증

---

## 11. OpenAPI 문서화 규칙

- 버전:
  - OpenAPI 3.0.3 이상(3.1 권장)
- 구성 요소:
  - info, servers, securitySchemes(oauth2, mTLS), tags(“TMF620 Product Catalog” 등), components/schemas
- 스키마 지침:
  - required, enum, format(uuid, date-time), pattern, min/max, readOnly/writeOnly
  - oneOf/anyOf/allOf로 상속/합성 모델링
- 예시/오류 사례:
  - 요청/응답/오류 샘플 필수
- 벤더 확장:
  - x-skt-uri-style: "lowercase-hyphen"
  - x-tmf-resource: "ProductOffering"
  - x-tmf-api: "TMF620"
- 자동 검증:
  - Spectral/Lint로 경로 케이스·하이픈·복수형 검사
  - Postman/Newman, RestAssured로 샘플 호출 테스트

---

## 12. 공통 데이터 계약

- 날짜·시간:
  - UTC ISO 8601, 예: 2025-11-02T09:10:00Z
- 금액/통화:
  - TMF Money(amount 문자열 기반 decimal, currencyCode ISO 4217)
- 주소:
  - TMF Address 스키마
- 식별자:
  - id(UUID), href(URL), external-id(string)
- 상태:
  - lifecycle-status enum("active","inactive","suspended","deleted")
- 목록 응답:
  - 권장: { "meta": {total, limit, offset}, "items": [...] }
  - 외부 정합 필요 시 TMF 배열 포맷은 게이트웨이 변환 고려

---

## 13. 성능, 확장성, 품질

- SLO:
  - p95 < 200ms(읽기), < 500ms(쓰기) 도메인별 명시
- 페이로드 최적화:
  - fields, gzip/deflate, ETag 캐시
- 레이트 리밋:
  - 게이트웨이에서 429 표준화, 헤더 안내
- 회복력:
  - 타임아웃, 재시도, Circuit Breaker(Resilience4j)
- 트랜잭션/일관성:
  - 분산 트랜잭션 회피, SAGA/Outbox 패턴 적용
- 관측성:
  - X-Correlation-Id, OpenTelemetry 트레이스, Prometheus 지표
- 테스트:
  - 계약 테스트(Pact), 회귀, 부하(k6/Gatling), 보안(OWASP ASVS/ZAP)

---

## 14. 개발 가이드(Spring Boot)

- 플랫폼:
  - Java 17+, Gradle/Maven
- 패키지 구조:
  - domain, application(service), infrastructure(adapter), api(controller)
- Controller 설계:
  - @RestController, @Validated, DTO 분리(Request/Response/Event)
  - 페이징 파라미터(limit/offset) 또는 Pageable 매핑
- 유효성 검증:
  - Bean Validation(@NotNull, @Size, @Pattern 등)
- 예외 처리:
  - @ControllerAdvice로 표준 오류 모델 매핑
- 보안:
  - Spring Security Resource Server(JWT), @PreAuthorize
  - mTLS는 Ingress/Gateway에서 처리
- 문서화:
  - springdoc-openapi, OpenAPI Customizer로 벤더 확장 주입
- 이벤트:
  - Kafka Template, Outbox + Debezium, CloudEvents 헤더 매핑

---

## 15. 배포, 환경, 호환성

- 환경 분리:
  - dev/stage/prod 및 on-prem/prod-onprem
- 게이트웨이:
  - NGINX/Kong/Apigee에서 라우팅, 인증, 레이트 리밋, 캐시
- 하이브리드 네트워킹:
  - PrivateLink/VPN/DirectConnect, DNS/Service Discovery(Consul/Eureka)
- 스키마 호환성:
  - 소비자 영향 평가, backward compatible 변경 우선
- 롤아웃:
  - Blue/Green, Canary, 기능 플래그

---

## 16. 샘플 API 사양 조각

- 상품 카탈로그 목록 조회
  - 요청:
    - GET /v1/product-catalog/product-offerings?lifecycle-status=active&limit=50&offset=0&fields=id,name,version
  - 200 응답:
    - {  
        
      "meta": {"total": 1234, "limit": 50, "offset": 0},  
        
      "items": [  
        
      {  
        
      "id": "7d3f8b5a-...-c2",  
      "href": "[https://api.skt.com/bss/v1/product-catalog/product-offerings/7d3f8b5a-](https://api.skt.com/bss/v1/product-catalog/product-offerings/7d3f8b5a- "새 창")...-c2",  
      "name": "5G Unlimited Plan",  
      "version": "2025.10",  
      "lifecycle-status": "active",  
      "@type": "ProductOffering"  
        
      }  
        
      ]  
        
      }
- 오류 예시(400):
  - {  
      
    "@type": "Error",  
      
    "code": "PROD-VAL-002",  
      
    "reason": "Invalid query parameter",  
      
    "message": "limit 값은 1~200 사이여야 합니다.",  
      
    "status": 400,  
      
    "correlationId": "b7c1..."  
      
    }

---

## 17. TMF Open API 매핑 가이드(URI 스타일 적용)

- Product Catalog(TMF620):
  - 리소스: ProductOffering, ProductSpecification, ProductOfferingPrice
  - 경로: /product-catalog/product-offerings, /product-catalog/product-specifications, /product-catalog/product-offering-prices
- Product Ordering(TMF622):
  - 리소스: ProductOrder, OrderItem
  - 경로: /product-ordering/product-orders, /product-ordering/product-orders/{id}/order-items
  - 액션: POST /product-ordering/product-orders/{id}/cancel
- Customer Management(TMF629):
  - /customer-management/customers, /customer-management/customers/{id}/billing-accounts
- Service Ordering/Inventory/Catalog(TMF641/638/639):
  - /service-ordering/service-orders
  - /service-catalog/service-specifications
  - /service-inventory/services, /resource-inventory/resources
- Trouble Ticket(TMF621):
  - /trouble-ticketing/trouble-tickets
- Event Subscription(TMF688):
  - /event-subscriptions
- 구현 원칙:
  - 경로는 소문자·하이픈·복수형
  - 바디/스키마의 리소스 타입은 TMF 표기 유지("@type":"ProductOffering", components.schemas.ProductOffering)
  - 벤더 확장: x-tmf-api, x-tmf-resource

---

## 18. 데이터 보호 및 컴플라이언스

- 개인정보(PII):
  - 최소 수집, 마스킹/암호화, 국내 법령 준수(개인정보보호법, 전기통신사업법)
- 로그/감사:
  - PII 최소 저장, 필요 시 암호화
- 규제 준수:
  - 과금/청구 데이터 무결성 및 보존기간 준수

---

## 19. 체크리스트(요약)

- URI는 “소문자 + 하이픈 + 복수형”, 도메인은 ODA 기능 컴포넌트 명 적용
- 필수 헤더(X-Correlation-Id 등) 처리
- 페이징/필터/정렬/필드 선택 규칙 준수
- 표준 오류 모델(@type="Error") 구현
- OAuth2.1 + JWT 인증/인가
- OAS 문서 최신화 및 린트 통과
- 이벤트 구독/발행 표준 준수
- 성능/관측성/보안 테스트 완료
- 버전/폐기 정책 준수

---

## 20. 부록: 설계 의사결정 가이드(URI 스타일 적용)

- 경로 충돌 방지:
  - “TMF 모델 ↔ 경로 표기” 사전을 운영하고 린트로 강제
- 액션 엔드포인트:
  - /{id}/{action-name} 하이픈 스타일, 콜론 표기 지양
- 멱등 POST:
  - 주문/결제 등에는 Idempotency-Key로 중복 방지
- 동기 vs 비동기:
  - 2초 초과 예상 처리: 202 Accepted + 작업 리소스, 완료 이벤트 통지
- 외부 호환성:
  - 필요한 경우 게이트웨이에서 TMF 샘플 경로와 내부 표준 경로 간 리라이트 매핑 제공

  ### NOVA REST API URI 정의 제안

- 기본 원칙(권장)
  - 소문자 + 하이픈(-) 표기, 복수형 사용
    - 예: /product-catalog/product-offerings, /product-ordering/product-orders
  - 이유:
    - 케이스 민감성 문제를 제거하여 운영 안정성 확보
    - 개발자 경험(DX)과 문서 가독성 향상
    - 게이트웨이/캐시/로거 등 도구의 일관성 유지
- TMF 정합성 유지 방안
  - 경로는 소문자-하이픈으로 단순화하되, 리소스 타입과 스키마에서는 TMF의 @type, 모델명(파스칼케이스)을 유지
    - 경로: /product-catalog/product-offerings
    - 응답 바디: "@type": "ProductOffering"
    - OpenAPI 스키마: components.schemas.ProductOffering
  - 벤더 확장에 원래 TMF 명칭 태깅
    - x-tmf-resource: "ProductOffering"
    - x-tmf-api: "TMF620"
- 도메인/네임스페이스 구조
  - 최상위 도메인 세그먼트는 ODA/기능 컴포넌트 기반으로 소문자-하이픈
    - 예: /customer-management, /product-catalog, /product-ordering, /service-ordering, /resource-inventory, /billing-management
  - 리소스는 명사 복수형, 하이픈
    - /customer-management/customers
    - /product-catalog/product-offerings
    - /product-ordering/product-orders
    - /service-ordering/service-orders
  - 하위 컬렉션/관계
    - /product-ordering/product-orders/{id}/order-items
    - /customer-management/customers/{id}/billing-accounts
- 액션/상태 전이
  - 리소스 상태 전이를 우선(표준 HTTP 메서드). 부득이한 커맨드는 콜론 대신 하이픈 액션 엔드포인트로 일관화
    - 권장: POST /service-ordering/service-orders/{id}/cancel
    - TMF 샘플의 /{id}:cancel 형태는 해석 도구마다 케이스가 다를 수 있으므로 지양
- 버전 부여
  - 경로 버전은 최상위에 명시, 소문자 유지
    - /v1/product-catalog/product-offerings
  - 마이너 변경은 헤더 네고(예: Accept 버전)로 처리
- 필터·페이징·정렬 파라미터
  - 소문자·하이픈 또는 스네이크 사용 중 하나로 통일(권장: 하이픈)
    - ?lifecycle-status=active&limit=50&offset=0&sort=-created-date
  - 연산자 표기는 점(.) 대신 명확한 접미사 규칙 또는 RSQL 같은 표준을 도입
    - 예: name.contains=5G, external-id.startswith=SKT-
    - 조직 룰로 한정된 연산자만 허용하고 문서화
- 리소스 이름 사전(용어 일관성)
  - TMF 모델명과 매핑된 “경로 표기명” 사전을 운영
    - ProductOffering → product-offerings
    - ProductSpecification → product-specifications
    - ProductOrder → product-orders
    - ServiceOrder → service-orders
  - 사전은 린트 검사에 포함하여 일관성 강제
- 예시 일괄 제안
  - GET /product-catalog/product-offerings
  - GET /product-catalog/product-offerings/{id}
  - POST /product-catalog/product-offerings
  - PATCH /product-catalog/product-offerings/{id}
  - GET /product-ordering/product-orders/{id}/order-items
  - POST /service-ordering/service-orders/{id}/cancel
- 문서화·도구 정합
  - OpenAPI의 tags에 TMF 번호 태깅: tags: ["TMF620 Product Catalog"]
  - components.schemas는 TMF 표기 유지: ProductOffering, ProductOrder 등
  - 스펙에 벤더 확장:
    - x-skt-uri-style: "lowercase-hyphen"
    - x-tmf-resource: "ProductOffering"
  - Spectral 등 린트 규칙으로 경로 케이스·하이픈 사용을 자동 검사
- 게이트웨이 호환성
  - 필요 시 게이트웨이에서 TMF 샘플 경로와 내부 경로 간 매핑을 제공
    - 외부 파트너가 TMF 샘플 경로를 기대할 경우 리버스 프록시 레벨에서 리라이트 규칙으로 호환성 확보

요약 제안

- 경로는 “소문자 + 하이픈 + 복수형”으로 통일하고, 도메인 세그먼트를 ODA 기능 컴포넌트 명으로 구성합니다.
- 바디와 스키마의 리소스 타입은 TMF의 카멜/파스칼 표기(@type, 스키마명)를 유지하여 표준 추적성을 확보합니다.
- 액션 엔드포인트는 /{id}/action-name 형태로 하이픈을 사용하고 콜론 표기는 지양합니다.
- 린트 규칙과 용어 사전을 운영하여 일관성을 자동으로 검증합니다.
- 외부 호환이 필요할 경우 게이트웨이에서 표준 경로와 TMF 경로 간 매핑을 제공합니다.