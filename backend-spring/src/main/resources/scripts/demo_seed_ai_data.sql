-- Demo seed data for AI feature presentation.
-- MySQL 8.x / apply_mate schema.
--
-- Usage:
--   mysql -u <user> -p apply_mate < backend-spring/src/main/resources/scripts/demo_seed_ai_data.sql
--
-- Notes:
-- - Uses the default login user created by apply_mate_schema.sql: user / 1234
-- - Data is fictional and written as realistic job-preparation examples.
-- - Re-runnable: rows are inserted only when matching demo records do not already exist.

USE apply_mate;

-- Compatibility for local databases created before the AI helper tables were added.
-- These definitions match apply_mate_schema.sql and are no-ops on an up-to-date DB.
CREATE TABLE IF NOT EXISTS cover_letter_similar_questions (
    similar_question_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id BIGINT NOT NULL,
    similar_question_ref_id BIGINT NOT NULL,
    similarity_score INT NOT NULL,
    reason TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    INDEX idx_similar_questions_question_id (question_id),
    INDEX idx_similar_questions_ref_id (similar_question_ref_id),
    CONSTRAINT fk_similar_questions_question
        FOREIGN KEY (question_id) REFERENCES cover_letter_questions(question_id),
    CONSTRAINT fk_similar_questions_ref_question
        FOREIGN KEY (similar_question_ref_id) REFERENCES cover_letter_questions(question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cover_letter_experience_recommendations (
    recommendation_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id BIGINT NOT NULL,
    experience_id BIGINT NOT NULL,
    relevance_score INT NOT NULL,
    reason TEXT NULL,
    usage_suggestion TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    INDEX idx_exp_recommendations_question_id (question_id),
    INDEX idx_exp_recommendations_experience_id (experience_id),
    CONSTRAINT fk_exp_recommendations_question
        FOREIGN KEY (question_id) REFERENCES cover_letter_questions(question_id),
    CONSTRAINT fk_exp_recommendations_experience
        FOREIGN KEY (experience_id) REFERENCES experiences(experience_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cover_letter_drafts (
    draft_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id BIGINT NOT NULL,
    draft_text TEXT NOT NULL,
    draft_order INT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    INDEX idx_cover_letter_drafts_question_id (question_id),
    CONSTRAINT fk_cover_letter_drafts_question
        FOREIGN KEY (question_id) REFERENCES cover_letter_questions(question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET @demo_user_id := (SELECT user_id FROM users WHERE login_id = 'user' LIMIT 1);
SET @admin_user_id := (SELECT user_id FROM users WHERE login_id = 'admin' LIMIT 1);

-- Earlier versions of this seed used DEMO here, but the application maps
-- source_site to JobSource enum values. Keep existing local rows compatible.
UPDATE jobs
SET source_site = 'ADMIN',
    updated_at = NOW()
WHERE source_site = 'DEMO'
  AND external_job_id LIKE 'DEMO-JOB-%';

-- ---------------------------------------------------------
-- 1. Extra skills and user skill levels
-- ---------------------------------------------------------

INSERT IGNORE INTO skills (name) VALUES
('JPA'),
('Redis'),
('Kafka'),
('Kubernetes'),
('TypeScript'),
('Node.js'),
('PostgreSQL'),
('MongoDB'),
('Elasticsearch'),
('Prometheus'),
('Grafana'),
('Linux'),
('Nginx'),
('CI/CD'),
('Figma'),
('TensorFlow'),
('Pandas'),
('Airflow');

INSERT INTO user_skills (user_id, skill_id, level)
SELECT @demo_user_id, s.skill_id, v.level
FROM (
    SELECT 'Java' AS name, 'ADVANCED' AS level UNION ALL
    SELECT 'Spring Boot', 'ADVANCED' UNION ALL
    SELECT 'MySQL', 'INTERMEDIATE' UNION ALL
    SELECT 'Redis', 'INTERMEDIATE' UNION ALL
    SELECT 'Docker', 'INTERMEDIATE' UNION ALL
    SELECT 'AWS', 'BASIC' UNION ALL
    SELECT 'Vue', 'INTERMEDIATE' UNION ALL
    SELECT 'React', 'BASIC' UNION ALL
    SELECT 'Python', 'INTERMEDIATE' UNION ALL
    SELECT 'CI/CD', 'INTERMEDIATE'
) v
JOIN skills s ON s.name = v.name
WHERE @demo_user_id IS NOT NULL
ON DUPLICATE KEY UPDATE
    level = VALUES(level),
    deleted_at = NULL,
    updated_at = NOW();

-- ---------------------------------------------------------
-- 2. Resume profile data
-- ---------------------------------------------------------

INSERT INTO educations (
    user_id, school_name, major, degree, admission_date, graduation_date, status, gpa, max_gpa
)
SELECT @demo_user_id, '한빛대학교', '컴퓨터공학과', '학사', '2019-03-01', '2025-02-14', '졸업', 4.12, 4.50
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM educations
      WHERE user_id = @demo_user_id AND school_name = '한빛대학교' AND major = '컴퓨터공학과' AND deleted_at IS NULL
  );

INSERT INTO trainings (user_id, institution, name, start_date, end_date, description)
SELECT @demo_user_id, '코리아 디지털 아카데미', '클라우드 기반 백엔드 엔지니어링 과정', '2024-01-08', '2024-06-28',
       'Spring Boot, Docker, AWS, 협업 개발 프로세스를 중심으로 실무형 프로젝트를 수행했다.'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM trainings
      WHERE user_id = @demo_user_id AND name = '클라우드 기반 백엔드 엔지니어링 과정' AND deleted_at IS NULL
  );

INSERT INTO certifications (user_id, name, issuer, acquired_date, expiration_date, certification_no)
SELECT @demo_user_id, 'SQLD', '한국데이터산업진흥원', '2024-06-21', NULL, 'SQLD-2024-DEMO'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM certifications
      WHERE user_id = @demo_user_id AND name = 'SQLD' AND deleted_at IS NULL
  );

INSERT INTO certifications (user_id, name, issuer, acquired_date, expiration_date, certification_no)
SELECT @demo_user_id, '정보처리기사', '한국산업인력공단', '2025-05-30', NULL, 'IP-2025-DEMO'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM certifications
      WHERE user_id = @demo_user_id AND name = '정보처리기사' AND deleted_at IS NULL
  );

INSERT INTO language_scores (user_id, language, test_name, score, acquired_date, expiration_date)
SELECT @demo_user_id, '영어', 'OPIc', 'IH', '2025-01-18', '2027-01-18'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM language_scores
      WHERE user_id = @demo_user_id AND test_name = 'OPIc' AND score = 'IH' AND deleted_at IS NULL
  );

INSERT INTO careers (user_id, company_name, department, position, start_date, end_date, is_current, description)
SELECT @demo_user_id, '브릿지페이', '플랫폼개발팀', '백엔드 인턴', '2024-07-01', '2024-12-20', FALSE,
       '정산 배치 API와 운영자 조회 기능을 개선했다. 느린 통계 쿼리를 분석하고 인덱스와 캐시를 적용해 응답 시간을 줄였다.'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM careers
      WHERE user_id = @demo_user_id AND company_name = '브릿지페이' AND position = '백엔드 인턴' AND deleted_at IS NULL
  );

