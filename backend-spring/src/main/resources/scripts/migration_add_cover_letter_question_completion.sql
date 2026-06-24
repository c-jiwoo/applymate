USE apply_mate;

ALTER TABLE cover_letter_questions
    ADD COLUMN is_completed BOOLEAN NOT NULL DEFAULT FALSE
        AFTER is_space_included;
