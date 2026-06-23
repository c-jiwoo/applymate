# ApplyMate Frontend API Reference

Spring Boot 컨트롤러와 DTO 기준으로 정리한 프론트엔드 연동 문서입니다.

- Base URL: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- JSON 요청 헤더: `Content-Type: application/json`
- 인증 필요 API: `Authorization: Bearer {accessToken}`
- 로그인 성공 시 refresh token은 `Set-Cookie: refreshToken=...; Path=/auth; HttpOnly; SameSite=Lax`로 내려갑니다.
- 토큰 재발급은 `refreshToken` 쿠키가 자동 전송되어야 합니다. 프론트 요청에는 `credentials: "include"`가 필요합니다.
- CORS 허용 Origin: `http://localhost:5173`
- 날짜 형식: `LocalDate`는 `YYYY-MM-DD`, `LocalDateTime`은 `YYYY-MM-DDTHH:mm:ss`
- 공개 API: `/auth/signup`, `/auth/login`, `/auth/reissue`, `/jobs/**`, `/users/check-login-id`, `/users/check-email`, Swagger 문서
- 그 외 API는 인증이 필요합니다. `/admin/**`는 `ADMIN` 권한이 필요합니다.

## 공통 응답

### 에러 응답

비즈니스 예외는 아래 형식으로 반환됩니다.

```json
{
  "success": false,
  "status": 404,
  "code": "USER_001",
  "message": "사용자를 찾을 수 없습니다."
}
```

인증/인가 필터에서 막히는 경우에는 현재 `code`, `message`만 반환합니다.

```json
{
  "code": "AUTH_005",
  "message": "유효하지 않은 토큰입니다."
}
```

주요 에러 코드:

| Code | HTTP | Meaning |
| --- | ---: | --- |
| `AUTH_001` | 409 | 중복 로그인 ID |
| `AUTH_002` | 409 | 중복 이메일 |
| `AUTH_003` | 400 | 회원가입 실패 |
| `AUTH_004` | 401 | 로그인 실패 |
| `AUTH_005` | 401 | 유효하지 않은 토큰 |
| `AUTH_006` | 403 | 접근 권한 없음 |
| `USER_001` | 404 | 사용자 없음 |
| `USER_002` | 400 | 현재 비밀번호 불일치 |
| `USER_003` | 400 | 새 비밀번호가 현재 비밀번호와 같음 |
| `COVER_LETTER_001` | 404 | 자기소개서 없음 |
| `COVER_LETTER_002` | 404 | 자기소개서 문항 없음 |
| `COVER_LETTER_003` | 409 | 자기소개서 파일 중복 연결 |
| `COVER_LETTER_004` | 404 | 자기소개서 파일 연결 없음 |
| `FILE_001` | 404 | 파일 없음 |
| `FILE_002` | 400 | 빈 파일 |
| `FILE_006` | 413 | 파일 크기 초과 |
| `FILE_009` | 400 | 잘못된 파일 타입 |
| `FILE_010` | 400 | 파일 연결 실패 |
| `FILE_011` | 404 | 파일 연결 정보 없음 |
| `RESUME_001` | 404 | 이력서 항목 없음 |
| `EXPERIENCE_001` | 404 | 경험 없음 |
| `EXPERIENCE_002` | 404 | 태그 없음 |
| `EXPERIENCE_003` | 404 | 경험-태그 연결 없음 |
| `EXPERIENCE_004` | 409 | 경험-태그 중복 연결 |
| `JOB_001` | 404 | 채용공고 없음 |
| `JOB_002` | 409 | 보관되지 않은 공고 복구 요청 |
| `JOB_003` | 409 | 승인 전 AI 분석 결과 필요 |
| `APPLICATION_001` | 404 | 지원 이력 없음 |
| `APPLICATION_002` | 500 | 지원 이력 등록 실패 |
| `APPLICATION_003` | 400 | 회사명 필수 |
| `APPLICATION_004` | 400 | 지원 상태 필수 |
| `APPLICATION_FILE_001` | 409 | 제출 파일 중복 연결 |
| `APPLICATION_FILE_002` | 500 | 제출 파일 연결 실패 |
| `APPLICATION_FILE_003` | 404 | 제출 파일 연결 없음 |
| `SCHEDULE_001` | 404 | 일정 없음 |
| `SCHEDULE_002` | 404 | 일정 유형 없음 |
| `SCHEDULE_003` | 400 | 잘못된 일정 시간 |
| `GMS_001` | 502 | GMS 인증 실패 |
| `GMS_002` | 502 | GMS 응답 형식 오류 |
| `GMS_999` | 502 | GMS 요청 실패 |
| `COMMON_001` | 400 | 잘못된 요청 |
| `COMMON_999` | 500 | 서버 내부 오류 |

### Enum

