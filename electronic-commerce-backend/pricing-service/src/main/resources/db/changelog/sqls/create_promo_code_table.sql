CREATE TABLE promo_code(
    id               bigserial PRIMARY KEY,
    code             varchar(50) NOT NULL UNIQUE,
    usage_limit      integer NOT NULL CHECK (usage_limit >= 0),
    used_count       integer NOT NULL DEFAULT 0 CHECK (used_count >= 0),
    promotion_id      bigint NOT NULL REFERENCES promotion(id) ON DELETE CASCADE,
    CONSTRAINT ck_promo_code_used
        CHECK (usage_limit IS NULL OR used_count <= usage_limit)
);

CREATE INDEX idx_promo_code_promotion ON promo_code (promotion_id);