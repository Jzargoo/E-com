CREATE TABLE redemption (
    id             bigserial PRIMARY KEY,
    promo_code_id  bigint NOT NULL REFERENCES promo_code(id) ON DELETE CASCADE,
    promotion_id   bigint NOT NULL REFERENCES promotion(id) ON DELETE CASCADE,
    user_id        bigint NOT NULL,
    expires_at     timestamp NOT NULL,
    order_id       bigint NOT NULL ,
    redeemed_at    timestamp NOT NULL DEFAULT now(),
    status         varchar(32) NOT NULL DEFAULT 'RESERVED',
    UNIQUE(promo_code_id, user_id)
);

CREATE UNIQUE INDEX uq_redemption_active_per_order
    ON redemption (promotion_id, order_id)
    WHERE status <> 'RELEASED';

CREATE INDEX idx_redemption_user_code ON redemption (promo_code_id, user_id)
    WHERE status <> 'RELEASED';

CREATE INDEX idx_redemption_expiring ON redemption (expires_at)
    WHERE status = 'RESERVED';
