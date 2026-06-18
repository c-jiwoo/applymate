# ApplyMate Frontend API Reference

컨트롤러 기준으로 프론트엔드 연동에 필요한 API를 정리한 문서입니다.

- Base URL: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- JSON 요청 헤더: `Content-Type: application/json`
- 인증 필요 API: `Authorization: Bearer {accessToken}`
- 로그인 성공 시 refresh token은 `Set-Cookie: refreshToken=...; Path=/auth; HttpOnly; SameSite=Lax`로 내려갑니다.
- 토큰 재발급은 refresh token 쿠키가 함께 전송되어야 합니다.
- 날짜 형식: `LocalDate`는 `YYYY-MM-DD`, `LocalDateTime`은 `YYYY-MM-DDTHH:mm:ss`
- 공개 API: `/auth/signup`, `/auth/login`, `/auth/reissue`, `/jobs/**`, `/users/check-login-id`, `/users/check-email`, Swagger 문서
- 그 외 API는 Spring Security 기준으로 인증이 필요합니다. `/admin/**`는 `ADMIN` 권한이 필요합니다.

## 공통 응답

### 에러 응답

비즈니스 예외는 아래 형식으로 반환됩니다.

```json
{
  "success": false,
  "status": 404,
  "code": "USER_001",
  "message": "존재하지 않는 사용자입니다."
}
```

인증/인가 필터에서 막히는 경우는 현재 아래처럼 `code`, `message`만 반환됩니다.

```json
{
  "code": "AUTH_005",
  "message": "유효하지 않은 토큰입니다."
}
```

주요 에러 코드:

| Code | HTTP | Message |
| --- | ---: | --- |
| `AUTH_001` | 409 | 이미 사용 중인 아이디입니다. |
| `AUTH_002` | 409 | 이미 사용 중인 이메일입니다. |
| `AUTH_003` | 400 | 회원가입에 실패했습니다. |
| `AUTH_004` | 401 | 아이디 또는 비밀번호가 일치하지 않습니다. |
| `AUTH_005` | 401 | 유효하지 않은 토큰입니다. |
| `AUTH_006` | 403 | 접근 권한이 없습니다. |
| `USER_001` | 404 | 존재하지 않는 사용자입니다. |
| `COVER_LETTER_001` | 404 | 자기소개서를 찾을 수 없습니다. |
| `COVER_LETTER_002` | 404 | 자기소개서 문항을 찾을 수 없습니다. |
| `FILE_001` | 404 | 파일을 찾을 수 없습니다. |
| `FILE_002` | 400 | 업로드할 파일이 비어 있습니다. |
| `FILE_003` | 500 | 파일 업로드에 실패했습니다. |
| `FILE_004` | 500 | 파일을 읽는 중 오류가 발생했습니다. |
| `FILE_005` | 500 | 파일 삭제에 실패했습니다. |
| `FILE_006` | 413 | 파일 크기가 허용된 최대 크기를 초과했습니다. |
| `FILE_007` | 400 | 파일명이 올바르지 않습니다. |
| `FILE_008` | 400 | 파일 저장 경로가 올바르지 않습니다. |
| `EXPERIENCE_001` | 404 | 경험을 찾을 수 없습니다. |
| `EXPERIENCE_002` | 404 | 태그를 찾을 수 없습니다. |
| `EXPERIENCE_003` | 404 | 경험 태그 연결 정보를 찾을 수 없습니다. |
| `EXPERIENCE_004` | 409 | 이미 연결된 태그입니다. |
| `JOB_001` | 404 | 공고를 찾을 수 없습니다. |
| `COMMON_001` | 400 | 잘못된 요청입니다. |
| `COMMON_999` | 500 | 서버 내부 오류가 발생했습니다. |

### Enum

`ExperienceType`

| Value | Label |
| --- | --- |
| `PROJECT` | 프로젝트 |
| `INTERNSHIP` | 인턴십 |
| `ACTIVITY` | 대외활동 |
| `CLUB` | 동아리 |
| `EDUCATION` | 교육 |
| `COMPETITION` | 공모전/수상 |
| `ETC` | 기타 |

`CoverLetterStatus`: `DRAFT`, `COMPLETED`, `SUBMITTED`

`CoverLetterQuestionType`: `MOTIVATION`, `CAREER_PLAN`, `EXPERIENCE`, `STRENGTH`, `WEAKNESS`, `COLLABORATION`, `PROBLEM_SOLVING`, `CHALLENGE`, `GROWTH`, `PERSONALITY`, `JOB_FIT`, `COMPANY_FIT`, `OTHER`