- `ExperienceType`: `PROJECT`, `INTERNSHIP`, `ACTIVITY`, `CLUB`, `EDUCATION`, `COMPETITION`, `ETC`
- `ResumeActivityType`: `PROJECT`, `INTERNSHIP`, `ACTIVITY`, `CLUB`, `EDUCATION`, `COMPETITION`, `ETC`
- `CoverLetterStatus`: `DRAFT`, `COMPLETED`, `SUBMITTED`
- `CoverLetterQuestionType`: `MOTIVATION`, `CAREER_PLAN`, `EXPERIENCE`, `STRENGTH`, `WEAKNESS`, `COLLABORATION`, `PROBLEM_SOLVING`, `CHALLENGE`, `GROWTH`, `PERSONALITY`, `JOB_FIT`, `COMPANY_FIT`, `OTHER`
- `CoverLetterAiResultType`: `QUESTION_ANALYSIS`, `SIMILAR_QUESTIONS`
- `CoverLetterAiResultStatus`: `SUCCESS`, `EMPTY`, `FAILED`
- `RecruitmentStatus`: `OPEN`, `CLOSED`, `UNKNOWN`
- `ApplicationStatus`: `INTERESTED`, `PREPARING`, `SUBMITTED`, `DOCUMENT_PASSED`, `INTERVIEW`, `FINAL_PASSED`, `REJECTED`
- `ScheduleTypeCode`: `DEADLINE`, `INTERVIEW`, `TEST`, `APTITUDE_TEST`, `WRITTEN_TEST`, `CODING_TEST`, `RESULT`, `PERSONAL`, `ETC`
- `FileType`: `RESUME`, `PORTFOLIO`, `EDUCATION_PROOF`, `TRAINING_PROOF`, `CERTIFICATION_PROOF`, `LANGUAGE_SCORE_PROOF`, `AWARD_PROOF`, `CAREER_PROOF`, `ACTIVITY_PROOF`, `EXPERIENCE_PROOF`, `COVER_LETTER`, `APPLICATION`, `ETC`
- `JobApprovalStatus`: `PENDING`, `APPROVED`, `REJECTED`
- `JobAiStatus`: `NOT_STARTED`, `PROCESSING`, `COMPLETED`, `FAILED`

## Auth

Base path: `/auth`

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `POST` | `/signup` | No | 회원가입 | `UserCreateRequest` | `201 UserResponse` |
| `POST` | `/login` | No | 로그인 | `AuthLoginRequest` | `200 AuthLoginResponse` + refresh token cookie |
| `POST` | `/logout` | Optional | 로그아웃 | - | `204 No Content` + expired refresh token cookie |
| `POST` | `/reissue` | Cookie | access token 재발급 | - | `200 AuthReissueResponse` |

`POST /auth/signup`

```json
{
  "loginId": "ssafy",
  "email": "ssafy@ssafy.com",
  "password": "1234",
  "name": "김싸피",
  "phone": "010-1234-5678",
  "preferredJob": "백엔드",
  "role": "USER"
}
```

`POST /auth/login`

```json
{
  "loginId": "ssafy",
  "password": "1234"
}
```

```json
{
  "accessToken": "eyJ...",
  "tokenType": "Bearer",
  "role": "USER"
}
```

## User

Base path: `/users`

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/check-login-id?loginId={loginId}` | No | 로그인 ID 중복 확인. `true`면 이미 사용 중 | - | `200 boolean` |
| `GET` | `/check-email?email={email}` | No | 이메일 중복 확인. `true`면 이미 사용 중 | - | `200 boolean` |
| `GET` | `/me` | Yes | 내 정보 조회 | - | `200 UserResponse` |
| `PATCH` | `/me` | Yes | 내 정보 수정 | `UserUpdateRequest` | `204 No Content` |
| `PATCH` | `/me/password` | Yes | 내 비밀번호 변경 | `UserPasswordUpdateRequest` | `204 No Content` |
| `DELETE` | `/me` | Yes | 회원 탈퇴 | - | `204 No Content` |

`UserResponse`

```json
{
  "userId": 1,
  "loginId": "ssafy",
  "email": "ssafy@ssafy.com",
  "name": "김싸피",
  "phone": "010-1234-5678",
  "preferredJob": "백엔드",
  "role": "USER",
  "status": "ACTIVE"
}
```

`UserUpdateRequest`

```json
{
  "email": "new@ssafy.com",
  "name": "이싸피",
  "phone": "010-1111-2222",
  "preferredJob": "프론트엔드"
}
```

`UserPasswordUpdateRequest`

```json
{
  "currentPassword": "oldPassword1234",
  "newPassword": "newPassword1234"
}
```

## Job

Base path: `/jobs`

공개 API이며 승인된 채용공고만 조회합니다.

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/` | No | 채용공고 목록 조회 | `JobSearchRequest` query | `200 JobListResponse[]` |
| `GET` | `/{jobId}` | No | 채용공고 상세 조회 | - | `200 JobDetailResponse` |

`JobSearchRequest` query params:

| Field | Type | Description |
| --- | --- | --- |
| `recruitmentStatus` | `RecruitmentStatus` | `OPEN`, `CLOSED`, `UNKNOWN` |
| `keyword` | `string` | 회사명/제목 등 통합 검색 키워드 |
| `position` | `string` | 직무 |
| `location` | `string` | 근무지 |
| `careerLevel` | `string` | 경력 수준 |
| `employmentType` | `string` | 고용 형태 |
| `qualification` | `string` | 자격 요건 키워드 |
| `preference` | `string` | 우대 사항 키워드 |

`JobListResponse`

```json
{
  "jobId": 1,
  "companyName": "ApplyMate",
  "title": "2026 상반기 신입 개발자 채용",
  "position": "백엔드 개발",
  "employmentType": "정규직",
  "careerLevel": "신입",
  "location": "서울",
  "startDate": "2026-06-01T09:00:00",
  "endDate": "2026-06-30T23:59:00",
  "recruitmentStatus": "OPEN",
  "qualificationKeywords": "Java, Spring Boot, REST API",
  "preferenceKeywords": "MySQL, AWS, 협업 경험"
}
```

`JobDetailResponse`

```json
{
  "jobId": 1,
  "companyName": "ApplyMate",
  "title": "2026 상반기 신입 개발자 채용",
  "position": "백엔드 개발",
  "employmentType": "정규직",
  "careerLevel": "신입",
  "location": "서울",
  "startDate": "2026-06-01T09:00:00",
  "endDate": "2026-06-30T23:59:00",
  "recruitmentStatus": "OPEN",
  "originalUrl": "https://example.com/jobs/1",
  "qualificationSummary": "Java와 Spring Boot 기반 개발 역량이 필요합니다.",
  "preferenceSummary": "클라우드 환경 및 협업 경험을 우대합니다.",
  "processSummary": "서류 전형, 기술 면접, 최종 면접 순으로 진행합니다."
}
```

AI 분석 결과가 없으면 요약/키워드 필드는 `null`일 수 있습니다.

## Admin Job

Base path: `/admin/jobs`

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `GET` | `?approvalStatus=&recruitmentStatus=&sourceSite=&keyword=&archived=false&page=0&size=20` | Admin | 관리자 공고 목록 조회 | Query | `200 AdminJobPageResponse` |
| `GET` | `/{jobId}` | Admin | 관리자 공고 상세 조회 | - | `200 AdminJobDetailResponse` |
| `POST` | `/` | Admin | 공고 수동 등록 | `AdminJobRequest` | `201 Long` |
| `PATCH` | `/{jobId}` | Admin | 공고 수정 | `AdminJobRequest` | `204 No Content` |
| `PATCH` | `/{jobId}/approval` | Admin | 공고 승인/반려 | `JobApprovalRequest` | `204 No Content` |
| `POST` | `/{jobId}/ai-result` | Admin | AI 분석 실행 또는 재실행 | - | `200 JobAiResultResponse` |
| `POST` | `/ai-results/batch?limit=20` | Admin | 대기 공고 AI 일괄 분석 | Query | `200 JobAiBatchResponse` |
| `PATCH` | `/{jobId}/ai-result` | Admin | AI 분석 결과 직접 수정 | `JobAiResultUpdateRequest` | `200 JobAiResultResponse` |
| `DELETE` | `/{jobId}?deletionReason={reason}` | Admin | 공고 보관 처리 | Query 선택 | `204 No Content` |
| `PATCH` | `/{jobId}/restore` | Admin | 보관 공고 복구 | `JobRestoreRequest` 선택 | `204 No Content` |
| `GET` | `/{jobId}/sync-changes` | Admin | 보관 공고 내부 변경 이력 조회 | - | `200 JobSyncChangeResponse[]` |

`AdminJobRequest`

```json
{
  "companyName": "ApplyMate",
  "title": "백엔드 개발자 채용",
  "position": "백엔드",
  "employmentType": "정규직",
  "careerLevel": "신입",
  "location": "서울",
  "startDate": "2026-06-01T09:00:00",
  "endDate": "2026-06-30T23:59:00",
  "originalUrl": "https://example.com/jobs/1",
  "sourceSite": "MANUAL",
  "rawContent": "원문 공고 내용",
  "qualificationText": "자격 요건 원문",
  "preferenceText": "우대 사항 원문",
  "processText": "전형 절차 원문"
}
```

`JobApprovalRequest`

```json
{
  "approvalStatus": "APPROVED",
  "rejectionReason": null
}
```

`AdminJobPageResponse`

