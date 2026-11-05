CREATE TABLE campaign (
    id             bigserial PRIMARY KEY,
    name           varchar(255) NOT NULL,
    status         varchar(50) NOT NULL,
    starts_at      timestamp NOT NULL,
    ends_at        timestamp NOT NULL,
    promotion_id   bigint NOT NULL REFERENCES promotion(id) ON DELETE CASCADE
);

CREATE TABLE campaign_enrollment(
    id             bigserial   PRIMARY KEY,
    campaign_id    bigint      NOT NULL REFERENCES campaign(id),
    product_id     bigint      NOT NULL,
    shop_id        bigint      NOT NULL,
    enrolled_at    timestamp   NOT NULL DEFAULT now(),
    UNIQUE(campaign_id, product_id, shop_id)
);