`RecruitmentStatus`: `OPEN`, `CLOSED`, `UNKNOWN`

`FileType`: `RESUME`, `PORTFOLIO`, `EDUCATION_PROOF`, `TRAINING_PROOF`, `CERTIFICATION_PROOF`, `LANGUAGE_SCORE_PROOF`, `AWARD_PROOF`, `CAREER_PROOF`, `ACTIVITY_PROOF`, `EXPERIENCE_PROOF`, `COVER_LETTER`, `APPLICATION`, `ETC`

## Auth

Base path: `/auth`

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `POST` | `/signup` | No | 회원가입 | `UserCreateRequest` | `201 UserResponse` |
| `POST` | `/login` | No | 로그인 | `AuthLoginRequest` | `200 AuthLoginResponse` + refresh token cookie |
| `POST` | `/logout` | Optional | 로그아웃 | - | `204 No Content` + expired refresh token cookie |
| `POST` | `/reissue` | Cookie | access token 재발급 | - | `200 AuthReissueResponse` |

### `POST /auth/signup`

Request:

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

Response:

```json
{
  "loginId": "ssafy",
  "email": "ssafy@ssafy.com",
  "name": "김싸피",
  "phone": "010-1234-5678",
  "preferredJob": "백엔드",
  "role": "USER"
}
```

### `POST /auth/login`

Request:

```json
{
  "loginId": "ssafy",
  "password": "1234"
}
```

Response:

```json
{
  "accessToken": "eyJ...",
  "tokenType": "Bearer",
  "role": "USER"
}
```

### `POST /auth/reissue`

Request cookie: `refreshToken`

Response:

```json
{
  "accessToken": "eyJ...",
  "tokenType": "Bearer"
}
```

## User

Base path: `/users`

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/check-login-id?loginId={loginId}` | No | 아이디 중복 확인. `true`면 사용 중 | - | `200 boolean` |
| `GET` | `/check-email?email={email}` | No | 이메일 중복 확인. `true`면 사용 중 | - | `200 boolean` |
| `GET` | `/me` | Yes | 내 정보 조회 | - | `200 UserResponse` |
| `PATCH` | `/me` | Yes | 내 정보 변경 | `UserUpdateRequest` | `204 No Content` |
| `PATCH` | `/me/password` | Yes | 내 비밀번호 변경 | `UserPasswordUpdateRequest` | `204 No Content` |
| `DELETE` | `/me` | Yes | 회원 탈퇴 | - | `204 No Content` |

`UserUpdateRequest`:

```json
{
  "email": "new@ssafy.com",
  "name": "이싸피",
  "phone": "010-1111-2222",
  "preferredJob": "프론트엔드"
}
```

`UserPasswordUpdateRequest`:

```json
{
  "password": "newPassword1234"
}
```

## Admin User

Base path: `/admin/users`

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `GET` | `?status={status}` | Yes/Admin | 사용자 목록 조회 | - | `200 UserResponse[]` |
| `GET` | `/{userId}` | Yes/Admin | 사용자 상세 조회 | - | `200 UserResponse` |
| `PATCH` | `/{userId}` | Yes/Admin | 사용자 정보 변경 | `UserUpdateRequest` | `204 No Content` |
| `PATCH` | `/{userId}/password` | Yes/Admin | 사용자 비밀번호 변경 | `UserPasswordUpdateRequest` | `204 No Content` |
| `DELETE` | `/{userId}` | Yes/Admin | 사용자 탈퇴 처리 | - | `204 No Content` |

## Job

Base path: `/jobs`

공개 API이며 승인된 채용공고만 조회됩니다.

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `GET` | `?recruitmentStatus={status}` | No | 공고 목록 조회 | Query: `OPEN`, `CLOSED`, `UNKNOWN` (선택) | `200 JobListResponse[]` |
| `GET` | `/{jobId}` | No | 공고 상세 조회 | - | `200 JobDetailResponse` |

`recruitmentStatus`를 생략하면 승인된 전체 공고를 반환합니다.

- `OPEN`: 마감일이 없거나 현재 시각 이후인 공고
- `CLOSED`: 마감일이 현재 시각보다 이전인 공고
- `UNKNOWN`: 마감일이 없는 공고

현재 구현상 `OPEN` 필터 결과에는 마감일이 없는 공고도 포함되며, 해당 항목의 응답 `recruitmentStatus` 값은 `UNKNOWN`입니다.

`JobListResponse`:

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

AI 분석 결과가 없는 경우 `qualificationKeywords`, `preferenceKeywords`는 `null`일 수 있습니다.

`JobDetailResponse`:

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
  "processSummary": "서류 전형, 기술 면접, 최종 면접 순으로 진행됩니다."
}
```

