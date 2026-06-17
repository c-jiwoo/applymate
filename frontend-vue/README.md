# frontend-vue

ApplyMate 프론트엔드 프로젝트입니다.

본 프로젝트는 `Vue 3`, `Vite`, `pnpm` 기반으로 구성되어 있습니다.

## 기술 스택

- Vue 3
- Vite
- Vue Router
- Pinia
- pnpm
- ESLint
- Prettier

## 권장 개발 환경

프론트엔드 개발은 VS Code 사용을 권장합니다.

- [VS Code](https://code.visualstudio.com/)
- [Vue (Official)](https://marketplace.visualstudio.com/items?itemName=Vue.volar)

기존에 Vetur 확장 프로그램이 설치되어 있다면 Vue Official 확장 프로그램과 충돌할 수 있으므로 비활성화합니다.

## 권장 브라우저 설정

Vue 컴포넌트 상태와 구조를 확인하기 위해 Vue Devtools 설치를 권장합니다.

- Chrome, Edge, Brave 등 Chromium 기반 브라우저
  - [Vue.js devtools](https://chromewebstore.google.com/detail/vuejs-devtools/nhdogjmejiglipccpnnnanhbledajbpd)
- Firefox
  - [Vue.js devtools](https://addons.mozilla.org/ko/firefox/addon/vue-js-devtools/)

## 프로젝트 실행 방법

### 1. 프론트엔드 폴더로 이동

프로젝트 루트에서 프론트엔드 폴더로 이동합니다.

```sh
cd frontend-vue
```

### 2. 패키지 설치

```sh
pnpm install
```

`node_modules`는 Git에 올리지 않습니다.  
각자 로컬 환경에서 `pnpm install` 명령어로 설치합니다.

패키지 버전 관리를 위해 `pnpm-lock.yaml` 파일은 Git에 포함합니다.

### 3. 환경변수 파일 생성

`.env.example` 파일을 복사하여 `.env.local` 파일을 생성합니다.

```sh
cp .env.example .env.local
```

`.env.local` 예시입니다.

```env
VITE_API_BASE_URL=http://localhost:8080
```

`.env.local`은 개인 로컬 환경 설정 파일이므로 Git에 올리지 않습니다.

### 4. 개발 서버 실행

```sh
pnpm dev
```

기본 실행 주소는 다음과 같습니다.

```text
http://localhost:5173
```

## 주요 명령어

### 개발 서버 실행

```sh
pnpm dev
```

### 빌드

```sh
pnpm build
```

### 린트 검사

```sh
pnpm lint
```

### 코드 포맷팅

```sh
pnpm format
```

## 프로젝트 구조

프론트엔드는 화면과 역할 중심의 디렉터리 구조를 사용합니다.

```text
frontend-vue
 ├─ public
 │
 └─ src
     ├─ assets
     ├─ components
     ├─ router
     ├─ stores
     ├─ views
     ├─ App.vue
     └─ main.js
```

## 디렉터리 역할

| 디렉터리 | 설명 |
| --- | --- |
| `public` | 정적 파일 관리 |
| `src/assets` | 이미지, CSS 등 정적 리소스 관리 |
| `src/components` | 재사용 가능한 Vue 컴포넌트 관리 |
| `src/router` | Vue Router 설정 및 페이지 경로 관리 |
| `src/stores` | Pinia 기반 전역 상태 관리 |
| `src/views` | 라우터와 연결되는 페이지 단위 화면 관리 |
| `src/App.vue` | 최상위 Vue 컴포넌트 |
| `src/main.js` | Vue 애플리케이션 진입점 |

## components 구조

`components`는 여러 화면에서 재사용할 수 있는 컴포넌트를 관리합니다.

```text
components
 ├─ common
 └─ layout
```

| 디렉터리 | 설명 |
| --- | --- |
| `components/common` | 버튼, 입력창, 모달 등 공통 UI 컴포넌트 |
| `components/layout` | 헤더, 사이드바, 전체 레이아웃 등 화면 배치 관련 컴포넌트 |

## views 구조

`views`는 라우터와 연결되는 페이지 단위 컴포넌트를 관리합니다.

초기 화면 구조는 다음과 같습니다.

```text
views
 ├─ HomeView.vue
 ├─ LoginView.vue
 └─ SignupView.vue
```

페이지가 많아질 경우 기능별 하위 디렉터리로 분리할 수 있습니다.

```text
views
 ├─ resume
 │   ├─ ResumeListView.vue
 │   ├─ ResumeDetailView.vue
 │   └─ ResumeFormView.vue
 │
 └─ experience
     ├─ ExperienceListView.vue
     ├─ ExperienceDetailView.vue
     └─ ExperienceFormView.vue
```

## api 구조

백엔드 API 요청 코드는 `src/api`에서 관리합니다.

도메인별로 파일을 분리하여 API 호출 책임을 명확히 합니다.

```text
api
 ├─ axios.js
 ├─ auth.js
 ├─ user.js
 ├─ resume.js
 ├─ experience.js
 ├─ coverletter.js
 ├─ job.js
 └─ application.js
```

| 파일 | 설명 |
| --- | --- |
| `axios.js` | Axios 인스턴스 및 공통 설정 |
| `auth.js` | 로그인, 회원가입, 토큰 재발급, 로그아웃 API |
| `user.js` | 회원 정보 조회 및 수정 API |
| `resume.js` | 이력서 관련 API |
| `experience.js` | 경험 정리 관련 API |
| `coverletter.js` | 자기소개서 관련 API |
| `job.js` | 채용공고 관련 API |
| `application.js` | 지원 내역 관련 API |

초기 단계에서는 최소 구조를 유지하고, 기능이 확장될 때 필요한 디렉터리와 파일을 추가합니다.

## stores 구조

`stores`는 Pinia를 사용하여 전역 상태를 관리합니다.

```text
stores
 └─ auth.js
```

| 파일 | 설명 |
| --- | --- |
| `auth.js` | 로그인 상태, Access Token 등 인증 관련 전역 상태 관리 |

초기 단계에서는 전역 상태가 필요한 기능이 생길 때 파일을 추가합니다.

## Git 관리 기준

Git에 포함하지 않는 주요 파일은 다음과 같습니다.

```text
node_modules/
dist/
.vite/
.env
.env.local
*.local
```

Git에 포함해야 하는 주요 파일은 다음과 같습니다.

```text
package.json
pnpm-lock.yaml
.env.example
src/
public/
```

## 참고

Vite 설정은 `vite.config.js` 파일에서 관리합니다.
