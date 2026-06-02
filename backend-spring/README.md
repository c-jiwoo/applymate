# ApplyMate

취업 준비 과정에서 생성되는 자소서, 경험, 지원 이력, 파일 데이터를 통합 관리하는 서비스입니다.

## Project Structure

```text
final-project-team6
 ├─ backend-spring
 ├─ frontend-vue
 ├─ docs
 ├─ README.md
 └─ .gitignore
```

---

## Backend Local Setup

### 1. 로컬 설정 파일 생성

`application-local-example.properties` 파일을 복사하여 `application-local.properties` 파일을 생성합니다.

```bash
cp backend-spring/src/main/resources/application-local-example.properties backend-spring/src/main/resources/application-local.properties
```

생성한 `application-local.properties` 파일에 본인의 MySQL 계정 정보를 입력합니다.

```properties
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
```

`application-local.properties` 파일은 Git에 업로드하지 않습니다.

---

### 2. MySQL 데이터베이스 생성

초기 테이블 생성 SQL은 아래 파일을 참고합니다.

```text
backend-spring/src/main/resources/scripts/apply_mate_schema.sql
```

---

### 3. Backend 서버 실행

```bash
cd backend-spring
./mvnw spring-boot:run
```

또는 STS에서 `ApplyMateApplication.java`를 실행합니다.

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

---

## Backend - Spring Boot 패키지 구조

본 프로젝트는 **기능 중심 패키지 구조**를 사용합니다.

```text
com.ssafy.applymate
 ├─ global
 │   ├─ config
 │   ├─ exception
 │   ├─ response
 │   └─ util
 │
 └─ domain
     ├─ auth
     ├─ user
     ├─ resume
     ├─ experience
     ├─ coverletter
     ├─ file
     ├─ job
     ├─ application
     └─ admin
```

### 패키지 역할

| 패키지               | 설명                                   |
| -------------------- | -------------------------------------- |
| `global.config`      | Swagger, CORS 등 전역 설정             |
| `global.exception`   | 전역 예외 처리, 커스텀 예외, 에러 코드 |
| `global.response`    | 공통 응답 형식                         |
| `global.util`        | 공통 유틸 클래스                       |
| `domain.auth`        | 로그인, 회원가입, 인증 관련 기능       |
| `domain.user`        | 회원 정보 조회 및 수정                 |
| `domain.resume`      | 이력서 정보 관리                       |
| `domain.experience`  | 경험 정리 관리                         |
| `domain.coverletter` | 자기소개서 관리                        |
| `domain.file`        | 파일 업로드 및 관리                    |
| `domain.job`         | 채용공고 관리                          |
| `domain.application` | 지원 내역 관리                         |
| `domain.admin`       | 관리자 기능                            |

각 도메인 내부 구조는 다음과 같이 구성합니다.

```text
domain.user
 ├─ controller
 ├─ service
 ├─ mapper
 ├─ dto
 └─ entity
```
