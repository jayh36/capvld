# Nova SHR Common Platform — AI Agent 프로젝트 생성 가이드

> **목적**: 이 문서는 `nova-shr-common-platfrm` 프로젝트와 동일한 아키텍처로 새로운 모듈 프로젝트를 생성할 때 AI Agent에게 전달하는 완전한 가이드입니다. 기존 프로젝트를 분석한 결과를 바탕으로 작성되었습니다.

---

## 1. 프로젝트 개요

### 네이밍 규칙 (프로젝트 레벨)

```
rootProject.name = "nova-{도메인}-{컴포넌트}-{업무그룹}"
```

| 구성요소   | 기존 값             | 설명                   |
|-----------|---------------------|------------------------|
| 도메인     | `shr`               | Shared (공유)          |
| 컴포넌트   | `common`            | Common                 |
| 업무그룹   | `platfrm`           | Platform               |

새 프로젝트 생성 시 위 패턴을 따라 프로젝트명을 결정한 후 이 가이드의 모든 `nova-shr-common-platfrm` 및 하위 패키지명을 새 프로젝트명으로 치환합니다.

---

## 2. 모듈 구성 (5개 모듈)

```
{project-root}/
├── boot/                                         # Spring Boot 실행 모듈
├── internal/                                     # 핵심 비즈니스 로직
├── shared-{bizgroup}-api/                        # 공개 API 계약 (인터페이스 + DTO)
├── shared-{bizgroup}-core/                       # API → Internal 연결 프록시
└── library/
    └── nova-{domain}-{component}-{biz}-core-starter/  # Spring Boot Auto-Configuration 라이브러리
```

> **{bizgroup}** 예시: `commoncritr` (Common Criteria 의미)

---

## 3. Gradle 빌드 설정

### 3-1. `gradle.properties`

```properties
novaSdkVersion=0.150.0-SNAPSHOT
```

### 3-2. `settings.gradle.kts`

```kotlin
pluginManagement {
    plugins {
        id("com.skt.bss.nova.ncp.be.sdk.devtooling.plugin.conventions.repositories") version providers.gradleProperty("novaSdkVersion").get()
    }
}

plugins {
    id("com.skt.bss.nova.ncp.be.sdk.devtooling.plugin.conventions.repositories")
}

dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            version("nova-be-sdk", providers.gradleProperty("novaSdkVersion").get())
        }
    }
}

rootProject.name = "nova-shr-common-platfrm"   // ← 신규 프로젝트명으로 변경
include("boot")
include("internal")
include("shared-commoncritr-api")               // ← {bizgroup} 변경
include("shared-commoncritr-core")              // ← {bizgroup} 변경
include("library:nova-shr-common-platfrm-core-starter")  // ← 전체 변경
```

### 3-3. 루트 `build.gradle.kts`

```kotlin
val sdkBom                = libs.nova.be.sdk.bom
val lombok                = libs.lombok
val junitBom              = libs.junit.bom
val junitJupiter          = libs.junit.jupiter
val junitPlatformLauncher = libs.junit.platform.launcher
val commonsLang3          = libs.commons.lang3
val slf4jApi              = libs.slf4j.api

allprojects {
    group   = "com.skt.bss.nova"
    version = "1.0.0-SNAPSHOT"

    configurations.all {
        resolutionStrategy {
            cacheChangingModulesFor(0, "seconds")
            cacheDynamicVersionsFor(0, "seconds")
        }
    }
}

subprojects {
    apply(plugin = "java-library")

    dependencies {
        add("implementation",        platform(sdkBom))
        add("compileOnly",           platform(sdkBom))
        add("annotationProcessor",   platform(sdkBom))
        add("testCompileOnly",       platform(sdkBom))
        add("testAnnotationProcessor", platform(sdkBom))

        add("compileOnly",           lombok)
        add("annotationProcessor",   lombok)
        add("testCompileOnly",       lombok)
        add("testAnnotationProcessor", lombok)

        add("testImplementation",    platform(junitBom))
        add("testImplementation",    junitJupiter)
        add("testRuntimeOnly",       junitPlatformLauncher)

        add("implementation",        commonsLang3)
        add("implementation",        slf4jApi)
    }
}
```

