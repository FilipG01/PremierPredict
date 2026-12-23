ALTER TABLE predictions
    ADD COLUMN score_type VARCHAR(2),
    ADD COLUMN points INTEGER,
    ADD COLUMN scored_at TIMESTAMP WITH TIME ZONE;

ALTER TABLE predictions
    ADD CONSTRAINT valid_prediction_scoring
        CHECK (
            (
                score_type IS NULL
                    AND points IS NULL
                    AND scored_at IS NULL
                )
                OR
            (
                score_type IS NOT NULL
                    AND points IS NOT NULL
                    AND scored_at IS NOT NULL
                    AND (
                    (score_type = 'FS' AND points = 3)
                        OR (score_type = 'HS' AND points = 1)
                        OR (score_type = 'NS' AND points = 0)
                    )
                )
            );