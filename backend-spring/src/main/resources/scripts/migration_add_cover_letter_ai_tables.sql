USE apply_mate;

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