### 3-4. 각 모듈 `build.gradle.kts`

#### `boot/build.gradle.kts`
```kotlin
plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dep.mgmt)
    alias(libs.plugins.nova.be.sdk.codegen)
}

base {
    archivesName.set(rootProject.name + "-boot")
}

dependencies {
    implementation(libs.nova.be.sdk.techplatform.starter)
    implementation(libs.nova.be.sdk.platformkernel.starter)

    implementation(project(":internal"))

    implementation(libs.spring.boot.web)
    implementation(libs.spring.boot.security)

    implementation(libs.mybatis.plus.starter)
    implementation(libs.mybatis.jsqlparser)
    runtimeOnly(libs.postgresql)
    runtimeOnly(libs.ojdbc)
    runtimeOnly(libs.orai18n)

    implementation(libs.p6spy)
    implementation(libs.springdoc.webmvc)
    implementation(libs.jetbrains.annotations)
    implementation(libs.spring.boot.opentelemetry)
}
```

#### `internal/build.gradle.kts`
```kotlin
plugins {
    alias(libs.plugins.nova.be.sdk.conventions.publish)
}

dependencies {
    implementation(libs.nova.be.sdk.techplatform.starter)
    implementation(libs.nova.be.sdk.platformkernel.starter)
    implementation(libs.model.mapper)
    implementation(libs.spring.boot.web)
    implementation(libs.mybatis.plus.starter)
    implementation(libs.springdoc.webmvc)
    implementation(libs.mapstruct)
    annotationProcessor(libs.mapstruct.processor)
}

sourceSets {
    main {
        java {
            srcDir("build/generated/sources/generator/java/main")
        }
    }
}
```

#### `shared-{bizgroup}-api/build.gradle.kts`
```kotlin
plugins {
    alias(libs.plugins.nova.be.sdk.conventions.publish)
}

dependencies {
    implementation(libs.nova.be.sdk.techplatform.starter)
    implementation(libs.nova.be.sdk.platformkernel.starter)
    api(libs.mybatis.plus.core)
    api(libs.jakarta.validation.api)
}
```

#### `shared-{bizgroup}-core/build.gradle.kts`
```kotlin
plugins {
    alias(libs.plugins.nova.be.sdk.conventions.publish)
}

dependencies {
    implementation(libs.nova.be.sdk.techplatform.starter)
    implementation(libs.nova.be.sdk.platformkernel.starter)
    implementation(project(":shared-{bizgroup}-api"))
    implementation(project(":internal"))
    implementation(libs.spring.boot.starter)
}
```

#### `library/nova-{domain}-{component}-{biz}-core-starter/build.gradle.kts`
```kotlin
plugins {
    alias(libs.plugins.nova.be.sdk.conventions.publish)
}

dependencies {
    api(project(":shared-{bizgroup}-api"))
    implementation(project(":shared-{bizgroup}-core"))
    compileOnly(libs.spring.boot.autoconfigure)
}
```

---

## 4. 패키지 네이밍 규칙

### 기본 패키지 루트

```
com.skt.bss.nova.{domain}.{component}.{biz}
```

예: `com.skt.bss.nova.shr.common.platfrm`

### 모듈별 패키지 패턴

| 모듈                      | 패키지 패턴 |
|--------------------------|-------------|
| `boot`                   | `com.skt.bss.nova.shr.common.platfrm` |
| `internal`               | `com.skt.bss.nova.shr.common.platfrm.{bizgroup}.internal.function.{feature}` |
| `shared-{bizgroup}-api`  | `com.skt.bss.nova.shr.common.platfrm.{bizgroup}.api.function.{feature}` |
| `shared-{bizgroup}-core` | `com.skt.bss.nova.shr.common.platfrm.{bizgroup}.core.function.{feature}` |
| `core-starter`           | `com.skt.bss.nova.shr.common.platfrm.autoconfigure` |

예: `{bizgroup}` = `commoncritr`, `{feature}` = `commoncd`

---

## 5. 아키텍처 레이어 구조

### 5-1. `internal` 모듈 레이어 구조

기능(`{feature}`) 하위에 **unit** / **composite** 두 가지 패턴으로 구성됩니다.

