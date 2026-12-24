CREATE TABLE active_promo_code (
    id bigserial PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    usage_count INT NOT NULL DEFAULT 1,
    expiration_date TIMESTAMP NOT NULL,
    promo_code_id BIGINT NOT NULL REFERENCES promo_code(id)
);
