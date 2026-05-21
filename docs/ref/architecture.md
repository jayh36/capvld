# 패키지 구조 명세

> 이 파일은 BE-SDK 기반 프로젝트의 **기본 참조 패키지 구조**를 정의합니다.
> 에이전트는 코드 생성 전 아래 우선순위에 따라 실제 적용할 구조를 확정합니다.

---

## 패키지 구조 확정 원칙

> **이 파일의 구조는 기본 참조 기준이며, BE-SDK가 생성한 실제 소스 구조가 우선합니다.**

```
[1순위] BE-SDK가 생성한 실제 소스 구조
           ↓ 불일치 발생 시
[2순위] 이 파일(architecture.md)의 기본 구조
```

### 에이전트 행동 절차

```
1. internal/src/main/java 하위 디렉토리 구조를 탐색 (function/ 하위 포함)
2. BE-SDK가 생성한 실제 basePackage / modulePackage / entityGroup / unit|composite 경로 파악
3. 실제 구조가 이 파일과 다르면 → 실제 구조 기준으로 코드 생성
4. 실제 구조와 이 파일이 일치하면 → 이 파일 기준으로 코드 생성
```

```bash
# 에이전트가 실행할 구조 탐색 명령
find internal/src/main/java -type d | sort
```

### 불일치 시 처리 규칙

| 항목 | 처리 방법 |
|------|-----------|
| basePackage 경로 다름 | 실제 소스의 basePackage 사용 |
| modulePackage 다름 | 실제 소스의 modulePackage 사용 |
| entityGroup 다름 | 실제 소스의 entityGroup 패키지명 사용 |
| 레이어 패키지명 다름 | 인접한 기존 파일의 패키지 선언 참조 |
| 신규 레이어 (biz 등 미생성) | 이 파일의 기본 구조 기준으로 생성 |

---

## BE-SDK 코드 생성 구조

### 핵심 개념

BE-SDK 코드 생성기는 테이블별 `entityGroup`과 `packageName`을 기준으로 코드를 생성합니다.

| 설정값 | 역할 | 예시 |
|--------|------|------|
| `packageName` | SDK config 템플릿: `{basePackage}.{modulePackage}.${module}.function.{entityGroup}` — `${module}`은 `internal`로 치환 | `com.skt.bss.nova.shr.common.platfrm.commoncritir.internal.function.commoncd` |
| `function` | packageName 내 고정 세그먼트 (`{modulePackage}.internal` 바로 하위) | `function` |
| `entityGroup` | packageName 내 테이블 그룹 세그먼트 | `commoncd`, `contractHistory` |
| `unit` | packageName 바로 하위 — BE-SDK가 G* 클래스 생성, Extension 클래스 개발자 구현 | `unit` |
| `composite` | packageName 바로 하위 — G* 생성 없음, 개발자가 전체 구현 | `composite` |
| `prefixGenerated` | Generated 클래스 접두어 | `GCommonCdDtl` |
| `prefixExtension` | Extension 클래스 접두어 | `CommonCdDtl` |

### Generated vs Extension

| 구분 | 출력 위치 | 클래스 형태 | 수정 여부 |
|------|-----------|-------------|-----------|
| **Generated** | `internal/build/generated/sources/generator/java/main/` | 추상 클래스 (`G{Entity}*`) — **unit만 생성** | **절대 수정 금지** — 재생성 시 초기화 |
| **Extension** | `internal/src/main/java/` | 구체 클래스 — unit은 G* 상속, composite은 독립 구현 | 수정 가능 |

---

## unit vs composite 비교

| 항목 | unit | composite |
|------|------|-----------|
| 대상 | 단일 entity (테이블 1개) | 복합 entity 집합 (테이블 N개) |
| G* 생성 | **있음** — BE-SDK가 자동 생성 | **없음** — 개발자가 처음부터 구현 |
| 개발자 구현 | G* 추상 클래스 상속하여 확장 | 인터페이스/클래스 직접 작성 |
| domain | `{Entity}Entity` extends `G{Entity}Row` | `{…}Model`, `{…}Dto` (순수 POJO) |
| 클래스 접두사 기준 | `prefixExtension` (entity 단위) | entityGroup 단위 (e.g., `CommonCd`) |

---

## 레이어별 역할 정의

| 레이어 패키지 | 역할 |
|---------------|------|
| `{modulePackage}.internal.function.{entityGroup}.unit.domain` | 엔티티. `{Entity}Entity` extends `G{Entity}Row` |
| `{modulePackage}.internal.function.{entityGroup}.unit.infra.dbmapper` | MyBatis Mapper. XML은 resources 동일 경로 |
| `{modulePackage}.internal.function.{entityGroup}.unit.contract` | 서비스 인터페이스 + In/Out DTO + DomainMapper |
| `{modulePackage}.internal.function.{entityGroup}.unit.application` | ServiceImpl. 기본 CRUD는 `G{Entity}ServiceImpl` 제공, 훅으로 확장 |
| `{modulePackage}.internal.function.{entityGroup}.unit.presentation` | Controller + Req/Res DTO + ContractMapper |
| `{modulePackage}.internal.function.{entityGroup}.composite.domain` | 복합 도메인 모델/DTO (G* 없음, 순수 POJO) |
| `{modulePackage}.internal.function.{entityGroup}.composite.infra.dbmapper` | 복합 쿼리 Mapper + XML |
| `{modulePackage}.internal.function.{entityGroup}.composite.contract` | 복합 서비스 인터페이스 + In/Out DTO |
| `{modulePackage}.internal.function.{entityGroup}.composite.application` | 복합 ServiceImpl (직접 구현) |
| `{modulePackage}.internal.function.{entityGroup}.composite.presentation` | 복합 Controller + Req/Res DTO |