```
internal/function/{feature}/
├── anno/                    # 커스텀 어노테이션
├── unit/                    # 단일 엔티티 단위 처리
│   ├── contract/            # 서비스 인터페이스 + 계약 DTO
│   │   ├── {Feature}Service.java
│   │   └── dto/
│   │       ├── {Feature}In.java      (Java record 사용)
│   │       └── {Feature}Out.java
│   ├── domain/              # 도메인 엔티티 + 비즈니스 규칙
│   │   ├── {Feature}Entity.java
│   │   └── ShrBusinessErrorMessage.java
│   ├── application/         # 서비스 구현 + 도메인 매퍼
│   │   ├── {Feature}ServiceImpl.java
│   │   └── mapper/
│   │       └── {Feature}DomainMapper.java   (@Mapper MapStruct)
│   ├── infra/dbmapper/      # MyBatis 매퍼 인터페이스
│   │   └── {Feature}Mapper.java   (@Mapper)
│   └── presentation/        # REST 컨트롤러 + 요청/응답 DTO + 계약 매퍼
│       ├── {Feature}Controller.java
│       ├── dto/
│       │   ├── {Feature}Req.java
│       │   └── {Feature}Res.java
│       └── mapper/
│           └── {Feature}ContractMapper.java  (@Mapper MapStruct)
│
└── composite/               # 복수 엔티티 오케스트레이션 (동일 레이어 구조)
    ├── contract/
    ├── application/
    ├── infra/dbmapper/
    └── presentation/
```

#### Unit vs Composite 기준
- **unit**: 단일 엔티티(테이블) CRUD. 예: `CommonCdDtlService`, `CommonCdGroupService`
- **composite**: 복수 엔티티를 조합하는 오케스트레이션. 예: `CommonCdService` (bulk, pagination)

---

## 6. 각 레이어 클래스 작성 가이드

### 6-1. 계약 DTO (`contract/dto`)

**Java record** 를 사용합니다. 외부 클래스(클래스명 = 도메인) 안에 중첩 record로 정의합니다.

```java
package com.skt.bss.nova.shr.common.platfrm.commoncritr.internal.function.commoncd.unit.contract.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class CommonCdDtlIn {

    public record GetByGroupIds(
            @NotEmpty List<String> groupIds
    ) {}

    public record GetByPk(
            String commonCdGroupId,
            String commonCdDtlId
    ) {}
}
```

Out DTO도 동일 패턴:

```java
public class CommonCdDtlOut {
    public record Info(
            String commonCdGroupId,
            String commonCdDtlId,
            String commonCdDtlNm
            // ... 필드
    ) {}
}
```

Generic DTO(접두사 `G`)는 상속/재사용 목적의 공통 DTO입니다.

---

### 6-2. 서비스 인터페이스 (`contract/{Feature}Service.java`)

```java
package com.skt.bss.nova.shr.common.platfrm.commoncritr.internal.function.commoncd.unit.contract;

import com.skt.bss.nova.shr.common.platfrm.commoncritr.internal.function.commoncd.unit.contract.dto.CommonCdDtlIn;
import com.skt.bss.nova.shr.common.platfrm.commoncritr.internal.function.commoncd.unit.contract.dto.GCommonCdDtlOut;
import java.util.List;

public interface CommonCdDtlService extends GCommonCdDtlService {   // G* 제네릭 상위 인터페이스가 있을 경우

    List<GCommonCdDtlOut.Info> getCommonCdDtlByGroupIds(CommonCdDtlIn.GetByGroupIds query);
}
```

---

### 6-3. 도메인 엔티티 (`domain/{Feature}Entity.java`)

MyBatis Plus `BaseEntity`나 상위 `G*Row` 를 상속합니다. 비즈니스 규칙 검증 메서드를 도메인에 포함합니다.