INSERT INTO awards (user_id, name, organization, award_date, description)
SELECT @demo_user_id, '전국 대학생 소프트웨어 경진대회 우수상', '한국소프트웨어교육협회', '2024-11-15',
       '지역 소상공인 재고 예측 서비스를 개발해 사용성, 완성도, 발표 부문에서 높은 평가를 받았다.'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM awards
      WHERE user_id = @demo_user_id AND name = '전국 대학생 소프트웨어 경진대회 우수상' AND deleted_at IS NULL
  );

INSERT INTO activities (user_id, activity_type, title, organization, role, start_date, end_date, description, achievement)
SELECT @demo_user_id, 'CLUB', '개발 동아리 운영진', '한빛대학교 멋쟁이개발자들', '백엔드 파트 리드', '2023-03-02', '2023-12-22',
       '신입 부원을 대상으로 Git, HTTP, Spring 입문 스터디를 운영하고 팀 프로젝트 코드 리뷰 문화를 만들었다.',
       '스터디 완주율 82%를 달성했고, 4개 팀이 교내 프로젝트 발표회에 참가했다.'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM activities
      WHERE user_id = @demo_user_id AND title = '개발 동아리 운영진' AND deleted_at IS NULL
  );

-- ---------------------------------------------------------
-- 3. Experience tags and diverse experiences for AI matching
-- ---------------------------------------------------------

INSERT INTO tags (user_id, tag_name, is_default)
SELECT @demo_user_id, v.tag_name, FALSE
FROM (
    SELECT '문제해결' AS tag_name UNION ALL
    SELECT '협업' UNION ALL
    SELECT '리더십' UNION ALL
    SELECT '성능개선' UNION ALL
    SELECT '장애대응' UNION ALL
    SELECT '사용자중심' UNION ALL
    SELECT '데이터분석' UNION ALL
    SELECT '백엔드' UNION ALL
    SELECT '프론트엔드' UNION ALL
    SELECT '클라우드' UNION ALL
    SELECT '커뮤니케이션' UNION ALL
    SELECT '도전'
) v
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM tags
      WHERE user_id = @demo_user_id AND tag_name = v.tag_name AND deleted_at IS NULL
  );

INSERT INTO experiences (
    user_id, title, organization, experience_type, role, start_date, end_date, is_ongoing,
    description, achievement, tech_stack
)
SELECT @demo_user_id, '지역 카페 모바일 주문 플랫폼', '팀 프로젝트', 'PROJECT', '백엔드 리드', '2024-03-04', '2024-06-14', FALSE,
       '동네 카페의 대기 시간을 줄이기 위해 모바일 주문, 매장별 메뉴 관리, 픽업 알림 기능을 구현했다. 주문 생성부터 결제 대기, 제조 완료까지 상태 전이를 명확히 나누고 동시 주문 시 재고가 음수로 내려가지 않도록 트랜잭션 경계를 조정했다.',
       '주문 API 평균 응답 시간을 780ms에서 210ms로 줄였고, 데모 매장 3곳의 테스트 주문 1,200건에서 재고 불일치 없이 운영했다.',
       'Java, Spring Boot, MySQL, Redis, Docker'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM experiences
      WHERE user_id = @demo_user_id AND title = '지역 카페 모바일 주문 플랫폼' AND deleted_at IS NULL
  );

INSERT INTO experiences (
    user_id, title, organization, experience_type, role, start_date, end_date, is_ongoing,
    description, achievement, tech_stack
)
SELECT @demo_user_id, '대학생 시간표 기반 스터디 매칭 서비스', '캡스톤디자인', 'PROJECT', '풀스택 개발자', '2023-09-01', '2023-12-15', FALSE,
       '사용자의 공강 시간과 관심 과목을 기반으로 스터디 후보를 추천하는 서비스를 개발했다. 매칭 조건이 늘어나며 쿼리가 복잡해져 후보군 필터링과 점수 계산 단계를 분리했다.',
       '매칭 후보 조회 시간을 1.8초에서 430ms로 개선했고, 베타 사용자 96명 중 41명이 실제 스터디를 개설했다.',
       'Spring Boot, Vue, MySQL, Nginx'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM experiences
      WHERE user_id = @demo_user_id AND title = '대학생 시간표 기반 스터디 매칭 서비스' AND deleted_at IS NULL
  );

INSERT INTO experiences (
    user_id, title, organization, experience_type, role, start_date, end_date, is_ongoing,
    description, achievement, tech_stack
)
SELECT @demo_user_id, '정산 배치 모니터링 개선', '브릿지페이', 'INTERNSHIP', '백엔드 인턴', '2024-08-05', '2024-10-18', FALSE,
       '매일 새벽 실행되는 정산 배치가 실패했을 때 원인 파악이 늦어지는 문제가 있었다. 배치 단계별 로그와 실패 사유를 구조화하고, 운영자 화면에서 거래 유형별 실패 건수를 확인할 수 있도록 API를 추가했다.',
       '장애 원인 확인 시간을 평균 35분에서 8분으로 단축했고, 반복 문의가 많던 실패 유형 5개를 운영 가이드로 정리했다.',
       'Java, Spring Boot, MySQL, Prometheus, Grafana'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM experiences
      WHERE user_id = @demo_user_id AND title = '정산 배치 모니터링 개선' AND deleted_at IS NULL
  );

INSERT INTO experiences (
    user_id, title, organization, experience_type, role, start_date, end_date, is_ongoing,
    description, achievement, tech_stack
)
SELECT @demo_user_id, '편의점 재고 수요 예측 대회', '데이터 분석 경진대회', 'COMPETITION', '데이터 분석 및 API 담당', '2024-09-02', '2024-11-08', FALSE,
       '날씨, 요일, 행사 여부에 따라 상품 판매량을 예측하는 모델을 만들었다. 결측치가 많은 점포 데이터를 제외하는 대신 유사 점포 평균과 최근 판매 추세를 함께 반영했다.',
       'MAPE 18.4%를 달성해 62개 팀 중 5위를 기록했고, 예측 결과를 조회하는 간단한 REST API를 만들어 발표에 활용했다.',
       'Python, Pandas, FastAPI, PostgreSQL'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM experiences
      WHERE user_id = @demo_user_id AND title = '편의점 재고 수요 예측 대회' AND deleted_at IS NULL
  );

INSERT INTO experiences (
    user_id, title, organization, experience_type, role, start_date, end_date, is_ongoing,
    description, achievement, tech_stack
)
SELECT @demo_user_id, '동아리 신입 교육 커리큘럼 개편', '한빛대학교 멋쟁이개발자들', 'CLUB', '백엔드 파트 리드', '2023-03-02', '2023-08-31', FALSE,
       '입문자가 중도 포기하는 이유가 개념 난이도보다 피드백 부족이라는 점을 발견했다. 주차별 과제를 작은 단위로 나누고, PR 템플릿과 코드 리뷰 체크리스트를 만들었다.',
       '백엔드 스터디 완주율이 전년 54%에서 82%로 상승했고, 신입 부원 7명이 팀 프로젝트 백엔드 역할을 맡았다.',
       'Java, Spring Boot, Git'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM experiences
      WHERE user_id = @demo_user_id AND title = '동아리 신입 교육 커리큘럼 개편' AND deleted_at IS NULL
  );

