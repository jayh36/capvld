# 코딩 패턴

> BE-SDK 기반 Java/Spring Boot 프로젝트의 표준 코딩 패턴입니다.
> **nova-nvp-be-sdk 기준**. 상세 패턴은 아래 파일을 필요 시에만 로드하세요.

---

## 상세 패턴 파일 (path-scoped rules — 자동 로드)

`.claude/rules/coding-pattern/` 하위 파일은 path-scoped rule로 정의되어 있어
에이전트가 Nova 표준 경로 `**/function/**` 하위 src 파일에 접근하면 해당 레이어 패턴이 자동 주입됩니다.

---

## 네이밍 패턴

### 클래스/인터페이스 — unit (entity 단위, G* 상속)

| 유형 | 규칙 | 예시 |
|------|------|------|
| Service Interface | `{entity}Service` | `OrderService` |
| Service Impl | `{entity}ServiceImpl` | `OrderServiceImpl` |
| Controller | `{entity}Controller` | `OrderController` |
| ContractMapper | `{entity}ContractMapper` | `OrderContractMapper` |
| DomainMapper | `{entity}DomainMapper` | `OrderDomainMapper` |
| DB Mapper | `{entity}Mapper` | `OrderMapper` |
| Entity | `{entity}Entity` | `OrderEntity` |
| Req DTO | `{entity}Req` | `OrderReq` |
| Res DTO | `{entity}Res` | `OrderRes` |
| In DTO | `{entity}In` | `OrderIn` |
| Out DTO | `{entity}Out` | `OrderOut` |

### 클래스/인터페이스 — composite (entityGroup 단위, G* 없음)

| 유형 | 규칙 | 예시 |
|------|------|------|
| Service Interface | `{entityGroup}Service` | `CommonCdService` |
| Service Impl | `{entityGroup}ServiceImpl` | `CommonCdServiceImpl` |
| Controller | `{entityGroup}Controller` | `CommonCdController` |
| ContractMapper | `{entityGroup}ContractMapper` | `CommonCdContractMapper` |
| DomainMapper | `{entityGroup}DomainMapper` | `CommonCdDomainMapper` |
| DB Mapper | `{entityGroup}Mapper` | `CommonCdMapper` |
| 도메인 모델 | `{entityGroup}Model` | `CommonCdModel` |
| 도메인 DTO | `{entityGroup}Dto` | `CommonCdDto` |
| Req DTO | `{entityGroup}Req` | `CommonCdReq` |
| Res DTO | `{entityGroup}Res` | `CommonCdRes` |
| In DTO | `{entityGroup}In` | `CommonCdIn` |
| Out DTO | `{entityGroup}Out` | `CommonCdOut` |

### 필드명 (camelCase)

| DB 컬럼 | Java 필드 |
|---------|----------|
| `ORDR_ID` | `ordrId` |
| `FIRST_REGIST_DTM` | `firstRegistDtm` |
| `FINAL_CHG_DTM` | `finalChgDtm` |

### 메서드명

| 역할 | 규칙 | 예시 |
|------|------|------|
| 조회 | `get{By조건}`, `find{조건}`, `search` | `getByOrderId`, `findByStatus` |
| 생성 | `create`, `register` | `createOrder` |
| 수정 | `update`, `modify` | `updateOrderStatus` |
| 삭제 | `delete`, `cancel` | `cancelOrder` |
| 계산 | `calculate`, `compute` | `calculateDiscount` |

---

## 금지 패턴

| 금지 | 대체 |
|------|------|
| `@Autowired` 필드 주입 | `@RequiredArgsConstructor` + `final` 또는 생성자 주입 |
| `System.out.println` | `@Slf4j` + `log.info/debug/error/warn` |
| SQL 파라미터 `${}` | `#{}` 만 사용 (SQL Injection 방지) |
| `RestTemplate` | BE-SDK가 제공하는 HTTP Client 방식 사용 |
| `biz/process/integration`에서 `unit/composite` 내부 구현 직접 접근 | `contract` 인터페이스만 사용 (ServiceImpl 직접 참조 금지) |
| 신규 의존성 임의 추가 | 개발자 확인 후 `build.gradle.kts`에 추가 요청 |
| `RuntimeException` 직접 throw | `BusinessException` 사용 |
| `new BusinessException(...)` | `BusinessException.of(...)` 빌더 패턴 사용 |