AI 분석 결과가 없는 경우 `qualificationSummary`, `preferenceSummary`, `processSummary`는 `null`일 수 있습니다.

## Experience

Base path: `/experiences`

모든 API는 로그인 사용자의 데이터 기준으로 동작합니다.

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/` | Yes | 경험 목록 조회 | - | `200 ExperienceResponse[]` |
| `GET` | `/{experienceId}` | Yes | 경험 상세 조회 | - | `200 ExperienceResponse` |
| `POST` | `/` | Yes | 경험 등록 | `ExperienceRequest` | `201 ExperienceCreateResponse` |
| `PATCH` | `/{experienceId}` | Yes | 경험 수정 | `ExperienceRequest` | `204 No Content` |
| `DELETE` | `/{experienceId}` | Yes | 경험 삭제 | - | `204 No Content` |
| `POST` | `/{experienceId}/tags/{tagId}` | Yes | 경험 태그 연결 | - | `201 Created` |
| `DELETE` | `/{experienceId}/tags/{tagId}` | Yes | 경험 태그 연결 해제 | - | `204 No Content` |
| `GET` | `/tags` | Yes | 태그 목록 조회 | - | `200 TagResponse[]` |
| `POST` | `/tags` | Yes | 태그 등록 | `TagRequest` | `201 TagCreateResponse` |
| `PATCH` | `/tags/{tagId}` | Yes | 태그 수정 | `TagRequest` | `204 No Content` |
| `DELETE` | `/tags/{tagId}` | Yes | 태그 삭제 | - | `204 No Content` |

`ExperienceRequest`:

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

`ExperienceResponse`:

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
  ]
}
```

`ExperienceCreateResponse`:

```json
{
  "experienceId": 1
}
```

`TagRequest`:

```json
{
  "tagName": "금융권"
}
```

`TagCreateResponse`:

```json
{
  "tagId": 1
}
```

## Cover Letter

Base path: `/cover-letters`

모든 API는 로그인 사용자의 자기소개서 기준으로 동작합니다.

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `POST` | `/` | Yes | 자기소개서 생성 | `CoverLetterCreateRequest` | `201 Long` |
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

`CoverLetterCreateRequest` / `CoverLetterUpdateRequest`:

```json
{
  "jobId": null,
  "companyName": "네이버",
  "position": "백엔드 개발",
  "deadline": "2026-06-30T23:59:00",
  "status": "DRAFT"
}
```

생성 응답은 JSON 객체가 아니라 숫자 ID입니다.

```json
1
```

`CoverLetterResponse`:

```json
{
  "coverLetterId": 1,
  "jobId": null,
  "deadline": "2026-06-30T23:59:00",
  "companyName": "네이버",
  "position": "백엔드 개발",
  "status": "DRAFT",
  "createdAt": "2026-06-17T10:00:00",
  "updatedAt": "2026-06-17T10:00:00"
}
```

`CoverLetterQuestionCreateRequest` / `CoverLetterQuestionUpdateRequest`:

```json
{
  "questionOrder": 1,
  "questionText": "지원한 직무를 선택한 이유와 본인의 강점을 작성해주세요.",
  "answerText": "Spring Boot와 MyBatis를 활용해 REST API를 구현한 경험을 바탕으로 백엔드 개발 직무에 기여하고자 합니다.",
  "maxLength": 700,
  "lengthUnit": "CHAR",
  "isSpaceIncluded": true,
  "questionType": "MOTIVATION"
}
```

문항 생성 응답도 숫자 ID입니다.

```json
10
```