INSERT INTO experiences (
    user_id, title, organization, experience_type, role, start_date, end_date, is_ongoing,
    description, achievement, tech_stack
)
SELECT @demo_user_id, '공공데이터 기반 무장애 여행 지도', '지역 사회 문제해결 해커톤', 'ACTIVITY', '프론트엔드 및 발표', '2023-05-12', '2023-05-14', FALSE,
       '휠체어 이용자가 접근 가능한 관광지와 화장실 정보를 지도에서 확인하는 프로토타입을 만들었다. 데이터 형식이 제각각이라 주소 정규화와 좌표 변환 기준을 먼저 정했다.',
       '48시간 안에 검색, 필터, 상세 정보 화면을 완성했고 현장 투표 2위를 기록했다.',
       'Vue, JavaScript, Public API'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM experiences
      WHERE user_id = @demo_user_id AND title = '공공데이터 기반 무장애 여행 지도' AND deleted_at IS NULL
  );

INSERT INTO experiences (
    user_id, title, organization, experience_type, role, start_date, end_date, is_ongoing,
    description, achievement, tech_stack
)
SELECT @demo_user_id, '운영 환경 배포 자동화 실습', '클라우드 기반 백엔드 엔지니어링 과정', 'EDUCATION', '팀원', '2024-05-01', '2024-06-21', FALSE,
       '수동 배포 과정에서 환경 변수 누락과 버전 불일치가 자주 발생했다. GitHub Actions로 테스트, 이미지 빌드, 서버 배포 단계를 자동화하고 롤백 절차를 문서화했다.',
       '배포 소요 시간을 25분에서 6분으로 줄였고, 배포 체크리스트 누락으로 인한 오류를 없앴다.',
       'Docker, AWS, Nginx, GitHub Actions'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM experiences
      WHERE user_id = @demo_user_id AND title = '운영 환경 배포 자동화 실습' AND deleted_at IS NULL
  );

-- Link tags to experiences.
INSERT IGNORE INTO experience_tags (experience_id, tag_id)
SELECT e.experience_id, t.tag_id
FROM experiences e
JOIN tags t ON t.tag_name IN ('프로젝트', '백엔드', '성능개선', '문제해결', '사용자중심')
WHERE e.user_id = @demo_user_id
  AND e.title = '지역 카페 모바일 주문 플랫폼'
  AND (t.is_default = TRUE OR t.user_id = @demo_user_id)
  AND e.deleted_at IS NULL
  AND t.deleted_at IS NULL;

INSERT IGNORE INTO experience_tags (experience_id, tag_id)
SELECT e.experience_id, t.tag_id
FROM experiences e
JOIN tags t ON t.tag_name IN ('프로젝트', '협업', '문제해결', '프론트엔드', '백엔드')
WHERE e.user_id = @demo_user_id
  AND e.title = '대학생 시간표 기반 스터디 매칭 서비스'
  AND (t.is_default = TRUE OR t.user_id = @demo_user_id)
  AND e.deleted_at IS NULL
  AND t.deleted_at IS NULL;

INSERT IGNORE INTO experience_tags (experience_id, tag_id)
SELECT e.experience_id, t.tag_id
FROM experiences e
JOIN tags t ON t.tag_name IN ('인턴십', '장애대응', '성능개선', '커뮤니케이션', '백엔드')
WHERE e.user_id = @demo_user_id
  AND e.title = '정산 배치 모니터링 개선'
  AND (t.is_default = TRUE OR t.user_id = @demo_user_id)
  AND e.deleted_at IS NULL
  AND t.deleted_at IS NULL;

INSERT IGNORE INTO experience_tags (experience_id, tag_id)
SELECT e.experience_id, t.tag_id
FROM experiences e
JOIN tags t ON t.tag_name IN ('공모전/수상', '데이터분석', '도전', '문제해결')
WHERE e.user_id = @demo_user_id
  AND e.title = '편의점 재고 수요 예측 대회'
  AND (t.is_default = TRUE OR t.user_id = @demo_user_id)
  AND e.deleted_at IS NULL
  AND t.deleted_at IS NULL;

INSERT IGNORE INTO experience_tags (experience_id, tag_id)
SELECT e.experience_id, t.tag_id
FROM experiences e
JOIN tags t ON t.tag_name IN ('동아리', '리더십', '협업', '커뮤니케이션')
WHERE e.user_id = @demo_user_id
  AND e.title = '동아리 신입 교육 커리큘럼 개편'
  AND (t.is_default = TRUE OR t.user_id = @demo_user_id)
  AND e.deleted_at IS NULL
  AND t.deleted_at IS NULL;

INSERT IGNORE INTO experience_tags (experience_id, tag_id)
SELECT e.experience_id, t.tag_id
FROM experiences e
JOIN tags t ON t.tag_name IN ('대외활동', '사용자중심', '도전', '프론트엔드')
WHERE e.user_id = @demo_user_id
  AND e.title = '공공데이터 기반 무장애 여행 지도'
  AND (t.is_default = TRUE OR t.user_id = @demo_user_id)
  AND e.deleted_at IS NULL
  AND t.deleted_at IS NULL;

INSERT IGNORE INTO experience_tags (experience_id, tag_id)
SELECT e.experience_id, t.tag_id
FROM experiences e
JOIN tags t ON t.tag_name IN ('교육', '클라우드', '문제해결', '협업')
WHERE e.user_id = @demo_user_id
  AND e.title = '운영 환경 배포 자동화 실습'
  AND (t.is_default = TRUE OR t.user_id = @demo_user_id)
  AND e.deleted_at IS NULL
  AND t.deleted_at IS NULL;

-- ---------------------------------------------------------
-- 4. Realistic job postings and AI summaries
-- ---------------------------------------------------------

