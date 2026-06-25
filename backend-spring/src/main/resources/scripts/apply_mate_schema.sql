-- 취업 준비 통합 관리 서비스 DB 생성 스크립트
-- MySQL 8.x 기준
-- ERD 확인 흐름:
-- 1) MySQL Workbench에서 이 SQL 실행
-- 2) Database > Reverse Engineer
-- 3) 생성된 EER Diagram 확인

-- TODO : 추후 개발 데이터가 쌓였을 경우 DROP 대신 ALTER 방식으로 변경 필요.
DROP DATABASE IF EXISTS apply_mate;

CREATE DATABASE apply_mate
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE apply_mate;


-- =========================================================
-- 1. 기준 테이블
-- =========================================================

CREATE TABLE users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    login_id VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NULL,
    preferred_job VARCHAR(100) NULL,
    role VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE refresh_tokens (
    refresh_token_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    refresh_token VARCHAR(500) NOT NULL,
    expired_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,

    INDEX idx_refresh_tokens_user_id (user_id),
    INDEX idx_refresh_tokens_refresh_token (refresh_token),

    CONSTRAINT fk_refresh_tokens_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE skills (
    skill_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE schedule_types (
    schedule_type_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(30) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE jobs (
    job_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    external_job_id VARCHAR(100) NULL,
    company_name VARCHAR(100) NOT NULL,
    title VARCHAR(200) NOT NULL,
    position VARCHAR(100) NULL,
    employment_type VARCHAR(50) NULL,
    career_level VARCHAR(50) NULL,
    location VARCHAR(100) NULL,
    start_date DATETIME NULL,
    end_date DATETIME NULL,
    original_url VARCHAR(500) NULL,
    source_site VARCHAR(100) NULL,
    raw_content LONGTEXT NULL,
    qualification_text TEXT NULL,
    preference_text TEXT NULL,
    process_text TEXT NULL,
    approval_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    ai_status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',
    rejection_reason VARCHAR(500) NULL,
    reviewed_by BIGINT NULL,
    reviewed_at DATETIME NULL,
    deletion_reason VARCHAR(500) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    
    INDEX idx_jobs_approval_status (approval_status),
    INDEX idx_jobs_ai_status (ai_status),
    INDEX idx_jobs_end_date (end_date),
    UNIQUE KEY uk_jobs_source_external_id (source_site, external_job_id),
    CONSTRAINT fk_jobs_reviewed_by
        FOREIGN KEY (reviewed_by) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE job_ai_results (
    ai_result_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id BIGINT NOT NULL UNIQUE,
    qualification_summary TEXT NULL,
    preference_summary TEXT NULL,
    process_summary TEXT NULL,
    qualification_keywords TEXT NULL,
    preference_keywords TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    CONSTRAINT fk_job_ai_results_job
        FOREIGN KEY (job_id) REFERENCES jobs(job_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE job_sync_changes (
    sync_change_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id BIGINT NOT NULL,
    company_name VARCHAR(100) NOT NULL,
    title VARCHAR(200) NOT NULL,
    position VARCHAR(100) NULL,
    employment_type VARCHAR(50) NULL,
    career_level VARCHAR(50) NULL,
    location VARCHAR(100) NULL,
    start_date DATETIME NULL,
    end_date DATETIME NULL,
    original_url VARCHAR(500) NULL,
    raw_content LONGTEXT NULL,
    qualification_text TEXT NULL,
    preference_text TEXT NULL,
    process_text TEXT NULL,
    changed_fields JSON NOT NULL,
    detected_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    applied_at DATETIME NULL,
    INDEX idx_job_sync_changes_job_detected (job_id, detected_at),
    CONSTRAINT fk_job_sync_changes_job
        FOREIGN KEY (job_id) REFERENCES jobs(job_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- 2. 이력 정보 테이블
-- =========================================================

CREATE TABLE educations (
    education_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    school_name VARCHAR(100) NOT NULL,
    major VARCHAR(100) NULL,
    degree VARCHAR(50) NULL,
    admission_date DATE NULL,
    graduation_date DATE NULL,
    status VARCHAR(30) NULL,
    gpa DECIMAL(3,2) NULL,
    max_gpa DECIMAL(3,2) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    INDEX idx_educations_user_id (user_id),
    CONSTRAINT fk_educations_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE trainings (
    training_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    institution VARCHAR(100) NULL,
    name VARCHAR(150) NOT NULL,
    start_date DATE NULL,
    end_date DATE NULL,
    description TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    INDEX idx_trainings_user_id (user_id),
    CONSTRAINT fk_trainings_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE awards (
    award_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    organization VARCHAR(100) NULL,
    award_date DATE NULL,
    description TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    INDEX idx_awards_user_id (user_id),
    CONSTRAINT fk_awards_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE certifications (
    certification_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    issuer VARCHAR(100) NULL,
    acquired_date DATE NULL,
    expiration_date DATE NULL,
    certification_no VARCHAR(100) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    INDEX idx_certifications_user_id (user_id),
    CONSTRAINT fk_certifications_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE language_scores (
    language_score_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    language VARCHAR(50) NOT NULL,
    test_name VARCHAR(50) NOT NULL,
    score VARCHAR(50) NOT NULL,
    acquired_date DATE NULL,
    expiration_date DATE NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    INDEX idx_language_scores_user_id (user_id),
    CONSTRAINT fk_language_scores_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE careers (
    career_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    company_name VARCHAR(100) NOT NULL,
    department VARCHAR(100) NULL,
    position VARCHAR(100) NULL,
    start_date DATE NULL,
    end_date DATE NULL,
    is_current BOOLEAN NOT NULL DEFAULT FALSE,
    description TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    INDEX idx_careers_user_id (user_id),
    CONSTRAINT fk_careers_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE activities (
    activity_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    activity_type VARCHAR(30) NOT NULL,
    title VARCHAR(150) NOT NULL,
    organization VARCHAR(100) NULL,
    role VARCHAR(100) NULL,
    start_date DATE NULL,
    end_date DATE NULL,
    description TEXT NULL,
    achievement TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    INDEX idx_activities_user_id (user_id),
    CONSTRAINT fk_activities_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE user_skills (
    user_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    level VARCHAR(30) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    PRIMARY KEY (user_id, skill_id),
    CONSTRAINT fk_user_skills_user
        FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT fk_user_skills_skill
        FOREIGN KEY (skill_id) REFERENCES skills(skill_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- 3. 경험 / 태그
-- =========================================================

CREATE TABLE experiences (
    experience_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    organization VARCHAR(100) NULL,
    experience_type VARCHAR(30) NOT NULL,
    role VARCHAR(100) NULL,
    start_date DATE NULL,
    end_date DATE NULL,
    is_ongoing BOOLEAN NOT NULL DEFAULT FALSE,
    description TEXT NULL,
    achievement TEXT NULL,
    tech_stack VARCHAR(255) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    INDEX idx_experiences_user_id (user_id),
    CONSTRAINT fk_experiences_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE tags (
    tag_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    tag_name VARCHAR(50) NOT NULL,
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    INDEX idx_tags_user_id (user_id),
    CONSTRAINT fk_tags_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE experience_tags (
    experience_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (experience_id, tag_id),
    CONSTRAINT fk_experience_tags_experience
        FOREIGN KEY (experience_id) REFERENCES experiences(experience_id),
    CONSTRAINT fk_experience_tags_tag
        FOREIGN KEY (tag_id) REFERENCES tags(tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- 4. 자기소개서
-- =========================================================

CREATE TABLE cover_letters (
    cover_letter_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    job_id BIGINT NULL,
    company_name VARCHAR(100) NULL,
    position VARCHAR(100) NULL,
    deadline DATETIME NULL,
    status VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    INDEX idx_cover_letters_user_id (user_id),
    INDEX idx_cover_letters_job_id (job_id),
    CONSTRAINT fk_cover_letters_user
        FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT fk_cover_letters_job
        FOREIGN KEY (job_id) REFERENCES jobs(job_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE cover_letter_questions (
    question_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cover_letter_id BIGINT NOT NULL,
    question_text TEXT NOT NULL,
    answer_text TEXT NULL,
    question_order INT NOT NULL,
    max_length INT NULL,
    length_unit VARCHAR(20) NOT NULL DEFAULT 'CHAR',
    is_space_included BOOLEAN NOT NULL DEFAULT TRUE,
    is_completed BOOLEAN NOT NULL DEFAULT FALSE,
    question_type VARCHAR(50) NULL,
    embedding_json JSON NULL,
    embedding_model VARCHAR(50) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    INDEX idx_cover_letter_questions_cover_letter_id (cover_letter_id),
    CONSTRAINT fk_cover_letter_questions_cover_letter
        FOREIGN KEY (cover_letter_id) REFERENCES cover_letters(cover_letter_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE cover_letter_similar_questions (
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

CREATE TABLE cover_letter_experience_recommendations (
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

CREATE TABLE cover_letter_drafts (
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

-- =========================================================
-- 5. 파일
-- =========================================================

CREATE TABLE files (
    file_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    stored_name VARCHAR(255) NOT NULL,
    storage_path VARCHAR(500) NOT NULL,
    file_type VARCHAR(50) NULL,
    mime_type VARCHAR(100) NULL,
    size BIGINT NULL,
    file_hash VARCHAR(64) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    INDEX idx_files_user_id (user_id),
    INDEX idx_files_file_type (file_type),
    UNIQUE KEY uk_files_user_hash (user_id, file_hash),
    CONSTRAINT fk_files_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE education_files (
    education_id BIGINT NOT NULL,
    file_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    PRIMARY KEY (education_id, file_id),
    CONSTRAINT fk_education_files_education
        FOREIGN KEY (education_id) REFERENCES educations(education_id),
    CONSTRAINT fk_education_files_file
        FOREIGN KEY (file_id) REFERENCES files(file_id)
);

CREATE TABLE training_files (
    training_id BIGINT NOT NULL,
    file_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    PRIMARY KEY (training_id, file_id),
    CONSTRAINT fk_training_files_training
        FOREIGN KEY (training_id) REFERENCES trainings(training_id),
    CONSTRAINT fk_training_files_file
        FOREIGN KEY (file_id) REFERENCES files(file_id)
);

CREATE TABLE certification_files (
    certification_id BIGINT NOT NULL,
    file_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    PRIMARY KEY (certification_id, file_id),
    CONSTRAINT fk_certification_files_certification
        FOREIGN KEY (certification_id) REFERENCES certifications(certification_id),
    CONSTRAINT fk_certification_files_file
        FOREIGN KEY (file_id) REFERENCES files(file_id)
);

CREATE TABLE language_score_files (
    language_score_id BIGINT NOT NULL,
    file_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    PRIMARY KEY (language_score_id, file_id),
    CONSTRAINT fk_language_score_files_language_score
        FOREIGN KEY (language_score_id) REFERENCES language_scores(language_score_id),
    CONSTRAINT fk_language_score_files_file
        FOREIGN KEY (file_id) REFERENCES files(file_id)
);

CREATE TABLE award_files (
    award_id BIGINT NOT NULL,
    file_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    PRIMARY KEY (award_id, file_id),
    CONSTRAINT fk_award_files_award
        FOREIGN KEY (award_id) REFERENCES awards(award_id),
    CONSTRAINT fk_award_files_file
        FOREIGN KEY (file_id) REFERENCES files(file_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE career_files (
    career_id BIGINT NOT NULL,
    file_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    PRIMARY KEY (career_id, file_id),
    CONSTRAINT fk_career_files_career
        FOREIGN KEY (career_id) REFERENCES careers(career_id),
    CONSTRAINT fk_career_files_file
        FOREIGN KEY (file_id) REFERENCES files(file_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE activity_files (
    activity_id BIGINT NOT NULL,
    file_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    PRIMARY KEY (activity_id, file_id),
    CONSTRAINT fk_activity_files_activity
        FOREIGN KEY (activity_id) REFERENCES activities(activity_id),
    CONSTRAINT fk_activity_files_file
        FOREIGN KEY (file_id) REFERENCES files(file_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE experience_files (
    experience_id BIGINT NOT NULL,
    file_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    PRIMARY KEY (experience_id, file_id),
    CONSTRAINT fk_experience_files_experience
        FOREIGN KEY (experience_id) REFERENCES experiences(experience_id),
    CONSTRAINT fk_experience_files_file
        FOREIGN KEY (file_id) REFERENCES files(file_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE cover_letter_files (
    cover_letter_id BIGINT NOT NULL,
    file_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (cover_letter_id, file_id),
    CONSTRAINT fk_cover_letter_files_cover_letter
        FOREIGN KEY (cover_letter_id) REFERENCES cover_letters(cover_letter_id),
    CONSTRAINT fk_cover_letter_files_file
        FOREIGN KEY (file_id) REFERENCES files(file_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- 6. 지원 / 일정
-- =========================================================

CREATE TABLE applications (
    application_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    job_id BIGINT NULL,
    cover_letter_id BIGINT NULL,
    company_name VARCHAR(100) NOT NULL,
    position VARCHAR(100) NULL,
    application_status VARCHAR(30) NOT NULL,
    applied_at DATETIME NULL,
    deadline DATETIME NULL,
    memo TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    INDEX idx_applications_user_id (user_id),
    INDEX idx_applications_job_id (job_id),
    INDEX idx_applications_cover_letter_id (cover_letter_id),
    INDEX idx_applications_status (application_status),
    INDEX idx_applications_deadline (deadline),
    CONSTRAINT fk_applications_user
        FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT fk_applications_job
        FOREIGN KEY (job_id) REFERENCES jobs(job_id),
    CONSTRAINT fk_applications_cover_letter
        FOREIGN KEY (cover_letter_id) REFERENCES cover_letters(cover_letter_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE application_files (
    application_id BIGINT NOT NULL,
    file_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (application_id, file_id),
    CONSTRAINT fk_application_files_application
        FOREIGN KEY (application_id) REFERENCES applications(application_id),
    CONSTRAINT fk_application_files_file
        FOREIGN KEY (file_id) REFERENCES files(file_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE schedules (
    schedule_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    application_id BIGINT NULL,
    schedule_type_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    start_at DATETIME NOT NULL,
    end_at DATETIME NULL,
    location VARCHAR(100) NULL,
    memo TEXT NULL,
    reminder_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    INDEX idx_schedules_user_id (user_id),
    INDEX idx_schedules_application_id (application_id),
    INDEX idx_schedules_schedule_type_id (schedule_type_id),
    INDEX idx_schedules_start_at (start_at),
    CONSTRAINT fk_schedules_user
        FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT fk_schedules_application
        FOREIGN KEY (application_id) REFERENCES applications(application_id),
    CONSTRAINT fk_schedules_schedule_type
        FOREIGN KEY (schedule_type_id) REFERENCES schedule_types(schedule_type_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- 7. 기본 데이터 추가
-- =========================================================
-- 테스트 계정 초기 데이터
-- 비밀번호 원문: 1234

INSERT INTO users (
    login_id,
    email,
    password,
    name,
    phone,
    preferred_job,
    role,
    status,
    created_at,
    updated_at
) VALUES
(
    'user',
    'ssafy@ssafy.com',
    '$2a$10$shpo8pSHEV90JzpIchfnkOS/VvelowKSupjQIDS6TZuoIHE6irkDO',
    '일반사용자',
    '010-1111-1111',
    '백엔드',
    'USER',
    'ACTIVE',
    NOW(),
    NOW()
),
(
    'admin',
    'admin@ssafy.com',
    '$2a$10$shpo8pSHEV90JzpIchfnkOS/VvelowKSupjQIDS6TZuoIHE6irkDO',
    '관리자',
    '010-2222-2222',
    '관리자',
    'ADMIN',
    'ACTIVE',
    NOW(),
    NOW()
);

INSERT INTO schedule_types (code, name) VALUES
('DEADLINE', '지원 마감'),
('INTERVIEW', '면접'),
('TEST', '시험'),
('APTITUDE_TEST', '인적성'),
('WRITTEN_TEST', '필기'),
('CODING_TEST', '코딩테스트'),
('RESULT', '결과 발표'),
('PERSONAL', '개인 일정'),
('ETC', '기타');

INSERT IGNORE INTO skills (name) VALUES
('Java'),
('Spring Boot'),
('MySQL'),
('Vue'),
('React'),
('Python'),
('FastAPI'),
('Docker'),
('AWS'),
('Git');

INSERT INTO tags (user_id, tag_name, is_default) VALUES
(NULL, '프로젝트', 1),
(NULL, '인턴십', 1),
(NULL, '대외활동', 1),
(NULL, '동아리', 1),
(NULL, '교육', 1),
(NULL, '공모전/수상', 1),
(NULL, '자격증', 1),
(NULL, '어학', 1),
(NULL, '봉사활동', 1),
(NULL, '아르바이트', 1),
(NULL, '논문/연구', 1),
(NULL, '기타', 1);


-- =========================================================
-- 8. 확인용
-- =========================================================

SHOW TABLES;