```json
{
  "content": [
    {
      "jobId": 1,
      "companyName": "ApplyMate",
      "title": "백엔드 개발자 채용",
      "position": "백엔드",
      "sourceSite": "MANUAL",
      "startDate": "2026-06-01T09:00:00",
      "endDate": "2026-06-30T23:59:00",
      "recruitmentStatus": "OPEN",
      "approvalStatus": "PENDING",
      "aiStatus": "COMPLETED",
      "createdAt": "2026-06-22T10:00:00",
      "updatedAt": "2026-06-22T10:00:00",
      "deletedAt": null
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

`JobAiResultUpdateRequest`

```json
{
  "qualificationSummary": "Java/Spring 기반 API 개발 역량 필요",
  "qualificationKeywords": ["Java", "Spring Boot", "REST API"],
  "preferenceSummary": "MySQL, AWS 경험 우대",
  "preferenceKeywords": ["MySQL", "AWS"],
  "processSummary": "서류, 기술 면접, 최종 면접"
}
```

## Application

Base path: `/applications`

로그인 사용자의 지원 이력 기준으로 동작합니다.

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `POST` | `/` | Yes | 지원 이력 등록 | `ApplicationCreateRequest` | `201 Long` |
| `GET` | `/` | Yes | 지원 이력 목록 조회 | - | `200 ApplicationResponse[]` |
| `PATCH` | `/{applicationId}/status` | Yes | 지원 상태 변경 | `ApplicationStatusUpdateRequest` | `204 No Content` |
| `DELETE` | `/{applicationId}` | Yes | 지원 이력 삭제 | - | `204 No Content` |
| `GET` | `/{applicationId}/cover-letter` | Yes | 연결된 자기소개서 조회 | - | `200 CoverLetterDetailResponse` |
| `POST` | `/{applicationId}/files` | Yes | 기존 파일을 제출 파일로 연결 | `ApplicationFileConnectRequest` | `204 No Content` |
| `POST` | `/{applicationId}/files/upload` | Yes | 파일 업로드 후 제출 파일 연결 | `multipart/form-data` | `201 FileResponse` |
| `GET` | `/{applicationId}/files` | Yes | 제출 파일 목록 조회 | - | `200 FileResponse[]` |
| `DELETE` | `/{applicationId}/files/{fileId}` | Yes | 제출 파일 연결 해제 | - | `204 No Content` |

`ApplicationCreateRequest`

```json
{
  "jobId": 1,
  "companyName": "ApplyMate",
  "position": "백엔드 개발",
  "applicationStatus": "PREPARING",
  "appliedAt": "2026-06-22T10:00:00",
  "deadline": "2026-06-30T23:59:00",
  "memo": "자기소개서 작성 후 제출 예정"
}
```

`ApplicationResponse`

```json
{
  "applicationId": 1,
  "jobId": 1,
  "coverLetterId": 3,
  "companyName": "ApplyMate",
  "position": "백엔드 개발",
  "applicationStatus": "PREPARING",
  "appliedAt": "2026-06-22T10:00:00",
  "deadline": "2026-06-30T23:59:00",
  "memo": "자기소개서 작성 후 제출 예정",
  "createdAt": "2026-06-22T10:00:00",
  "updatedAt": "2026-06-22T10:00:00"
}
```

`ApplicationStatusUpdateRequest`

```json
{
  "applicationStatus": "SUBMITTED"
}
```

`ApplicationFileConnectRequest`

```json
{
  "fileId": 1
}
```

## Schedule

Base path: `/schedules`

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/` | Yes | 일정 목록 조회 | - | `200 ScheduleResponse[]` |
| `GET` | `/{scheduleId}` | Yes | 일정 상세 조회 | - | `200 ScheduleDetailResponse` |
| `POST` | `/` | Yes | 일정 등록 | `ScheduleCreateRequest` | `201 Long` |
| `PATCH` | `/{scheduleId}` | Yes | 일정 수정 | `ScheduleUpdateRequest` | `204 No Content` |
| `DELETE` | `/{scheduleId}` | Yes | 일정 삭제 | - | `204 No Content` |

`ScheduleCreateRequest` / `ScheduleUpdateRequest`

```json
{
  "applicationId": 1,
  "scheduleTypeCode": "INTERVIEW",
  "title": "ApplyMate 직무 면접",
  "startAt": "2026-06-25T14:00:00",
  "endAt": "2026-06-25T15:00:00",
  "location": "서울 강남구",
  "memo": "면접 10분 전 도착",
  "reminderAt": "2026-06-25T13:30:00"
}
```

`ScheduleDetailResponse`

```json
{
  "scheduleId": 1,
  "applicationId": 1,
  "scheduleTypeCode": "INTERVIEW",
  "scheduleTypeName": "면접",
  "title": "ApplyMate 직무 면접",
  "startAt": "2026-06-25T14:00:00",
  "endAt": "2026-06-25T15:00:00",
  "location": "서울 강남구",
  "memo": "면접 10분 전 도착",
  "reminderAt": "2026-06-25T13:30:00",
  "createdAt": "2026-06-22T10:00:00",
  "updatedAt": "2026-06-22T10:00:00"
}
```

목록 응답인 `ScheduleResponse`는 상세 응답에서 `memo`, `createdAt`, `updatedAt`을 제외합니다.

## Experience