INSERT INTO jobs (
    external_job_id, company_name, title, position, employment_type, career_level, location,
    start_date, end_date, original_url, source_site, raw_content, qualification_text, preference_text,
    process_text, approval_status, ai_status, reviewed_by, reviewed_at
)
VALUES
(
    'DEMO-JOB-001', '핀브릿지', '주니어 백엔드 개발자 채용', '백엔드 개발', '정규직', '신입/주니어', '서울 강남구',
    '2026-06-01 09:00:00', '2026-07-10 23:59:00', 'https://example.com/jobs/finbridge-backend', 'ADMIN',
    '핀테크 결제 플랫폼의 주문, 정산, 운영 API를 함께 개발할 주니어 백엔드 개발자를 찾습니다.',
    'Java 또는 Kotlin 기반 웹 애플리케이션 개발 경험, REST API 설계 경험, RDBMS 기본 이해, Git 기반 협업 경험이 필요합니다.',
    'Spring Boot 프로젝트 경험, Redis 캐시 적용 경험, 결제 또는 정산 도메인 이해, 장애 분석과 모니터링 경험을 우대합니다.',
    '서류 전형 > 코딩 테스트 > 1차 기술 면접 > 2차 컬처 면접 > 최종 합격',
    'APPROVED', 'COMPLETED', @admin_user_id, NOW()
),
(
    'DEMO-JOB-002', '그로서리랩', '커머스 플랫폼 풀스택 개발자', '풀스택 개발', '정규직', '신입 가능', '경기 성남시',
    '2026-06-05 09:00:00', '2026-07-18 23:59:00', 'https://example.com/jobs/grocerylab-fullstack', 'ADMIN',
    '동네 식료품 매장의 온라인 주문과 재고 관리를 돕는 커머스 SaaS를 개발합니다.',
    'Vue 또는 React 사용 경험, Spring Boot 또는 Node.js 기반 API 개발 경험, 사용자 흐름을 고려한 화면 구현 경험이 필요합니다.',
    '소상공인 또는 커머스 도메인 프로젝트 경험, 검색/필터 UX 개선 경험, 배포 자동화 경험을 우대합니다.',
    '서류 전형 > 과제 전형 > 직무 면접 > 최종 면접',
    'APPROVED', 'COMPLETED', @admin_user_id, NOW()
),
(
    'DEMO-JOB-003', '데이터웨이브', '데이터 엔지니어 인턴', '데이터 엔지니어링', '인턴', '신입', '서울 마포구',
    '2026-06-03 09:00:00', '2026-07-05 23:59:00', 'https://example.com/jobs/datawave-intern', 'ADMIN',
    '고객 행동 로그와 판매 데이터를 수집, 정제, 분석 가능한 형태로 제공하는 데이터 파이프라인 업무를 경험합니다.',
    'Python 사용 경험, SQL 작성 능력, 데이터 전처리 경험, 문제를 수치로 정의하고 검증하려는 태도가 필요합니다.',
    'Pandas, Airflow, FastAPI 경험, 예측 모델링 또는 대시보드 프로젝트 경험을 우대합니다.',
    '서류 전형 > SQL 테스트 > 실무 면접 > 인턴십 합류',
    'APPROVED', 'COMPLETED', @admin_user_id, NOW()
),
(
    'DEMO-JOB-004', '헬스온', '서비스 운영 백엔드 개발자', '백엔드 개발', '정규직', '주니어', '서울 영등포구',
    '2026-06-10 09:00:00', '2026-07-25 23:59:00', 'https://example.com/jobs/healthon-backend', 'ADMIN',
    '예약, 알림, 상담 내역 등 헬스케어 서비스 운영에 필요한 백엔드 기능을 개발합니다.',
    'Spring Boot 기반 API 개발 경험, 운영 중인 서비스의 로그를 읽고 문제를 추적한 경험, 테스트 코드 작성 경험이 필요합니다.',
    'Prometheus/Grafana 모니터링 경험, 알림 또는 스케줄링 기능 구현 경험, 개인정보 보호에 대한 이해를 우대합니다.',
    '서류 전형 > 라이브 코딩 > 기술 면접 > 처우 협의',
    'APPROVED', 'COMPLETED', @admin_user_id, NOW()
)
ON DUPLICATE KEY UPDATE
    company_name = VALUES(company_name),
    title = VALUES(title),
    position = VALUES(position),
    employment_type = VALUES(employment_type),
    career_level = VALUES(career_level),
    location = VALUES(location),
    start_date = VALUES(start_date),
    end_date = VALUES(end_date),
    original_url = VALUES(original_url),
    raw_content = VALUES(raw_content),
    qualification_text = VALUES(qualification_text),
    preference_text = VALUES(preference_text),
    process_text = VALUES(process_text),
    approval_status = VALUES(approval_status),
    ai_status = VALUES(ai_status),
    reviewed_by = VALUES(reviewed_by),
    reviewed_at = VALUES(reviewed_at),
    deleted_at = NULL,
    updated_at = NOW();

INSERT INTO job_ai_results (
    job_id, qualification_summary, preference_summary, process_summary, qualification_keywords, preference_keywords
)
SELECT j.job_id,
       'Java/Spring 기반 REST API 개발 역량, RDBMS 이해, Git 협업 경험이 핵심입니다. 주문과 정산처럼 정확성이 중요한 도메인 경험을 연결하면 좋습니다.',
       'Redis 캐시, 모니터링, 장애 분석, 결제/정산 도메인 이해가 강한 우대 요소입니다.',
       '서류 이후 코딩 테스트와 두 차례 면접으로 직무 역량과 협업 태도를 함께 확인합니다.',
       'Java, Spring Boot, REST API, RDBMS, Git',
       'Redis, 정산, 모니터링, 장애 분석, 핀테크'
FROM jobs j
WHERE j.source_site = 'ADMIN' AND j.external_job_id = 'DEMO-JOB-001'
ON DUPLICATE KEY UPDATE
    qualification_summary = VALUES(qualification_summary),
    preference_summary = VALUES(preference_summary),
    process_summary = VALUES(process_summary),
    qualification_keywords = VALUES(qualification_keywords),
    preference_keywords = VALUES(preference_keywords),
    deleted_at = NULL,
    updated_at = NOW();

INSERT INTO job_ai_results (
    job_id, qualification_summary, preference_summary, process_summary, qualification_keywords, preference_keywords
)
SELECT j.job_id,
       '프론트엔드 화면 구현과 백엔드 API 개발을 모두 요구합니다. 사용자 흐름을 이해하고 빠르게 제품을 개선한 경험이 잘 맞습니다.',
       '커머스 프로젝트, 검색/필터 UX, 배포 자동화 경험이 있으면 차별화할 수 있습니다.',
       '서류 후 과제 전형에서 제품 감각과 구현 완성도를 확인하는 흐름입니다.',
       'Vue, React, Spring Boot, Node.js, API',
       '커머스, UX 개선, 검색, 배포 자동화, SaaS'
FROM jobs j
WHERE j.source_site = 'ADMIN' AND j.external_job_id = 'DEMO-JOB-002'
ON DUPLICATE KEY UPDATE
    qualification_summary = VALUES(qualification_summary),
    preference_summary = VALUES(preference_summary),
    process_summary = VALUES(process_summary),
    qualification_keywords = VALUES(qualification_keywords),
    preference_keywords = VALUES(preference_keywords),
    deleted_at = NULL,
    updated_at = NOW();

INSERT INTO job_ai_results (
    job_id, qualification_summary, preference_summary, process_summary, qualification_keywords, preference_keywords
)
SELECT j.job_id,
       'Python과 SQL로 데이터를 정제하고 검증하는 기본기가 중요합니다. 분석 결과를 서비스나 API로 연결한 경험도 활용할 수 있습니다.',
       'Pandas, Airflow, FastAPI, 예측 모델링, 대시보드 경험을 우대합니다.',
       'SQL 테스트와 실무 면접을 통해 데이터 처리 사고력과 커뮤니케이션을 확인합니다.',
       'Python, SQL, 데이터 전처리, 로그, 검증',
       'Pandas, Airflow, FastAPI, 예측 모델링, 대시보드'