```java
@Getter
@Setter
@ToString
public class CommonCdGroupEntity extends GCommonCdGroupRow {

    public void validateRequiredValues() {
        if (commonCdGroupId == null) {
            throw BusinessException.of(ShrBusinessErrorMessage.REQUIRED_COMMON_CD_GROUP_ID).build();
        }
        // ... 추가 검증
    }

    @Getter
    @AllArgsConstructor
    public enum CdClsType {
        GENERAL_CODE("01", "일반코드"),
        LISTING_CODE("02", "목록성코드"),
        UNKNOWN(null, "UNKNOWN");

        private final String code;
        private final String desc;

        public static CdClsType fromCode(String code) {
            return Arrays.stream(values())
                    .filter(v -> Objects.equals(v.getCode(), code))
                    .findFirst()
                    .orElse(UNKNOWN);
        }
    }
}
```

---

### 6-4. 서비스 구현 (`application/{Feature}ServiceImpl.java`)

```java
@Transactional(readOnly = true)
@Service
public class CommonCdDtlServiceImpl extends GCommonCdDtlServiceImpl<CommonCdDtlEntity>
        implements CommonCdDtlService {

    private final CommonCdDtlMapper commonCdDtlMapper;
    private final CommonCdDtlDomainMapper commonCdDtlDomainMapper;
    private final CommonCdGroupMapper commonCdGroupMapper;

    public CommonCdDtlServiceImpl(CommonCdDtlMapper commonCdDtlMapper,
                                  CommonCdDtlDomainMapper commonCdDtlDomainMapper,
                                  CommonCdGroupMapper commonCdGroupMapper) {
        super(commonCdDtlMapper, commonCdDtlDomainMapper);
        this.commonCdDtlMapper = commonCdDtlMapper;
        this.commonCdDtlDomainMapper = commonCdDtlDomainMapper;
        this.commonCdGroupMapper = commonCdGroupMapper;
    }

    @Override
    public List<GCommonCdDtlOut.Info> getCommonCdDtlByGroupIds(CommonCdDtlIn.GetByGroupIds query) {
        var queryWrapper = new LambdaQueryWrapper<CommonCdDtlEntity>();
        queryWrapper.in(CommonCdDtlEntity::getCommonCdGroupId, query.groupIds());
        queryWrapper.orderByAsc(CommonCdDtlEntity::getCommonCdGroupId, CommonCdDtlEntity::getOutputSeqno);
        List<CommonCdDtlEntity> entities = commonCdDtlMapper.selectList(queryWrapper);
        return entities.stream().map(commonCdDtlDomainMapper::toOut).toList();
    }

    @Override
    protected void beforeCreate(CommonCdDtlEntity entity) {
        validateAgainstGroup(entity);  // 도메인 검증 호출
    }
}
```

---

### 6-5. MyBatis 매퍼 인터페이스 (`infra/dbmapper/{Feature}Mapper.java`)

```java
@Mapper
public interface CommonCdDtlMapper extends GCommonCdDtlMapper<CommonCdDtlEntity> {
    // 기본 CRUD는 MyBatis Plus BaseMapper에서 상속
    // 복잡한 쿼리만 여기에 추가 선언
}
```

---

### 6-6. 도메인 매퍼 (`application/mapper/{Feature}DomainMapper.java`)

MapStruct 기반. Entity ↔ Contract DTO 변환.

```java
@Mapper(componentModel = "spring")
public interface CommonCdDtlDomainMapper extends GCommonCdDtlDomainMapper {
    // 추가 매핑 메서드만 여기에 선언
}
```

---

### 6-7. REST 컨트롤러 (`presentation/{Feature}Controller.java`)

```java
@RestController
@RequestMapping("/api/v1/common-platfrm/commoncritr/commoncd/common-cd-dtl")
public class CommonCdDtlController extends GCommonCdDtlController {

    private final CommonCdDtlService commonCdDtlService;
    private final CommonCdDtlContractMapper commonCdDtlContractMapper;

    public CommonCdDtlController(CommonCdDtlService commonCdDtlService,
                                  CommonCdDtlContractMapper commonCdDtlContractMapper) {
        super(commonCdDtlService, commonCdDtlContractMapper);
        this.commonCdDtlService = commonCdDtlService;
        this.commonCdDtlContractMapper = commonCdDtlContractMapper;
    }

    @Operation(summary = "공통코드 그룹별 상세 목록 조회", description = "...")
    @ApiResponse(responseCode = "200", description = "조회 성공",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = GCommonCdDtlRes.Info.class))))
    @PostMapping("/getCommonCdDtlByGroupIds")
    public List<GCommonCdDtlRes.Info> getCommonCdDtlByGroupIds(
            @Validated @RequestBody CommonCdDtlReq.GetByGroupIds query) {
        CommonCdDtlIn.GetByGroupIds appQuery = commonCdDtlContractMapper.toIn(query);
        List<GCommonCdDtlOut.Info> results = commonCdDtlService.getCommonCdDtlByGroupIds(appQuery);
        return results.stream().map(commonCdDtlContractMapper::toRes).toList();
    }
}
```