Base path: `/experiences`

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/` | Yes | 경험 목록 조회 | - | `200 ExperienceResponse[]` |
| `GET` | `/{experienceId}` | Yes | 경험 상세 조회 | - | `200 ExperienceResponse` |
| `POST` | `/` | Yes | 경험 등록 | `ExperienceRequest` | `201 ExperienceCreateResponse` |
| `PATCH` | `/{experienceId}` | Yes | 경험 수정 | `ExperienceRequest` | `204 No Content` |
| `DELETE` | `/{experienceId}` | Yes | 경험 삭제 | - | `204 No Content` |
| `POST` | `/{experienceId}/files` | Yes | 파일 업로드 후 경험 증빙자료 연결 | `multipart/form-data` | `201 FileResponse` |
| `POST` | `/{experienceId}/files/{fileId}` | Yes | 기존 파일을 경험 증빙자료로 연결 | - | `201 Created` |
| `DELETE` | `/{experienceId}/files/{fileId}` | Yes | 경험 증빙자료 연결 해제 | - | `204 No Content` |
| `POST` | `/{experienceId}/tags/{tagId}` | Yes | 경험 태그 연결 | - | `201 Created` |
| `DELETE` | `/{experienceId}/tags/{tagId}` | Yes | 경험 태그 연결 해제 | - | `204 No Content` |
| `GET` | `/tags` | Yes | 태그 목록 조회 | - | `200 TagResponse[]` |
| `POST` | `/tags` | Yes | 태그 등록 | `TagRequest` | `201 TagCreateResponse` |
| `PATCH` | `/tags/{tagId}` | Yes | 태그 수정 | `TagRequest` | `204 No Content` |
| `DELETE` | `/tags/{tagId}` | Yes | 태그 삭제 | - | `204 No Content` |

`ExperienceRequest`

```json
{
  "title": "SSAFY 관통 프로젝트",
  "organization": "SSAFY",
  "experienceType": "PROJECT",
  "role": "Backend Developer",
  "startDate": "2026-06-01",
  "endDate": "2026-07-31",
  "ongoing": true,
  "description": "이력서와 자기소개서 작성을 지원하는 취업 관리 서비스를 개발했습니다.",
  "achievement": "JWT 인증, 경험 관리 API, 태그 기능을 구현했습니다.",
  "techStack": "Java, Spring Boot, MyBatis, MySQL"
}
```

`ExperienceResponse`

```json
{
  "experienceId": 1,
  "title": "SSAFY 관통 프로젝트",
  "organization": "SSAFY",
  "experienceType": "PROJECT",
  "role": "Backend Developer",
  "startDate": "2026-06-01",
  "endDate": "2026-07-31",
  "ongoing": true,
  "description": "이력서와 자기소개서 작성을 지원하는 취업 관리 서비스를 개발했습니다.",
  "achievement": "JWT 인증, 경험 관리 API, 태그 기능을 구현했습니다.",
  "techStack": "Java, Spring Boot, MyBatis, MySQL",
  "tags": [
    {
      "tagId": 1,
      "tagName": "금융권",
      "defaultTag": false
    }
  ],
  "files": []
}
```

## Cover Letter

Base path: `/cover-letters`

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `POST` | `/?applicationId={applicationId}` | Yes | 자기소개서 생성 및 선택적으로 지원 이력 연결 | `CoverLetterCreateRequest` | `201 Long` |
| `GET` | `/` | Yes | 자기소개서 목록 조회 | - | `200 CoverLetterResponse[]` |
| `GET` | `/{coverLetterId}` | Yes | 자기소개서 상세 조회 | - | `200 CoverLetterDetailResponse` |
| `PATCH` | `/{coverLetterId}` | Yes | 자기소개서 수정 | `CoverLetterUpdateRequest` | `204 No Content` |
| `DELETE` | `/{coverLetterId}` | Yes | 자기소개서 삭제 | - | `204 No Content` |
| `POST` | `/{coverLetterId}/questions` | Yes | 문항 추가 | `CoverLetterQuestionCreateRequest` | `201 Long` |
| `GET` | `/{coverLetterId}/questions` | Yes | 문항 목록 조회 | - | `200 CoverLetterQuestionResponse[]` |
| `PATCH` | `/{coverLetterId}/questions/{questionId}` | Yes | 문항 수정 | `CoverLetterQuestionUpdateRequest` | `204 No Content` |
| `DELETE` | `/{coverLetterId}/questions/{questionId}` | Yes | 문항 삭제 | - | `204 No Content` |
| `POST` | `/{coverLetterId}/questions/{questionId}/analyze` | Yes | AI 문항 유형 분석 | - | `200 CoverLetterQuestionAnalyzeResponse` |
| `GET` | `/{coverLetterId}/questions/{questionId}/similar` | Yes | AI 유사 문항 조회 | - | `200 CoverLetterSimilarQuestionResponse[]` |
| `POST` | `/{coverLetterId}/questions/{questionId}/recommendations` | Yes | 문항 기반 경험 추천 | - | `200 CoverLetterExperienceRecommendationResponse[]` |
| `POST` | `/{coverLetterId}/files` | Yes | 파일 업로드 후 자기소개서 증빙자료 연결 | `multipart/form-data` | `201 Long` |
| `POST` | `/{coverLetterId}/files/{fileId}` | Yes | 기존 파일을 자기소개서 증빙자료로 연결 | - | `204 No Content` |
| `DELETE` | `/{coverLetterId}/files/{fileId}` | Yes | 자기소개서 증빙자료 연결 해제 | - | `204 No Content` |

`CoverLetterCreateRequest` / `CoverLetterUpdateRequest`

```json
{
  "jobId": null,
  "companyName": "네이버",
  "position": "백엔드 개발",
  "deadline": "2026-06-30T23:59:00",
  "status": "DRAFT"
}
```

`CoverLetterQuestionCreateRequest`

```json
{
  "questionOrder": 1,
  "questionText": "지원한 직무를 선택한 이유와 본인의 강점을 작성해주세요.",
  "answerText": "Spring Boot와 MyBatis를 사용해 REST API를 구현한 경험을 바탕으로 백엔드 개발 직무에 기여하고 싶습니다.",
  "maxLength": 700,
  "lengthUnit": "CHAR",
  "isSpaceIncluded": true
}
```

문항 생성 요청에는 `questionType`을 보내지 않습니다. 문항 유형은 AI 분석 결과 또는 문항 수정 API로 설정됩니다.

`CoverLetterQuestionUpdateRequest`

```json
{
  "questionOrder": 1,
  "questionText": "지원한 직무를 선택한 이유와 본인의 강점을 작성해주세요.",
  "answerText": "Spring Boot와 MyBatis를 사용해 REST API를 구현한 경험을 바탕으로 백엔드 개발 직무에 기여하고 싶습니다.",
  "maxLength": 700,
  "lengthUnit": "CHAR",
  "isSpaceIncluded": true,
  "questionType": "MOTIVATION"
}
```

`CoverLetterDetailResponse`

```json
{
  "coverLetterId": 1,
  "jobId": null,
  "companyName": "네이버",
  "position": "백엔드 개발",
  "deadline": "2026-06-30T23:59:00",
  "status": "DRAFT",
  "createdAt": "2026-06-17T10:00:00",
  "updatedAt": "2026-06-17T10:00:00",
  "questions": [
    {
      "questionId": 1,
      "coverLetterId": 1,
      "questionOrder": 1,
      "questionText": "지원 동기를 작성해주세요.",
      "answerText": "지원 동기 답변입니다.",
      "maxLength": 700,
      "lengthUnit": "CHAR",
      "isSpaceIncluded": true,
      "questionType": "MOTIVATION",
      "createdAt": "2026-06-17T10:00:00",
      "updatedAt": "2026-06-17T10:00:00",
      "aiResults": [
        {
          "aiResultId": 1,
          "resultType": "QUESTION_ANALYSIS",
          "resultStatus": "SUCCESS",
          "result": {
            "questionType": "MOTIVATION"
          }
        }
      ]
    }
  ]
}
```

`CoverLetterQuestionResponse`에는 `aiResults: CoverLetterAiResultResponse[]`가 포함됩니다. 저장된 AI 결과가 없으면 빈 배열입니다.

`CoverLetterExperienceRecommendationResponse`

```json
{
  "experienceId": 1,
  "title": "SSAFY 관통 프로젝트",
  "relevanceScore": 91,
  "reason": "문항이 직무 역량과 문제 해결 경험을 요구합니다.",
  "usageSuggestion": "API 설계와 협업 경험을 중심으로 답변에 활용하세요."
}
```

## Resume

Base path: `/resumes`

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/` | Yes | 내 이력 전체 조회 | - | `200 ResumeResponse` |
| `GET` | `/skills/options` | Yes | 기술 선택 목록 조회 | - | `200 ResumeSkill[]` |
| `POST` | `/educations` | Yes | 학력 등록 | `ResumeEducationRequest` | `201 Created` |
| `PATCH` | `/educations/{educationId}` | Yes | 학력 수정 | `ResumeEducationRequest` | `204 No Content` |
| `DELETE` | `/educations/{educationId}` | Yes | 학력 삭제 | - | `204 No Content` |
| `POST` | `/educations/{educationId}/files` | Yes | 파일 업로드 후 학력 증빙 연결 | `multipart/form-data` | `201 FileResponse` |
| `POST` | `/educations/{educationId}/files/{fileId}` | Yes | 기존 파일 학력 증빙 연결 | - | `201 Created` |
| `DELETE` | `/educations/{educationId}/files/{fileId}` | Yes | 학력 증빙 연결 해제 | - | `204 No Content` |
| `POST` | `/trainings` | Yes | 교육 이수 등록 | `ResumeTrainingRequest` | `201 Created` |
| `PATCH` | `/trainings/{trainingId}` | Yes | 교육 이수 수정 | `ResumeTrainingRequest` | `204 No Content` |
| `DELETE` | `/trainings/{trainingId}` | Yes | 교육 이수 삭제 | - | `204 No Content` |
| `POST` | `/trainings/{trainingId}/files` | Yes | 파일 업로드 후 교육 이수 증빙 연결 | `multipart/form-data` | `201 FileResponse` |
| `POST` | `/trainings/{trainingId}/files/{fileId}` | Yes | 기존 파일 교육 이수 증빙 연결 | - | `201 Created` |
| `DELETE` | `/trainings/{trainingId}/files/{fileId}` | Yes | 교육 이수 증빙 연결 해제 | - | `204 No Content` |
| `POST` | `/careers` | Yes | 경력 등록 | `ResumeCareerRequest` | `201 Created` |
| `PATCH` | `/careers/{careerId}` | Yes | 경력 수정 | `ResumeCareerRequest` | `204 No Content` |
| `DELETE` | `/careers/{careerId}` | Yes | 경력 삭제 | - | `204 No Content` |
| `POST` | `/careers/{careerId}/files` | Yes | 파일 업로드 후 경력 증빙 연결 | `multipart/form-data` | `201 FileResponse` |
| `POST` | `/careers/{careerId}/files/{fileId}` | Yes | 기존 파일 경력 증빙 연결 | - | `201 Created` |
| `DELETE` | `/careers/{careerId}/files/{fileId}` | Yes | 경력 증빙 연결 해제 | - | `204 No Content` |
| `POST` | `/activities` | Yes | 활동 등록 | `ResumeActivityRequest` | `201 Created` |
| `PATCH` | `/activities/{activityId}` | Yes | 활동 수정 | `ResumeActivityRequest` | `204 No Content` |
| `DELETE` | `/activities/{activityId}` | Yes | 활동 삭제 | - | `204 No Content` |
| `POST` | `/activities/{activityId}/files` | Yes | 파일 업로드 후 활동 증빙 연결 | `multipart/form-data` | `201 FileResponse` |
| `POST` | `/activities/{activityId}/files/{fileId}` | Yes | 기존 파일 활동 증빙 연결 | - | `201 Created` |
| `DELETE` | `/activities/{activityId}/files/{fileId}` | Yes | 활동 증빙 연결 해제 | - | `204 No Content` |
| `POST` | `/awards` | Yes | 수상 등록 | `ResumeAwardRequest` | `201 Created` |
| `PATCH` | `/awards/{awardId}` | Yes | 수상 수정 | `ResumeAwardRequest` | `204 No Content` |
| `DELETE` | `/awards/{awardId}` | Yes | 수상 삭제 | - | `204 No Content` |
| `POST` | `/awards/{awardId}/files` | Yes | 파일 업로드 후 수상 증빙 연결 | `multipart/form-data` | `201 FileResponse` |
| `POST` | `/awards/{awardId}/files/{fileId}` | Yes | 기존 파일 수상 증빙 연결 | - | `201 Created` |
| `DELETE` | `/awards/{awardId}/files/{fileId}` | Yes | 수상 증빙 연결 해제 | - | `204 No Content` |
| `POST` | `/certifications` | Yes | 자격증 등록 | `ResumeCertificationRequest` | `201 Created` |
| `PATCH` | `/certifications/{certificationId}` | Yes | 자격증 수정 | `ResumeCertificationRequest` | `204 No Content` |
| `DELETE` | `/certifications/{certificationId}` | Yes | 자격증 삭제 | - | `204 No Content` |
| `POST` | `/certifications/{certificationId}/files` | Yes | 파일 업로드 후 자격증 증빙 연결 | `multipart/form-data` | `201 FileResponse` |
| `POST` | `/certifications/{certificationId}/files/{fileId}` | Yes | 기존 파일 자격증 증빙 연결 | - | `201 Created` |
| `DELETE` | `/certifications/{certificationId}/files/{fileId}` | Yes | 자격증 증빙 연결 해제 | - | `204 No Content` |
| `POST` | `/language-scores` | Yes | 어학 점수 등록 | `ResumeLanguageScoreRequest` | `201 Created` |
| `PATCH` | `/language-scores/{languageScoreId}` | Yes | 어학 점수 수정 | `ResumeLanguageScoreRequest` | `204 No Content` |
| `DELETE` | `/language-scores/{languageScoreId}` | Yes | 어학 점수 삭제 | - | `204 No Content` |
| `POST` | `/language-scores/{languageScoreId}/files` | Yes | 파일 업로드 후 어학 점수 증빙 연결 | `multipart/form-data` | `201 FileResponse` |
| `POST` | `/language-scores/{languageScoreId}/files/{fileId}` | Yes | 기존 파일 어학 점수 증빙 연결 | - | `201 Created` |
| `DELETE` | `/language-scores/{languageScoreId}/files/{fileId}` | Yes | 어학 점수 증빙 연결 해제 | - | `204 No Content` |
| `POST` | `/skills` | Yes | 보유 기술 등록 | `ResumeUserSkillRequest` | `201 Created` |
| `PATCH` | `/skills/{skillId}` | Yes | 기술 숙련도 수정 | `ResumeUserSkillRequest` | `204 No Content` |
| `DELETE` | `/skills/{skillId}` | Yes | 기술 삭제 | - | `204 No Content` |