FROM jobs j
WHERE j.source_site = 'ADMIN' AND j.external_job_id = 'DEMO-JOB-003'
ON DUPLICATE KEY UPDATE
    qualification_summary = VALUES(qualification_summary),
    preference_summary = VALUES(preference_summary),
    process_summary = VALUES(process_summary),
    qualification_keywords = VALUES(qualification_keywords),
    preference_keywords = VALUES(preference_keywords),
    deleted_at = NULL,
    updated_at = NOW();

INSERT INTO job_ai_results (
    job_id, qualification_summary, preference_summary, process_summary, qualification_keywords, preference_keywords
)
SELECT j.job_id,
       '운영 중인 서비스의 문제를 로그와 지표로 추적하고 안정적인 API를 만드는 경험이 중요합니다.',
       '모니터링, 알림, 스케줄링, 개인정보 보호 이해가 있으면 좋은 평가를 받을 수 있습니다.',
       '라이브 코딩과 기술 면접에서 문제 해결 과정과 코드 품질을 함께 봅니다.',
       'Spring Boot, API, 로그 분석, 테스트 코드, 운영',
       'Prometheus, Grafana, 알림, 스케줄링, 개인정보'
FROM jobs j
WHERE j.source_site = 'ADMIN' AND j.external_job_id = 'DEMO-JOB-004'
ON DUPLICATE KEY UPDATE
    qualification_summary = VALUES(qualification_summary),
    preference_summary = VALUES(preference_summary),
    process_summary = VALUES(process_summary),
    qualification_keywords = VALUES(qualification_keywords),
    preference_keywords = VALUES(preference_keywords),
    deleted_at = NULL,
    updated_at = NOW();

-- ---------------------------------------------------------
-- 5. Cover letters, questions, previous answers, and drafts
-- ---------------------------------------------------------

SET @finbridge_job_id := (SELECT job_id FROM jobs WHERE source_site = 'ADMIN' AND external_job_id = 'DEMO-JOB-001' LIMIT 1);
SET @grocery_job_id := (SELECT job_id FROM jobs WHERE source_site = 'ADMIN' AND external_job_id = 'DEMO-JOB-002' LIMIT 1);
SET @datawave_job_id := (SELECT job_id FROM jobs WHERE source_site = 'ADMIN' AND external_job_id = 'DEMO-JOB-003' LIMIT 1);

INSERT INTO cover_letters (user_id, job_id, company_name, position, deadline, status)
SELECT @demo_user_id, @finbridge_job_id, '핀브릿지', '백엔드 개발', '2026-07-10 23:59:00', 'DRAFT'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letters
      WHERE user_id = @demo_user_id AND company_name = '핀브릿지' AND position = '백엔드 개발' AND deleted_at IS NULL
  );

INSERT INTO cover_letters (user_id, job_id, company_name, position, deadline, status)
SELECT @demo_user_id, @grocery_job_id, '그로서리랩', '풀스택 개발', '2026-07-18 23:59:00', 'DRAFT'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letters
      WHERE user_id = @demo_user_id AND company_name = '그로서리랩' AND position = '풀스택 개발' AND deleted_at IS NULL
  );

INSERT INTO cover_letters (user_id, job_id, company_name, position, deadline, status)
SELECT @demo_user_id, @datawave_job_id, '데이터웨이브', '데이터 엔지니어링', '2026-07-05 23:59:00', 'COMPLETED'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letters
      WHERE user_id = @demo_user_id AND company_name = '데이터웨이브' AND position = '데이터 엔지니어링' AND deleted_at IS NULL
  );

SET @finbridge_cl_id := (
    SELECT cover_letter_id FROM cover_letters
    WHERE user_id = @demo_user_id AND company_name = '핀브릿지' AND position = '백엔드 개발' AND deleted_at IS NULL
    ORDER BY cover_letter_id DESC LIMIT 1
);
SET @grocery_cl_id := (
    SELECT cover_letter_id FROM cover_letters
    WHERE user_id = @demo_user_id AND company_name = '그로서리랩' AND position = '풀스택 개발' AND deleted_at IS NULL
    ORDER BY cover_letter_id DESC LIMIT 1
);
SET @datawave_cl_id := (
    SELECT cover_letter_id FROM cover_letters
    WHERE user_id = @demo_user_id AND company_name = '데이터웨이브' AND position = '데이터 엔지니어링' AND deleted_at IS NULL
    ORDER BY cover_letter_id DESC LIMIT 1
);

INSERT INTO cover_letter_questions (
    cover_letter_id, question_order, question_text, answer_text, max_length, length_unit,
    is_space_included, is_completed, question_type, embedding_json, embedding_model
)
SELECT @finbridge_cl_id, 1, '핀테크 백엔드 개발 직무에 지원한 동기와 입사 후 기여하고 싶은 부분을 작성해 주세요.', NULL, 700, 'CHAR', TRUE, FALSE, 'MOTIVATION',
       JSON_ARRAY(0.11, 0.03, 0.41, 0.22, 0.17), 'demo-embedding'
WHERE @finbridge_cl_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_questions
      WHERE cover_letter_id = @finbridge_cl_id AND question_order = 1 AND deleted_at IS NULL
  );

INSERT INTO cover_letter_questions (
    cover_letter_id, question_order, question_text, answer_text, max_length, length_unit,
    is_space_included, is_completed, question_type, embedding_json, embedding_model
)
SELECT @finbridge_cl_id, 2, '정확성과 안정성이 중요한 서비스를 개발하며 문제를 발견하고 개선한 경험을 구체적으로 설명해 주세요.', NULL, 900, 'CHAR', TRUE, FALSE, 'PROBLEM_SOLVING',
       JSON_ARRAY(0.18, 0.23, 0.35, 0.09, 0.28), 'demo-embedding'
WHERE @finbridge_cl_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_questions
      WHERE cover_letter_id = @finbridge_cl_id AND question_order = 2 AND deleted_at IS NULL
  );

INSERT INTO cover_letter_questions (
    cover_letter_id, question_order, question_text, answer_text, max_length, length_unit,
    is_space_included, is_completed, question_type, embedding_json, embedding_model
)
SELECT @finbridge_cl_id, 3, '팀 프로젝트에서 갈등이나 의견 차이를 조율해 결과를 만든 경험을 작성해 주세요.', NULL, 700, 'CHAR', TRUE, FALSE, 'COLLABORATION',
       JSON_ARRAY(0.29, 0.14, 0.31, 0.26, 0.12), 'demo-embedding'
WHERE @finbridge_cl_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_questions
      WHERE cover_letter_id = @finbridge_cl_id AND question_order = 3 AND deleted_at IS NULL
  );

INSERT INTO cover_letter_questions (
    cover_letter_id, question_order, question_text, answer_text, max_length, length_unit,
    is_space_included, is_completed, question_type, embedding_json, embedding_model
)
SELECT @grocery_cl_id, 1, '사용자 문제를 발견하고 제품 기능으로 해결한 경험을 작성해 주세요.', NULL, 800, 'CHAR', TRUE, FALSE, 'EXPERIENCE',
       JSON_ARRAY(0.09, 0.45, 0.16, 0.27, 0.31), 'demo-embedding'