**API URL 패턴**: `/api/v1/{업무그룹}/{bizgroup}/{feature}/{entity}`

---

### 6-8. 계약 매퍼 (`presentation/mapper/{Feature}ContractMapper.java`)

MapStruct 기반. HTTP Req/Res ↔ Contract DTO 변환.

```java
@Mapper(componentModel = "spring")
public interface CommonCdDtlContractMapper extends GCommonCdDtlContractMapper {

    CommonCdDtlIn.GetByGroupIds toIn(CommonCdDtlReq.GetByGroupIds req);
}
```

---

### 6-9. Presentation DTO (`presentation/dto/`)

```java
public class CommonCdDtlReq {

    public record GetByGroupIds(
            @NotEmpty List<String> groupIds
    ) {}
}

public class CommonCdDtlRes {
    public record Info(
            String commonCdGroupId,
            String commonCdDtlId,
            String commonCdDtlNm
    ) {}
}
```

---

## 7. `shared-{bizgroup}-api` 모듈

외부 소비자에게 공개하는 서비스 인터페이스와 DTO만 포함합니다. 내부 구현 의존 없음.

```
shared-{bizgroup}-api/
└── src/main/java/com/skt/bss/nova/shr/common/platfrm/{bizgroup}/api/function/{feature}/unit/contract/
    ├── Api{Feature}Service.java       # 접두사 "Api" 필수
    └── dto/
        ├── Api{Feature}In.java
        ├── Api{Feature}Out.java
        ├── ApiG{Feature}In.java       # 제네릭 버전
        └── ApiG{Feature}Out.java
```

```java
public interface ApiCommonCdDtlService {
    List<ApiGCommonCdDtlOut.Info> getCommonCdDtlByGroupIds(ApiCommonCdDtlIn.GetByGroupIds query);
    ApiGCommonCdDtlOut.Info getByPk(ApiGCommonCdDtlIn.GetByPk query);
}
```

---

## 8. `shared-{bizgroup}-core` 모듈

`Api*Service` → 내부 `*Service` 를 연결하는 **Proxy** 클래스만 포함합니다.

```java
@Component
@RequiredArgsConstructor
class ApiCommonCdDtlServiceCoreProxy implements ApiCommonCdDtlService {

    private final CommonCdDtlService commonCdDtlService;  // internal 서비스
    private final LooseDtoMapper dtoMapper;               // Nova SDK DTO 매퍼

    @Override
    public List<ApiGCommonCdDtlOut.Info> getCommonCdDtlByGroupIds(ApiCommonCdDtlIn.GetByGroupIds query) {
        CommonCdDtlIn.GetByGroupIds in = dtoMapper.map(query, CommonCdDtlIn.GetByGroupIds.class);
        List<GCommonCdDtlOut.Info> result = commonCdDtlService.getCommonCdDtlByGroupIds(in);
        return result.stream().map(c -> dtoMapper.map(c, ApiGCommonCdDtlOut.Info.class)).toList();
    }
}
```

**중요**: 이 클래스는 `package-private` (접근 제어자 없음)으로 선언합니다.

---

## 9. `library/core-starter` 모듈

Spring Boot Auto-Configuration 진입점.

```java
package com.skt.bss.nova.shr.common.platfrm.autoconfigure;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan("com.skt.bss.nova.shr.common.platfrm")
public class CommonPlatformAutoConfiguration {
}
```

---

## 10. `boot` 모듈 설정

### Spring Config 클래스 (`boot/src/main/java/.../config/`)