`ResumeResponse`

```json
{
  "educations": [],
  "trainings": [],
  "careers": [],
  "activities": [],
  "awards": [],
  "certifications": [],
  "languageScores": [],
  "skills": []
}
```

이력서 항목별 요청 필드:

| Request | Fields |
| --- | --- |
| `ResumeEducationRequest` | `schoolName`, `major`, `degree`, `admissionDate`, `graduationDate`, `status`, `gpa`, `maxGpa` |
| `ResumeTrainingRequest` | `institution`, `name`, `startDate`, `endDate`, `description` |
| `ResumeCareerRequest` | `companyName`, `department`, `position`, `startDate`, `endDate`, `current`, `description` |
| `ResumeActivityRequest` | `activityType`, `title`, `organization`, `role`, `startDate`, `endDate`, `description`, `achievement` |
| `ResumeAwardRequest` | `name`, `organization`, `awardDate`, `description` |
| `ResumeCertificationRequest` | `name`, `issuer`, `acquiredDate`, `expirationDate`, `certificationNo` |
| `ResumeLanguageScoreRequest` | `language`, `testName`, `score`, `acquiredDate`, `expirationDate` |
| `ResumeUserSkillRequest` | `skillId`, `level` |

`ResumeActivityRequest.activityType`은 자유 문자열이 아니라 `ResumeActivityType` enum 값입니다.