WHERE @grocery_cl_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_questions
      WHERE cover_letter_id = @grocery_cl_id AND question_order = 1 AND deleted_at IS NULL
  );

INSERT INTO cover_letter_questions (
    cover_letter_id, question_order, question_text, answer_text, max_length, length_unit,
    is_space_included, is_completed, question_type, embedding_json, embedding_model
)
SELECT @grocery_cl_id, 2, '프론트엔드와 백엔드를 함께 이해해야 했던 프로젝트에서 본인의 역할과 성과를 설명해 주세요.', NULL, 900, 'CHAR', TRUE, FALSE, 'JOB_FIT',
       JSON_ARRAY(0.32, 0.19, 0.44, 0.08, 0.25), 'demo-embedding'
WHERE @grocery_cl_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_questions
      WHERE cover_letter_id = @grocery_cl_id AND question_order = 2 AND deleted_at IS NULL
  );

INSERT INTO cover_letter_questions (
    cover_letter_id, question_order, question_text, answer_text, max_length, length_unit,
    is_space_included, is_completed, question_type, embedding_json, embedding_model
)
SELECT @datawave_cl_id, 1, '데이터를 활용해 의사결정이나 서비스 개선에 기여한 경험을 작성해 주세요.',
       '편의점 재고 수요 예측 대회에서 저는 판매량을 단순 평균으로 예측하면 행사일과 날씨 변화가 반영되지 않는다는 점을 발견했습니다. 먼저 점포별 결측 비율과 상품군별 판매 패턴을 나누어 확인했고, 결측치가 많은 점포를 일괄 제외하는 대신 유사 점포 평균과 최근 4주 판매 추세를 함께 반영했습니다. 그 결과 MAPE 18.4%를 달성했고, 예측 결과를 FastAPI로 조회할 수 있게 만들어 팀원이 발표 자료와 시연 화면에 바로 활용할 수 있었습니다.',
       800, 'CHAR', TRUE, TRUE, 'EXPERIENCE', JSON_ARRAY(0.41, 0.22, 0.08, 0.36, 0.15), 'demo-embedding'
WHERE @datawave_cl_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_questions
      WHERE cover_letter_id = @datawave_cl_id AND question_order = 1 AND deleted_at IS NULL
  );

INSERT INTO cover_letter_questions (
    cover_letter_id, question_order, question_text, answer_text, max_length, length_unit,
    is_space_included, is_completed, question_type, embedding_json, embedding_model
)
SELECT @datawave_cl_id, 2, '여러 이해관계자와 협업하며 요구사항을 조율한 경험을 설명해 주세요.',
       '동아리 신입 교육을 개편할 때 운영진은 빠른 진도를 원했고, 신입 부원들은 과제 피드백을 더 필요로 했습니다. 저는 먼저 중도 포기한 부원 6명에게 어려웠던 지점을 물어보고, 주차별 과제를 더 작은 단위로 나누자는 안을 제시했습니다. 운영진에게는 진도표를 유지하되 PR 리뷰 체크리스트를 도입하면 피드백 시간을 줄일 수 있다고 설명했습니다. 이후 완주율이 54%에서 82%로 올랐고, 팀 프로젝트에 참여한 신입 부원도 늘었습니다.',
       800, 'CHAR', TRUE, TRUE, 'COLLABORATION', JSON_ARRAY(0.16, 0.34, 0.21, 0.43, 0.11), 'demo-embedding'
WHERE @datawave_cl_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_questions
      WHERE cover_letter_id = @datawave_cl_id AND question_order = 2 AND deleted_at IS NULL
  );

-- Draft examples for blank questions.
SET @finbridge_q1_id := (SELECT question_id FROM cover_letter_questions WHERE cover_letter_id = @finbridge_cl_id AND question_order = 1 AND deleted_at IS NULL LIMIT 1);
SET @finbridge_q2_id := (SELECT question_id FROM cover_letter_questions WHERE cover_letter_id = @finbridge_cl_id AND question_order = 2 AND deleted_at IS NULL LIMIT 1);
SET @finbridge_q3_id := (SELECT question_id FROM cover_letter_questions WHERE cover_letter_id = @finbridge_cl_id AND question_order = 3 AND deleted_at IS NULL LIMIT 1);
SET @grocery_q1_id := (SELECT question_id FROM cover_letter_questions WHERE cover_letter_id = @grocery_cl_id AND question_order = 1 AND deleted_at IS NULL LIMIT 1);
SET @grocery_q2_id := (SELECT question_id FROM cover_letter_questions WHERE cover_letter_id = @grocery_cl_id AND question_order = 2 AND deleted_at IS NULL LIMIT 1);
SET @datawave_q1_id := (SELECT question_id FROM cover_letter_questions WHERE cover_letter_id = @datawave_cl_id AND question_order = 1 AND deleted_at IS NULL LIMIT 1);
SET @datawave_q2_id := (SELECT question_id FROM cover_letter_questions WHERE cover_letter_id = @datawave_cl_id AND question_order = 2 AND deleted_at IS NULL LIMIT 1);

INSERT INTO cover_letter_drafts (question_id, draft_text, draft_order)
SELECT @finbridge_q1_id,
       '저는 정확한 돈의 흐름을 다루는 서비스일수록 백엔드 개발자의 기본기와 책임감이 선명하게 드러난다고 생각합니다. 브릿지페이 인턴십에서 정산 배치 실패 원인을 추적하며 로그 구조와 운영자 조회 API를 개선했고, 이 경험을 통해 단순 기능 구현보다 운영 가능한 구조를 만드는 일에 흥미를 느꼈습니다. 핀브릿지에서는 주문과 정산 API의 안정성을 높이고, 장애가 발생해도 빠르게 원인을 좁힐 수 있는 서비스를 만드는 데 기여하고 싶습니다.',
       1
WHERE @finbridge_q1_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_drafts WHERE question_id = @finbridge_q1_id AND draft_order = 1 AND deleted_at IS NULL
  );

INSERT INTO cover_letter_drafts (question_id, draft_text, draft_order)
SELECT @finbridge_q2_id,
       '지역 카페 모바일 주문 플랫폼에서 동시 주문 시 재고가 음수로 내려가는 문제가 있었습니다. 처음에는 화면 중복 클릭 문제라고 생각했지만, 주문 생성과 재고 차감이 분리되어 있어 동시에 요청이 들어오면 검증 시점이 어긋난다는 점을 확인했습니다. 트랜잭션 범위를 재설계하고 재고 차감 조건을 명확히 한 뒤, 주문 상태 전이를 결제 대기와 제조 완료로 분리했습니다. 이후 테스트 주문 1,200건에서 재고 불일치가 발생하지 않았고 API 응답 시간도 개선했습니다.',
       1
WHERE @finbridge_q2_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_drafts WHERE question_id = @finbridge_q2_id AND draft_order = 1 AND deleted_at IS NULL
  );

