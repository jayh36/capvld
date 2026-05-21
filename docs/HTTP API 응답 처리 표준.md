# 1.개요
NOVA에서 사용하는 HTTP 기반 API 응답 처리를 표준화한 문서입니다.

# 2.공통 응답 구조 정의
- NOVA에서 HTTP 기반 REST API 모든 응답은 일관된  Envelop Pattern를 사용하여 전달합니다.
- Envelop Pattern : 실제 데이터 페이로드를 메타데이터를 포함하는 컨테이너 객체 안에 감싸, 데이터(Payload)와 상태(metadata)를 분리하여 일관성 있게 전달하는 구조

|구분|사용구조/클래스|표준기반|
|---|---|---|
|성공응답| ApiResult<T>|내부표준구조|
|실패응답|ProblemDetail(Spring 6.0+RFC 9457)| RFC 9457 표준기반|

## 2.1 성공/실패 응답규격
| **성공** |  |  | **실패** |  |  |
|---|---|---|---|---|---|
| 필드명 | 타입 | 설명 | 필드명 | 타입 | 설명 |
| **success** | Boolean | - API 호출 성공 여부 | **success** | Boolean | - API 호출 성공 여부 |
| **code** | String | - 메시지 표준에서 정의한 메시지 코드<br>- (자동 래핑 시 공통 성공 코드(NCOMN0001)를 사용) | **code** | String | - 메시지 표준에서 정의한 메시지 코드<br>- (자동 래핑 시 공통 성공 코드(NCOME0001)를 사용) |
| **message** | String | - 메시지 표준에서 정의한 메시지 텍스트<br>- (자동 래핑 시 공통 성공 메시지(정상 응답)를 사용) | **message** | String | - 메시지 표준에서 정의한 메시지 텍스트 |
| **timestamp** | String (ISO 8601) | - 응답 생성 시각<br>- 형식: YYYY-MM-DDTHH:mm:ss±hh:mm(ISO 8601)<br>- 예: 2026-01-14T15:30:00+09:00 | **timestamp** | String | - 응답 생성 시각<br>- 형식: YYYY-MM-DDTHH:mm:ss±hh:mm(ISO 8601)<br>- 예: 2026-01-14T15:30:00+09:00 |
| **traceId** | String | - 요청 단위 추적 식별자<br>- (로그, 모니터링, 트러블슈팅에 활용) | **traceId** | String | - 요청 단위 추적 식별자<br>- (로그, 모니터링, 트러블슈팅에 활용) |
| **status** | Integer | - 2xx (성공) 으로 지정<br>- (헤더 HTTP 상태 를 Gateway에서 200으로 일괄처리 할 수 있으므로 원래 목적의 HTTP 상태를 ResponseBody 로 표출) | **status** | Integer | - HTTP 상태 코드 값 (4xx / 5xx) |
| **data** | Object | - API 요청 결과 데이터 (성공 시) 또는 오류 상세 정보<br>- (에러 시 필드 확장 가능) | **type** | String | - 에러 유형을 나타내는 식별자<br>- 예: urn:problem-type:<br>com.skt.bss.nova.base.shared.kernel.exception.NotFoundException |
|  |  |  | **title** | String | - 오류에 대한 간단한 설명, 내부적으로는 메시지 코드와 동일하게도 사용 가능 |
|  |  |  | **detail** | String | - 오류 상세 메시지 |
|  |  |  | **instance** | String | - 오류 발생 요청 경로(URI Path) |

- 불필요한 Null 처리 방지를 위하여 NUll 사용을 지양한다.

**성공 응답 예시**
```json
{
  "code": String,
  "data": Object,
  "message": String,
  "status": Integer,
  "success": Boolean,
  "timestamp": String,
  "traceId": String
}
``` 
**실패 응답 예시**
```json
{
  "detail": String,
  "instance": String,
  "status": 400,
  "title": String,
  "type": String,
  "success": false,
  "code": String,
  "message": String,
  "timestamp": String
}
``` 
**성공 응답 예시**
```json
{
  "code": "NSHRE0001",
  "data": {},
  "message": "정상적으로 처리 되었습니다.",
  "status": 200,
  "success": true,
  "timestamp": "2026-01-21T13:56:23.452865",
  "traceId": "eabc123f-45de-6789-gh12-ijk345lmno67"
}
``` 
**실패 응답 예시**
```json
{
  "detail": "코드 길이가 그룹 정책과 일치하지 않습니다. (expected=2, actual=3)",
  "instance": "/v1/common-platfrm/commoncritr/commoncd/dtl",
  "status": 400,
  "title": "Bad Request",
  "type": "urn:problem-type:com.skt.bss.nova.base.shared.kernel.exception.BusinessException",
  "success": false,
  "code": "NSHRE0009",
  "message": "코드 길이가 그룹 정책과 일치하지 않습니다. (expected=2, actual=3)",
  "timestamp": "2026-01-21T13:02:48.09157"
}
```