```java
@Configuration
@ComponentScan("com.skt.bss.nova.shr.common.platfrm.commoncritr.internal")
public class InternalSpringConfig {}

@Configuration
@ComponentScan("com.skt.bss.nova.ncp.be.sdk.techplatform")
public class InfraSpringConfig {}
```

### `application.yml`

```yaml
spring:
  profiles:
    active: local
  application:
    name: nova-shr-common-platfrm    # ← 신규 프로젝트명으로 변경
  datasource:
    url: jdbc:p6spy:oracle:thin:@(description=...)
    username: ADMIN
    password: {password}
    driver-class-name: com.p6spy.engine.spy.P6SpyDriver

springdoc:
  swagger-ui:
    url: /v3/api-docs
  group-configs:
    - group: {feature}-dtl
      paths-to-match:
        - /api/v1/{biz-path}/{feature}/{entity}-dtl/**
    - group: {feature}-grp
      paths-to-match:
        - /api/v1/{biz-path}/{feature}/{entity}-grp/**
    - group: {feature}
      paths-to-match:
        - /api/v1/{biz-path}/{feature}/**
      paths-to-exclude:
        - /api/v1/{biz-path}/{feature}/{entity}-dtl/**
        - /api/v1/{biz-path}/{feature}/{entity}-grp/**

management:
  otlp:
    metrics.export.enabled: false
    traces.export.enabled: false
    logs.export.enabled: false

mybatis-plus:
  type-handlers-package: com.skt.bss.nova.ncp.be.sdk.techplatform.standard.typehandler.basic
  configuration-properties:
    defaultSchema: product
  configuration:
    map-underscore-to-camel-case: true
    cache-enabled: false
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    banner: false
    db-config:
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0
  mapper-locations: classpath*:com/skt/bss/nova/**/*.xml
  type-aliases-package: com.skt.bss.nova.ncp.be.sdk

datamanager:
  cache-enabled: false

crypto:
  aes:
    secret-key: 0123456789abcdef0123456789abcdef
    iv: abcdef9876543210

logging:
  level: {}
```

---

## 11. MyBatis XML 매퍼

`internal/src/main/resources/` 하위에 Java 패키지와 동일한 경로로 작성합니다.

```
resources/com/skt/bss/nova/shr/common/platfrm/commoncritr/internal/function/commoncd/
├── unit/infra/dbmapper/
│   ├── CommonCdDtlMapper.xml
│   └── CommonCdGroupMapper.xml
└── composite/infra/dbmapper/
    └── CommonCdMapper.xml
```

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">

<mapper namespace="com.skt.bss.nova.shr.common.platfrm.commoncritr.internal.function.commoncd.unit.infra.dbmapper.CommonCdDtlMapper">

    <!-- 복잡한 쿼리만 XML로 정의 -->
    <select id="selectPage" resultType="...">
        SELECT g.COMMON_CD_GROUP_ID,
               d.COMMON_CD_DTL_ID
        FROM   COMMON_CD_GRP g
        LEFT JOIN COMMON_CD_DTL d ON g.COMMON_CD_GROUP_ID = d.COMMON_CD_GROUP_ID
        <where>
            <if test="query.commonCd != null and query.commonCd != ''">
                AND g.COMMON_CD_GROUP_ID LIKE '%' || #{query.commonCd} || '%'
            </if>
        </where>
    </select>

</mapper>
```

---

## 12. 주요 설계 원칙 및 패턴

### 12-1. 계층 간 의존 방향

```
presentation
    ↓ (ContractMapper: Req → In)
contract (Service interface + DTO)
    ↓ (DomainMapper: In → Entity)
domain (Entity + 비즈니스 규칙)
    ↓ (직접 호출)
infra (MyBatis Mapper)
    ↓ (SQL/XML)