INSERT INTO cover_letter_drafts (question_id, draft_text, draft_order)
SELECT @grocery_q1_id,
       '공공데이터 기반 무장애 여행 지도 프로젝트에서 사용자는 정보가 없는 것이 아니라 흩어진 정보를 비교하기 어렵다는 문제를 겪고 있었습니다. 저는 관광지와 편의시설 데이터를 지도에서 함께 볼 수 있도록 검색과 필터 화면을 맡았습니다. 데이터 형식이 달라 주소 정규화와 좌표 변환 기준을 먼저 세웠고, 사용자가 접근 가능 여부를 빠르게 판단할 수 있게 상세 정보를 정리했습니다. 짧은 해커톤이었지만 실제 사용 맥락을 기준으로 기능 우선순위를 정한 경험이었습니다.',
       1
WHERE @grocery_q1_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_drafts WHERE question_id = @grocery_q1_id AND draft_order = 1 AND deleted_at IS NULL
  );

-- ---------------------------------------------------------
-- 6. Precomputed recommendations for offline AI demo
-- ---------------------------------------------------------

INSERT INTO cover_letter_experience_recommendations (question_id, experience_id, relevance_score, reason, usage_suggestion)
SELECT @finbridge_q1_id, e.experience_id, 95,
       '핀테크 정산 도메인과 운영 안정성 개선 경험이 지원동기와 직무 관심을 설명하기에 적합합니다.',
       '정산 배치 실패 원인을 추적하며 운영 가능한 백엔드에 관심을 갖게 된 흐름으로 시작하면 좋습니다.'
FROM experiences e
WHERE e.user_id = @demo_user_id AND e.title = '정산 배치 모니터링 개선' AND e.deleted_at IS NULL
  AND @finbridge_q1_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_experience_recommendations
      WHERE question_id = @finbridge_q1_id AND experience_id = e.experience_id AND deleted_at IS NULL
  );

INSERT INTO cover_letter_experience_recommendations (question_id, experience_id, relevance_score, reason, usage_suggestion)
SELECT @finbridge_q1_id, e.experience_id, 88,
       '주문, 재고, 상태 전이 등 정확성이 중요한 백엔드 설계 경험이 직무 적합성과 연결됩니다.',
       '돈의 흐름과 직접 연결되지는 않지만 정확한 상태 관리 경험으로 확장해 설명할 수 있습니다.'
FROM experiences e
WHERE e.user_id = @demo_user_id AND e.title = '지역 카페 모바일 주문 플랫폼' AND e.deleted_at IS NULL
  AND @finbridge_q1_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_experience_recommendations
      WHERE question_id = @finbridge_q1_id AND experience_id = e.experience_id AND deleted_at IS NULL
  );

INSERT INTO cover_letter_experience_recommendations (question_id, experience_id, relevance_score, reason, usage_suggestion)
SELECT @finbridge_q2_id, e.experience_id, 97,
       '동시 주문으로 인한 재고 불일치를 원인 분석, 트랜잭션 조정, 검증 결과까지 설명할 수 있어 문제 해결 문항에 매우 적합합니다.',
       '문제 상황, 가설 검증, 해결 방식, 정량 성과 순서로 STAR 구조를 만들면 좋습니다.'
FROM experiences e
WHERE e.user_id = @demo_user_id AND e.title = '지역 카페 모바일 주문 플랫폼' AND e.deleted_at IS NULL
  AND @finbridge_q2_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_experience_recommendations
      WHERE question_id = @finbridge_q2_id AND experience_id = e.experience_id AND deleted_at IS NULL
  );

INSERT INTO cover_letter_experience_recommendations (question_id, experience_id, relevance_score, reason, usage_suggestion)
SELECT @finbridge_q2_id, e.experience_id, 91,
       '장애 원인 확인 시간을 단축한 경험으로 운영 안정성과 로그 기반 문제 해결 역량을 보여줄 수 있습니다.',
       '지표 개선 수치를 포함해 안정성이 중요한 서비스에 맞는 역량으로 정리하세요.'
FROM experiences e
WHERE e.user_id = @demo_user_id AND e.title = '정산 배치 모니터링 개선' AND e.deleted_at IS NULL
  AND @finbridge_q2_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_experience_recommendations
      WHERE question_id = @finbridge_q2_id AND experience_id = e.experience_id AND deleted_at IS NULL
  );

INSERT INTO cover_letter_experience_recommendations (question_id, experience_id, relevance_score, reason, usage_suggestion)
SELECT @finbridge_q3_id, e.experience_id, 94,
       '운영진과 신입 부원의 요구가 달랐던 상황을 조율한 경험이라 협업과 갈등 해결 문항에 잘 맞습니다.',
       '각 이해관계자의 입장을 어떻게 확인했고, 어떤 절충안을 냈는지 중심으로 작성하세요.'
FROM experiences e
WHERE e.user_id = @demo_user_id AND e.title = '동아리 신입 교육 커리큘럼 개편' AND e.deleted_at IS NULL
  AND @finbridge_q3_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_experience_recommendations
      WHERE question_id = @finbridge_q3_id AND experience_id = e.experience_id AND deleted_at IS NULL
  );

INSERT INTO cover_letter_experience_recommendations (question_id, experience_id, relevance_score, reason, usage_suggestion)
SELECT @grocery_q1_id, e.experience_id, 96,
       '소상공인의 대기 시간 문제를 모바일 주문 기능으로 해결한 경험이라 사용자 문제 발견과 제품화 흐름이 분명합니다.',
       '사용자 불편, 기능 우선순위, 구현 결과, 테스트 주문 성과를 순서대로 연결하세요.'
FROM experiences e
WHERE e.user_id = @demo_user_id AND e.title = '지역 카페 모바일 주문 플랫폼' AND e.deleted_at IS NULL
  AND @grocery_q1_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_experience_recommendations
      WHERE question_id = @grocery_q1_id AND experience_id = e.experience_id AND deleted_at IS NULL
  );

INSERT INTO cover_letter_experience_recommendations (question_id, experience_id, relevance_score, reason, usage_suggestion)
SELECT @grocery_q1_id, e.experience_id, 89,
       '무장애 여행 정보의 접근성 문제를 지도와 필터 기능으로 해결한 사례입니다.',
       '기술보다 사용자가 판단하기 쉬운 정보 구조를 만든 점을 강조하면 좋습니다.'
FROM experiences e
WHERE e.user_id = @demo_user_id AND e.title = '공공데이터 기반 무장애 여행 지도' AND e.deleted_at IS NULL
  AND @grocery_q1_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_experience_recommendations
      WHERE question_id = @grocery_q1_id AND experience_id = e.experience_id AND deleted_at IS NULL
  );

INSERT INTO cover_letter_experience_recommendations (question_id, experience_id, relevance_score, reason, usage_suggestion)
SELECT @grocery_q2_id, e.experience_id, 93,
       'Vue 화면과 Spring Boot API를 함께 구현한 풀스택 프로젝트 경험으로 직무 적합성을 보여줄 수 있습니다.',
       '프론트와 백엔드 사이에서 데이터 흐름을 어떻게 설계했는지 구체화하세요.'
FROM experiences e
WHERE e.user_id = @demo_user_id AND e.title = '대학생 시간표 기반 스터디 매칭 서비스' AND e.deleted_at IS NULL
  AND @grocery_q2_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_experience_recommendations
      WHERE question_id = @grocery_q2_id AND experience_id = e.experience_id AND deleted_at IS NULL
  );