```json
{
  "activityType": "PROJECT",
  "title": "ApplyMate 서비스 개발",
  "organization": "SSAFY",
  "role": "Backend Developer",
  "startDate": "2026-06-01",
  "endDate": "2026-07-31",
  "description": "취업 관리 서비스를 개발했습니다.",
  "achievement": "이력서, 자기소개서, 파일 연결 기능을 구현했습니다."
}
```

증빙 파일이 연결되는 응답 항목은 `files: FileResponse[]`를 포함할 수 있습니다. 현재 코드 기준 포함 대상은 `educations`, `trainings`, `careers`, `activities`, `awards`, `certifications`, `languageScores`입니다.

## File

Base path: `/files`

로그인 사용자의 파일 기준으로 동작합니다.

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `POST` | `/` | Yes | 파일 업로드 | `multipart/form-data` | `201 FileResponse` |
| `GET` | `/` | Yes | 파일 목록 조회 | - | `200 FileResponse[]` |
| `GET` | `/{fileId}` | Yes | 브라우저에서 파일 내용 확인 | - | `200 Resource` |
| `GET` | `/{fileId}/download` | Yes | 파일 다운로드 | - | `200 Resource` |
| `DELETE` | `/{fileId}` | Yes | 파일 삭제 | - | `204 No Content` |