`CoverLetterDetailResponse`:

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
      "questionId": 10,
      "coverLetterId": 1,
      "questionText": "지원한 직무를 선택한 이유와 본인의 강점을 작성해주세요.",
      "answerText": "답변 내용",
      "questionOrder": 1,
      "maxLength": 700,
      "lengthUnit": "CHAR",
      "isSpaceIncluded": true,
      "questionType": "MOTIVATION",
      "createdAt": "2026-06-17T10:00:00",
      "updatedAt": "2026-06-17T10:00:00"
    }
  ]
}
```

`CoverLetterQuestionAnalyzeResponse`:

```json
{
  "questionId": 10,
  "questionType": "MOTIVATION",
  "keywords": ["지원동기", "직무", "강점"],
  "reason": "문항이 지원 직무 선택 이유와 강점을 요구합니다."
}
```

`CoverLetterSimilarQuestionResponse`:

```json
{
  "questionId": 11,
  "coverLetterId": 2,
  "questionText": "본인의 직무 역량을 설명해주세요.",
  "answerText": "답변 내용",
  "questionType": "STRENGTH",
  "similarityScore": 82,
  "reason": "직무 역량과 강점 설명을 요구하는 점이 유사합니다."
}
```

## Resume

Base path: `/resumes`

모든 API는 로그인 사용자의 이력 기준으로 동작합니다.

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/` | Yes | 내 이력 전체 조회 | - | `200 ResumeResponse` |
| `GET` | `/skills/options` | Yes | 기술 선택 목록 조회 | - | `200 ResumeSkill[]` |
| `POST` | `/educations` | Yes | 학력 등록 | `ResumeEducationRequest` | `201 Created` |
| `PATCH` | `/educations/{educationId}` | Yes | 학력 수정 | `ResumeEducationRequest` | `204 No Content` |
| `DELETE` | `/educations/{educationId}` | Yes | 학력 삭제 | - | `204 No Content` |
| `POST` | `/trainings` | Yes | 교육 이수 등록 | `ResumeTrainingRequest` | `201 Created` |
| `PATCH` | `/trainings/{trainingId}` | Yes | 교육 이수 수정 | `ResumeTrainingRequest` | `204 No Content` |
| `DELETE` | `/trainings/{trainingId}` | Yes | 교육 이수 삭제 | - | `204 No Content` |
| `POST` | `/careers` | Yes | 경력 등록 | `ResumeCareerRequest` | `201 Created` |
| `PATCH` | `/careers/{careerId}` | Yes | 경력 수정 | `ResumeCareerRequest` | `204 No Content` |
| `DELETE` | `/careers/{careerId}` | Yes | 경력 삭제 | - | `204 No Content` |
| `POST` | `/activities` | Yes | 활동 등록 | `ResumeActivityRequest` | `201 Created` |
| `PATCH` | `/activities/{activityId}` | Yes | 활동 수정 | `ResumeActivityRequest` | `204 No Content` |
| `DELETE` | `/activities/{activityId}` | Yes | 활동 삭제 | - | `204 No Content` |
| `POST` | `/awards` | Yes | 수상 등록 | `ResumeAwardRequest` | `201 Created` |
| `PATCH` | `/awards/{awardId}` | Yes | 수상 수정 | `ResumeAwardRequest` | `204 No Content` |
| `DELETE` | `/awards/{awardId}` | Yes | 수상 삭제 | - | `204 No Content` |
| `POST` | `/certifications` | Yes | 자격증 등록 | `ResumeCertificationRequest` | `201 Created` |
| `PATCH` | `/certifications/{certificationId}` | Yes | 자격증 수정 | `ResumeCertificationRequest` | `204 No Content` |
| `DELETE` | `/certifications/{certificationId}` | Yes | 자격증 삭제 | - | `204 No Content` |
| `POST` | `/language-scores` | Yes | 어학 점수 등록 | `ResumeLanguageScoreRequest` | `201 Created` |
| `PATCH` | `/language-scores/{languageScoreId}` | Yes | 어학 점수 수정 | `ResumeLanguageScoreRequest` | `204 No Content` |
| `DELETE` | `/language-scores/{languageScoreId}` | Yes | 어학 점수 삭제 | - | `204 No Content` |
| `POST` | `/skills` | Yes | 보유 기술 등록 | `ResumeUserSkillRequest` | `201 Created` |
| `PATCH` | `/skills/{skillId}` | Yes | 기술 숙련도 수정 | `ResumeUserSkillRequest` | `204 No Content` |
| `DELETE` | `/skills/{skillId}` | Yes | 기술 삭제 | - | `204 No Content` |

`ResumeResponse`:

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

`ResumeSkill`:

```json
{
  "skillId": 1,
  "name": "Java"
}
```

### Resume Request DTOs

`ResumeEducationRequest`:

```json
{
  "schoolName": "한국대학교",
  "major": "컴퓨터공학과",
  "degree": "학사",
  "admissionDate": "2020-03-02",
  "graduationDate": "2024-02-20",
  "status": "졸업",
  "gpa": 4.25,
  "maxGpa": 4.5
}
```

`ResumeTrainingRequest`:

```json
{
  "institution": "SSAFY",
  "name": "삼성 청년 SW·AI 아카데미",
  "startDate": "2026-01-01",
  "endDate": "2026-12-31",
  "description": "Java, Spring Boot, Vue 기반 웹 개발 과정을 이수했습니다."
}
```

`ResumeCareerRequest`:

```json
{
  "companyName": "ApplyMate",
  "department": "백엔드팀",
  "position": "백엔드 개발 인턴",
  "startDate": "2025-01-01",
  "endDate": "2025-06-30",
  "current": false,
  "description": "문서 업로드 API를 개발했습니다."
}
```

`ResumeActivityRequest`:

```json
{
  "activityType": "PROJECT",
  "title": "OOO 서비스 개발",
  "organization": "SSAFY",
  "role": "백엔드 개발",
  "startDate": "2026-05-01",
  "endDate": "2026-06-30",
  "description": "Spring Boot와 Vue를 활용해 OO 서비스를 개발했습니다.",
  "achievement": "OO 관리 API와 OOO 관리 기능을 구현했습니다."
}
```

`ResumeAwardRequest`:

```json
{
  "name": "교내 해커톤 동상",
  "organization": "한국대학교",
  "awardDate": "2025-11-15",
  "description": "OOO 서비스를 개발하여 수상했습니다."
}
```

`ResumeCertificationRequest`:

```json
{
  "name": "SQLD",
  "issuer": "한국데이터산업진흥원",
  "acquiredDate": "2025-05-30",
  "expirationDate": "2027-05-30",
  "certificationNo": "SQLD-2025-000001"
}
```

`ResumeLanguageScoreRequest`:

```json
{
  "language": "영어",
  "testName": "TOEIC",
  "score": "850",
  "acquiredDate": "2025-03-15",
  "expirationDate": "2027-03-15"
}
```

`ResumeUserSkillRequest`:

```json
{
  "skillId": 1,
  "level": "중"
}
```

### Resume Response Item Fields

| Type | Fields |
| --- | --- |
| `ResumeEducationResponse` | `educationId`, `schoolName`, `major`, `degree`, `admissionDate`, `graduationDate`, `status`, `gpa`, `maxGpa` |
| `ResumeTrainingResponse` | `trainingId`, `institution`, `name`, `startDate`, `endDate`, `description` |
| `ResumeCareerResponse` | `careerId`, `companyName`, `department`, `position`, `startDate`, `endDate`, `current`, `description` |
| `ResumeActivityResponse` | `activityId`, `activityType`, `title`, `organization`, `role`, `startDate`, `endDate`, `description`, `achievement` |
| `ResumeAwardResponse` | `awardId`, `name`, `organization`, `awardDate`, `description` |
| `ResumeCertificationResponse` | `certificationId`, `name`, `issuer`, `acquiredDate`, `expirationDate`, `certificationNo` |
| `ResumeLanguageScoreResponse` | `languageScoreId`, `language`, `testName`, `score`, `acquiredDate`, `expirationDate` |
| `ResumeUserSkillResponse` | `skillId`, `level` |

## File

Base path: `/files`

모든 API는 로그인 사용자의 파일 기준으로 동작합니다.

| Method | Path | Auth | Description | Request | Response |
| --- | --- | --- | --- | --- | --- |
| `POST` | `/` | Yes | 파일 업로드 | `multipart/form-data` | `201 FileResponse` |
| `GET` | `/` | Yes | 파일 목록 조회 | - | `200 FileResponse[]` |
| `GET` | `/{fileId}` | Yes | 브라우저에서 파일 내용 확인 | - | `200 Resource` |
| `GET` | `/{fileId}/download` | Yes | 파일 다운로드 | - | `200 Resource` |
| `DELETE` | `/{fileId}` | Yes | 파일 삭제 | - | `204 No Content` |

### `POST /files`

요청 헤더:

```text
Content-Type: multipart/form-data
Authorization: Bearer {accessToken}
```

Form data:

| Field | Type | Required | Description |
| --- | --- | --- | --- |
| `file` | File | Yes | 업로드할 파일 |
| `fileType` | String | Yes | `FileType` enum 값 |

단일 파일의 최대 크기는 `20MB`, 전체 multipart 요청의 최대 크기는 `50MB`입니다. 현재 별도의 확장자 제한은 없습니다.

업로드 응답:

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

`size`의 단위는 byte입니다. 파일 목록은 최근 수정된 파일부터 반환됩니다.

### 파일 확인 및 다운로드

`GET /files/{fileId}`는 원본 MIME type과 `Content-Disposition: inline` 헤더로 파일 데이터를 반환합니다.

`GET /files/{fileId}/download`는 원본 MIME type과 `Content-Disposition: attachment` 헤더로 파일 데이터를 반환합니다.

두 응답 모두 JSON이 아닌 binary `Resource`입니다. 프론트에서는 `Blob`으로 처리해야 합니다.