-- Similar previous questions for recommendation demo.
INSERT INTO cover_letter_similar_questions (question_id, similar_question_ref_id, similarity_score, reason)
SELECT @grocery_q1_id, @datawave_q1_id, 86,
       '두 문항 모두 문제를 발견하고 데이터나 제품 기능으로 개선한 경험을 요구합니다.'
WHERE @grocery_q1_id IS NOT NULL AND @datawave_q1_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_similar_questions
      WHERE question_id = @grocery_q1_id AND similar_question_ref_id = @datawave_q1_id AND deleted_at IS NULL
  );

INSERT INTO cover_letter_similar_questions (question_id, similar_question_ref_id, similarity_score, reason)
SELECT @finbridge_q3_id, @datawave_q2_id, 90,
       '두 문항 모두 이해관계자 조율과 협업 방식을 구체적으로 묻고 있습니다.'
WHERE @finbridge_q3_id IS NOT NULL AND @datawave_q2_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cover_letter_similar_questions
      WHERE question_id = @finbridge_q3_id AND similar_question_ref_id = @datawave_q2_id AND deleted_at IS NULL
  );

-- ---------------------------------------------------------
-- 7. Applications and schedules for presentation flow
-- ---------------------------------------------------------

INSERT INTO applications (
    user_id, job_id, cover_letter_id, company_name, position, application_status, applied_at, deadline, memo
)
SELECT @demo_user_id, @finbridge_job_id, @finbridge_cl_id, '핀브릿지', '백엔드 개발', 'PREPARING', NULL, '2026-07-10 23:59:00',
       '문제 해결 문항은 주문 플랫폼 경험과 정산 모니터링 경험 중 하나를 선택해 작성 예정.'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM applications
      WHERE user_id = @demo_user_id AND company_name = '핀브릿지' AND position = '백엔드 개발' AND deleted_at IS NULL
  );

INSERT INTO applications (
    user_id, job_id, cover_letter_id, company_name, position, application_status, applied_at, deadline, memo
)
SELECT @demo_user_id, @grocery_job_id, @grocery_cl_id, '그로서리랩', '풀스택 개발', 'INTERESTED', NULL, '2026-07-18 23:59:00',
       '커머스 프로젝트와 무장애 여행 지도 사례를 비교해 지원서 방향 결정.'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM applications
      WHERE user_id = @demo_user_id AND company_name = '그로서리랩' AND position = '풀스택 개발' AND deleted_at IS NULL
  );

INSERT INTO applications (
    user_id, job_id, cover_letter_id, company_name, position, application_status, applied_at, deadline, memo
)
SELECT @demo_user_id, @datawave_job_id, @datawave_cl_id, '데이터웨이브', '데이터 엔지니어링', 'SUBMITTED', '2026-06-20 14:30:00', '2026-07-05 23:59:00',
       'SQL 테스트 대비: 윈도우 함수와 집계 쿼리 복습.'
WHERE @demo_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM applications
      WHERE user_id = @demo_user_id AND company_name = '데이터웨이브' AND position = '데이터 엔지니어링' AND deleted_at IS NULL
  );

SET @finbridge_app_id := (
    SELECT application_id FROM applications
    WHERE user_id = @demo_user_id AND company_name = '핀브릿지' AND position = '백엔드 개발' AND deleted_at IS NULL
    ORDER BY application_id DESC LIMIT 1
);
SET @datawave_app_id := (
    SELECT application_id FROM applications
    WHERE user_id = @demo_user_id AND company_name = '데이터웨이브' AND position = '데이터 엔지니어링' AND deleted_at IS NULL
    ORDER BY application_id DESC LIMIT 1
);
SET @deadline_type_id := (SELECT schedule_type_id FROM schedule_types WHERE code = 'DEADLINE' LIMIT 1);
SET @test_type_id := (SELECT schedule_type_id FROM schedule_types WHERE code = 'TEST' LIMIT 1);
SET @interview_type_id := (SELECT schedule_type_id FROM schedule_types WHERE code = 'INTERVIEW' LIMIT 1);

INSERT INTO schedules (
    user_id, application_id, schedule_type_id, title, start_at, end_at, location, memo, reminder_at
)
SELECT @demo_user_id, @finbridge_app_id, @deadline_type_id, '핀브릿지 지원 마감', '2026-07-10 23:59:00', NULL, '온라인',
       '자소서 2번 문항 최종 점검 후 제출', '2026-07-10 18:00:00'
WHERE @demo_user_id IS NOT NULL AND @finbridge_app_id IS NOT NULL AND @deadline_type_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM schedules
      WHERE user_id = @demo_user_id AND title = '핀브릿지 지원 마감' AND deleted_at IS NULL
  );

INSERT INTO schedules (
    user_id, application_id, schedule_type_id, title, start_at, end_at, location, memo, reminder_at
)
SELECT @demo_user_id, @datawave_app_id, @test_type_id, '데이터웨이브 SQL 테스트', '2026-07-08 10:00:00', '2026-07-08 11:30:00', '온라인',
       'JOIN, GROUP BY, 윈도우 함수 중심으로 복습', '2026-07-07 20:00:00'
WHERE @demo_user_id IS NOT NULL AND @datawave_app_id IS NOT NULL AND @test_type_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM schedules
      WHERE user_id = @demo_user_id AND title = '데이터웨이브 SQL 테스트' AND deleted_at IS NULL
  );

INSERT INTO schedules (
    user_id, application_id, schedule_type_id, title, start_at, end_at, location, memo, reminder_at
)
SELECT @demo_user_id, @datawave_app_id, @interview_type_id, '데이터웨이브 실무 면접', '2026-07-15 15:00:00', '2026-07-15 16:00:00', '서울 마포구 본사',
       '수요 예측 프로젝트에서 결측치 처리 이유와 API 구현 범위 정리', '2026-07-14 18:00:00'
WHERE @demo_user_id IS NOT NULL AND @datawave_app_id IS NOT NULL AND @interview_type_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM schedules
      WHERE user_id = @demo_user_id AND title = '데이터웨이브 실무 면접' AND deleted_at IS NULL
  );

-- ---------------------------------------------------------
-- 8. Quick check
-- ---------------------------------------------------------

SELECT
    (SELECT COUNT(*) FROM experiences WHERE user_id = @demo_user_id AND deleted_at IS NULL) AS demo_experience_count,
    (SELECT COUNT(*) FROM cover_letters WHERE user_id = @demo_user_id AND deleted_at IS NULL) AS demo_cover_letter_count,
    (SELECT COUNT(*) FROM cover_letter_experience_recommendations r
        JOIN cover_letter_questions q ON q.question_id = r.question_id
        JOIN cover_letters cl ON cl.cover_letter_id = q.cover_letter_id
        WHERE cl.user_id = @demo_user_id AND r.deleted_at IS NULL) AS demo_recommendation_count,
    (SELECT COUNT(*) FROM jobs WHERE source_site = 'ADMIN' AND deleted_at IS NULL) AS demo_job_count;