**단건조회 API 성공예시**
```json
{
  "code": "NSHRN0001",
  "data": {
    "commonCdGroupId": "2025_GRP_1",
    "finalChgrId": "P202863"
  },
  "message": "정상적으로 처리 되었습니다.",
  "status": 200,
  "success": true,
  "timestamp": "2026-02-04T14:48:16.9726943",
  "traceId": "d44b57122a24e9b111462d1626fe174f"
}
```
**단건조회 API 실패예시**
```json
{
  "detail": "요청하신 리소스를 찾을 수 없습니다.",
  "instance": "/v1/common-platfrm/commoncritr/commoncd/group?commonCdGroupId=COMM02",
  "status": 404,
  "title": "Not Found",
  "type": "urn:problem-type:com.skt.bss.nova.base.shared.kernel.exception.BusinessException",
  "success": false,
  "code": "NSYSE0004",
  "message": "요청하신 리소스를 찾을 수 없습니다.",
  "timestamp": "2026-02-04T14:55:06.7628125",
  "traceId": "16a0b8b585ed9921974e4a9d10cf88b6"
}
```
**리스트 조회 API 성공예시**
```json
{
  "code": "NSHRN0001",
  "data": [
    {
      "commonCdGroupId": "string",
      "commonCdGroupHangulNm": "string",
      "commonCdGroupEnglishNm": "string",
      "commonCdGroupDesc": "string",
      "cdLength": 3,
      "hilvlCommonCdGrpId": null,
      "listCdTableNm": null,
      "usageYn": "Y",
      "cdClsCd": "01",
      "holdSysCd": "01",
      "firstRegistDtm": "2026-02-04T05:40:38.229",
      "firstRegistrId": "string",
      "finalChgDtm": "2026-02-04T05:40:38.229",
      "finalChgrId": "string"
    },
    ...
  ],
  "message": "정상적으로 처리 되었습니다.",
  "status": 200,
  "success": true,
  "timestamp": "2026-02-04T14:58:52.6975796",
  "traceId": "25a2af6d9e8bcf064291ad22dfe84d20"
}
```
**리스트 조회 API 실패예시**
```json
{
  "code": "NSHRN0001",
  "data": [],
  "message": "정상적으로 처리 되었습니다.",
  "status": 200,
  "success": true,
  "timestamp": "2026-02-04T15:09:30.2412058",
  "traceId": "f92c2ce00299b4f66692571bbc8d01f4"
}
```
**페이징 조회API 예시**
```json
{
  "code": "NSHRN0001",
  "data": {
    "total": 2,
    "current": 1,
    "size": 5,
    "pages": 1,
    "records": [
      {
        "commonCdGroupId": "string",
        "commonCdGroupHangulNm": "string",
        "finalChgDtm": "2026-02-04T05:40:38.229",
        "finalChgrId": "string"
      },
     ...
    ]
  },
  "message": "정상적으로 처리 되었습니다.",
  "status": 200,
  "success": true,
  "timestamp": "2026-02-04T15:11:17.5480591",
  "traceId": "a5e5cf87d094adb8aba8b5893d8654f4"
}
```
**페이징 조회목록 없음API 예시**
```json
{
  "code": "NSHRN0001",
  "data": {
    "total": 0,
    "current": 1,
    "size": 5,
    "pages": 0,
    "records": []
  },
  "message": "정상적으로 처리 되었습니다.",
  "status": 200,
  "success": true,
  "timestamp": "2026-02-04T15:12:43.109424",
  "traceId": "b889dc0afd66048fdd100cc16d14b8bc"
}
```

**단일생성/수정/삭제 API 예시**
```json
{
  "code": "NSHRN0001",
  "data": null,
  "message": "정상적으로 처리 되었습니다.",
  "status": 200,
  "success": true,
  "timestamp": "2026-02-04T15:34:30.7517243",
  "traceId": "41c4aa8c5ec5c49ac4d8e81d3dd319d4"
}
```

**단일생성/수정/삭제 실패API 예시**
```json
{
  "detail": "ORA-00001: 무결성 제약 조건(SHARED.TEST2_COMMON_CD_GRP_MST_PK)에 위배됩니다\n",
  "instance": "/v1/common-platfrm/commoncritr/commoncd/group",
  "status": 500,
  "title": "ORA-00001: 무결성 제약 조건(SHARED.TEST2_COMMON_CD_GRP_MST_PK)에 위배됩니다\n",
  "type": "urn:problem-type:org.springframework.dao.DuplicateKeyException",
  "success": false,
  "code": "NSYSE0002",
  "message": "데이터베이스 접근 중 오류가 발생했습니다.",
  "timestamp": "2026-02-04T15:36:40.2371277",
  "traceId": "4908e5ebe969e4d6316a0b259e91295b",
  "context": {
    "exceptionType": "org.springframework.dao.DuplicateKeyException"
  }
}
```
