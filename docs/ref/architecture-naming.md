# 네이밍 규칙

> 클래스명·파일명이 불확실할 때만 로드합니다.

## Generated 클래스 (`G` 접두어 — 절대 수정 금지, unit만 존재)

| 구분 | 규칙 | 예시 (`prefixGenerated=GCommonCdDtl`) |
|------|------|---------------------------------------|
| 추상 Entity | `G{Entity}Row` | `GCommonCdDtlRow` |
| 추상 Mapper | `G{Entity}Mapper` | `GCommonCdDtlMapper` |
| 서비스 인터페이스 | `G{Entity}Service` | `GCommonCdDtlService` |
| 추상 ServiceImpl | `G{Entity}ServiceImpl` | `GCommonCdDtlServiceImpl` |
| 추상 Controller | `G{Entity}Controller` | `GCommonCdDtlController` |
| In DTO | `G{Entity}In` | `GCommonCdDtlIn` |
| Out DTO | `G{Entity}Out` | `GCommonCdDtlOut` |
| DomainMapper | `G{Entity}DomainMapper` | `GCommonCdDtlDomainMapper` |
| Req DTO | `G{Entity}Req` | `GCommonCdDtlReq` |
| Res DTO | `G{Entity}Res` | `GCommonCdDtlRes` |
| ContractMapper | `G{Entity}ContractMapper` | `GCommonCdDtlContractMapper` |

## unit Extension 클래스 (수정 가능, G* 상속)

| 구분 | 규칙 | 예시 (`prefixExtension=CommonCdDtl`) |
|------|------|--------------------------------------|
| Entity | `{Entity}Entity` | `CommonCdDtlEntity` |
| Mapper | `{Entity}Mapper` | `CommonCdDtlMapper` |
| 서비스 인터페이스 | `{Entity}Service` | `CommonCdDtlService` |
| ServiceImpl | `{Entity}ServiceImpl` | `CommonCdDtlServiceImpl` |
| Controller | `{Entity}Controller` | `CommonCdDtlController` |
| In DTO | `{Entity}In` | `CommonCdDtlIn` |
| Out DTO | `{Entity}Out` | `CommonCdDtlOut` |
| DomainMapper | `{Entity}DomainMapper` | `CommonCdDtlDomainMapper` |
| Req DTO | `{Entity}Req` | `CommonCdDtlReq` |
| Res DTO | `{Entity}Res` | `CommonCdDtlRes` |
| ContractMapper | `{Entity}ContractMapper` | `CommonCdDtlContractMapper` |

## composite 클래스 (G* 없음, entityGroup 단위 네이밍)

| 구분 | 규칙 | 예시 (`entityGroup=commoncd`) |
|------|------|-------------------------------|
| 서비스 인터페이스 | `{EntityGroup}Service` | `CommonCdService` |
| ServiceImpl | `{EntityGroup}ServiceImpl` | `CommonCdServiceImpl` |
| Controller | `{EntityGroup}Controller` | `CommonCdController` |
| In DTO | `{EntityGroup}In` | `CommonCdIn` |
| Out DTO | `{EntityGroup}Out` | `CommonCdOut` |
| DomainMapper | `{EntityGroup}DomainMapper` | `CommonCdDomainMapper` |
| Req DTO | `{EntityGroup}Req` | `CommonCdReq` |
| Res DTO | `{EntityGroup}Res` | `CommonCdRes` |
| ContractMapper | `{EntityGroup}ContractMapper` | `CommonCdContractMapper` |
| 도메인 모델 | `{…}Model` | `CommonCdModel` |
| 도메인 DTO | `{…}Dto` | `CommonCdDto` |

## Biz / Process / Integration 클래스 (nova-spec-kit 구현)

| 구분 | 규칙 | 예시 |
|------|------|------|
| Biz 서비스 인터페이스 | `{BizName}BizService` | `OrderDiscountBizService` |
| Biz ServiceImpl | `{BizName}BizServiceImpl` | `OrderDiscountBizServiceImpl` |
| Biz Controller | `{BizName}BizController` | `OrderDiscountBizController` |
| Biz In DTO | `{BizName}BizIn` | `OrderDiscountBizIn` |
| Biz Out DTO | `{BizName}BizOut` | `OrderDiscountBizOut` |
| Biz Req DTO | `{BizName}BizReq` | `OrderDiscountBizReq` |
| Biz Res DTO | `{BizName}BizRes` | `OrderDiscountBizRes` |
| Process 서비스 인터페이스 | `{ProcessName}Service` | `PaymentService` |
| Process ServiceImpl | `{ProcessName}ServiceImpl` | `PaymentServiceImpl` |
| Process Controller | `{ProcessName}Controller` | `PaymentController` |
| Integration 서비스 인터페이스 | `{IntegrationName}Service` | `BillingSystemService` |
| Integration ServiceImpl | `{IntegrationName}ServiceImpl` | `BillingSystemServiceImpl` |
| Integration Controller | `{IntegrationName}Controller` | `BillingSystemController` |