Database (Oracle)
```

### 12-2. DTO 명명 패턴

| 위치            | 입력 DTO      | 출력 DTO       |
|----------------|--------------|----------------|
| `contract/dto` | `{X}In.java` | `{X}Out.java`  |
| `presentation/dto` | `{X}Req.java` | `{X}Res.java` |
| `api/dto`      | `Api{X}In.java` | `Api{X}Out.java` |

- Java **record** 타입 사용
- 외부 클래스(`{Feature}In`) 안에 중첩 record로 유스케이스별 정의

### 12-3. 매퍼 패턴

| 매퍼 종류             | 위치                        | 역할                              |
|----------------------|-----------------------------|-----------------------------------|
| `ContractMapper`     | `presentation/mapper/`      | Req ↔ In, Out ↔ Res              |
| `DomainMapper`       | `application/mapper/`       | In → Entity, Entity → Out        |
| `{Feature}Mapper`    | `infra/dbmapper/`           | MyBatis Plus DB 접근             |

### 12-4. Lombok 사용 규칙

- 엔티티: `@Getter @Setter @ToString`
- 서비스 구현: `@RequiredArgsConstructor` (생성자 주입)
- DTO: Java record 사용 (Lombok 불필요)

### 12-5. 트랜잭션

- 서비스 클래스 레벨: `@Transactional(readOnly = true)`
- 쓰기 메서드: `@Transactional` (readOnly 오버라이드)

### 12-6. Soft Delete

MyBatis Plus `logic-delete-field: deleted` 설정으로 실제 삭제 없이 `deleted = 1` 마킹.

---

## 13. 새 프로젝트 생성 체크리스트

AI Agent는 아래 순서로 파일을 생성합니다.

- [ ] `gradle.properties` 작성
- [ ] `settings.gradle.kts` 작성 (모듈 등록)
- [ ] 루트 `build.gradle.kts` 작성
- [ ] 각 모듈 디렉터리 생성 + `build.gradle.kts` 작성
- [ ] `shared-{bizgroup}-api` 모듈: 서비스 인터페이스 + DTO 작성
- [ ] `internal` 모듈
  - `anno/` 어노테이션 작성
  - `unit/contract/`: 서비스 인터페이스 + DTO 작성
  - `unit/domain/`: 엔티티 + 에러 메시지 작성
  - `unit/application/`: 서비스 구현 + 도메인 매퍼 작성
  - `unit/infra/dbmapper/`: MyBatis 매퍼 인터페이스 작성
  - `unit/presentation/`: 컨트롤러 + Req/Res DTO + 계약 매퍼 작성
  - `composite/` 동일 구조 반복 (필요 시)
  - MyBatis XML 매퍼 작성
- [ ] `shared-{bizgroup}-core` 모듈: Proxy 클래스 작성
- [ ] `library/core-starter` 모듈: AutoConfiguration 작성
- [ ] `boot` 모듈
  - Spring Config 클래스 작성 (InternalSpringConfig, InfraSpringConfig 등)
  - Main Application 클래스 작성 (`@SpringBootApplication`)
  - `application.yml` 작성
  - `logback-spring.xml` 작성

---

## 14. 기술 스택 요약

| 분류              | 기술                                      |
|------------------|------------------------------------------|
| 빌드              | Gradle 7+, Kotlin DSL (`.kts`)          |
| 프레임워크         | Spring Boot, Spring Security             |
| 퍼시스턴스         | MyBatis Plus, Oracle JDBC, PostgreSQL   |
| DTO 매핑          | MapStruct (compile-time), LooseDtoMapper (Nova SDK) |
| 코드 생성          | Lombok                                   |
| API 문서           | SpringDoc OpenAPI (Swagger)             |
| 로깅/모니터링       | SLF4J, Logback, OpenTelemetry           |
| SQL 로깅          | P6Spy                                    |
| SDK               | Nova BE SDK (`com.skt.bss.nova.ncp.be.sdk`) |

---

## 15. 참고: 모듈 간 의존 관계도

```
boot (실행)
└── internal

shared-commoncritr-core
├── shared-commoncritr-api  (internal: 구현)
└── internal                (implementation: 내부 서비스 참조)

library/core-starter (Auto-Config)
├── shared-commoncritr-api  (api: 외부에 노출)
└── shared-commoncritr-core (implementation: Proxy 포함)

shared-commoncritr-api
└── (의존 없음 — 순수 계약)
```

> **핵심**: `api` 모듈은 외부에 노출되는 계약이므로 내부 구현에 절대 의존하지 않습니다.
> `core-starter`를 의존성으로 추가한 외부 프로젝트는 Auto-Configuration을 통해 `Api*Service` 빈을 자동으로 주입받을 수 있습니다.