`POST /files`

Form data:

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `file` | File | Yes | 업로드할 파일 |
| `fileType` | String | Yes | `FileType` enum 값 |

단일 파일 최대 크기는 `20MB`, 전체 multipart 요청 최대 크기는 `50MB`입니다.

`FileResponse`

```json
{
  "fileId": 1,
  "originalName": "resume.pdf",
  "fileType": "RESUME",
  "size": 245760,
  "createdAt": "2026-06-19T10:00:00",
  "updatedAt": "2026-06-19T10:00:00"
}
```

`GET /files/{fileId}`는 원본 MIME type과 `Content-Disposition: inline` 헤더로 파일 데이터를 반환합니다.

`GET /files/{fileId}/download`는 원본 MIME type과 `Content-Disposition: attachment` 헤더로 파일 데이터를 반환합니다.

두 응답 모두 JSON이 아닌 binary `Resource`입니다. 프론트에서는 `Blob`으로 처리해야 합니다.

## Admin User

Base path: `/admin/users`

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `GET` | `?status={status}` | Admin | 사용자 목록 조회 | Query 선택 | `200 UserResponse[]` |
| `GET` | `/{userId}` | Admin | 사용자 상세 조회 | - | `200 UserResponse` |
| `PATCH` | `/{userId}` | Admin | 사용자 정보 수정 | `UserUpdateRequest` | `204 No Content` |
| `PATCH` | `/{userId}/password` | Admin | 사용자 비밀번호 변경 | `AdminPasswordResetRequest` | `204 No Content` |
| `DELETE` | `/{userId}` | Admin | 사용자 탈퇴 처리 | - | `204 No Content` |

`AdminPasswordResetRequest`

```json
{
  "newPassword": "newPassword1234"
}
```