---

## 상위 패키지 패턴

```
com.skt.bss.nova.{domain}.{component1}.{component2}
```

> 실제 `packageName` 설정값에서 `{modulePackage}.internal.function.{entityGroup}`을 제거한 부분이 basePackage입니다.

**실제 예시**
```
com.skt.bss.nova.shr.common.platfrm
              ^^^^  ^^^  ^^^^^^  ^^^^^^
              도메인  domain comp1   comp2

packageName = com.skt.bss.nova.shr.common.platfrm.commoncritir.internal.function.commoncd
              ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^  ^^^^^^^^^^^  ^^^^^^^^  ^^^^^^^^  ^^^^^^^^^
              basePackage                               modulePackage  fixed    fixed     entityGroup
```

---

## 개발 가능 범위 (nova-spec-kit 대상)

### 개발 금지 영역
- `internal/build/generated/...` 하위 모든 파일 (`G{Entity}*`) — 재생성 시 초기화됨

### 개발 가능 영역 A — unit Extension 클래스 수정

BE-SDK가 생성한 `G{Entity}*` 추상 클래스를 상속하는 Extension 클래스입니다.
패키지 경로: `{basePackage}.{modulePackage}.internal.function.{entityGroup}.unit.{layer}`

| 파일 | 가능한 작업 | 세부 패턴 문서 |
|------|-------------|----------------|
| `{Entity}ServiceImpl` | 라이프사이클 훅 오버라이드 (`beforeCreate` 등) | `.claude/rules/coding-pattern/application.md` |
| `{Entity}Controller` | 라이프사이클 훅 오버라이드 (`beforeCreate` 등) | `.claude/rules/coding-pattern/presentation.md` |
| `{Entity}Service` | `G{Entity}Service` 외 추가 메서드 선언 | `.claude/rules/coding-pattern/contract.md` |
| `{Entity}DomainMapper` | 변환 구현 추가 | `.claude/rules/coding-pattern/contract.md` |
| `{Entity}ContractMapper` | 변환 구현 추가 | `.claude/rules/coding-pattern/presentation.md` |
| `{Entity}Entity` | 비즈니스 메서드 추가 | `.claude/rules/coding-pattern/domain.md` |
| `{Entity}Mapper` + XML | 커스텀 쿼리 추가 | `.claude/rules/coding-pattern/infra.md` |

### 개발 가능 영역 B — composite 전체 구현

G* 생성 없이 개발자가 처음부터 작성하는 영역입니다.
패키지 경로: `{basePackage}.{modulePackage}.internal.function.{entityGroup}.composite.{layer}`

### 개발 가능 영역 C — biz / process / integration 신규 구현

기능 명세 기반으로 nova-spec-kit 에이전트가 신규 구현하는 레이어입니다.
unit의 `{Entity}Service` 인터페이스 또는 composite의 `{EntityGroup}Service` 인터페이스를 통해 CRUD를 호출합니다.
패키지 위치는 아래 **biz / process / integration 레이어** 섹션 참조.

---

## biz / process / integration 레이어

> nova-spec-kit 에이전트가 기능 명세 기반으로 구현하는 영역입니다.
> `basePackage` 바로 하위에 `biz`, `process`, `integration`으로 위치합니다.

### 패키지 위치

> 세 레이어 모두 동일한 하위 구조를 가집니다. `{Layer}`와 `{Name}`을 치환하세요.

```
com.skt.bss.nova.shr.common.platfrm/               ← basePackage
├── commoncritir/internal/function/...              ← BE-SDK 생성
│
└── {Layer}/                                        ← biz | process | integration
    ├── contract/
    │   ├── {Name}{LayerSuffix}Service.java
    │   └── dto/
    │       ├── {Name}{LayerSuffix}In.java
    │       └── {Name}{LayerSuffix}Out.java
    ├── application/
    │   └── {Name}{LayerSuffix}ServiceImpl.java
    ├── domain/
    ├── infra/dbmapper/
    └── presentation/
        ├── {Name}{LayerSuffix}Controller.java
        └── dto/
            ├── {Name}{LayerSuffix}Req.java
            └── {Name}{LayerSuffix}Res.java
```

| Layer | LayerSuffix | 비고 |
|-------|-------------|------|
| `biz` | `Biz` | 항상 필요 |
| `process` | (없음) | 외부 Call Activity가 있을 때만 |
| `integration` | (없음) | 외부 Call Activity가 있을 때만 |

> **에이전트 행동**: 실제 `internal/src/main/java` 구조를 탐색하여 기존 biz/process/integration 패키지명이 있으면 그 패턴을 따릅니다.

> **규칙**: 상위 레이어는 하위 레이어의 `contract` 인터페이스만 사용합니다. 구현체 직접 참조 금지.

---

> 클래스/파일 네이밍 규칙은 `.claude/docs/architecture-naming.md` 참조 (불확실할 때만 로드).
