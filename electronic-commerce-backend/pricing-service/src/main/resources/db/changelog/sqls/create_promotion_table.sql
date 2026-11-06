CREATE TABLE promotion(
    id              bigserial PRIMARY KEY,
    discount_type   varchar(50) NOT NULL,
    discount_value  numeric(19,4) NOT NULL CHECK (discount_value >= 0),
    ends_at         timestamp NOT NULL,
    priority        integer NOT NULL,
    conditions      json NOT NULL DEFAULT '[]'::json,
    budget_limit    numeric(19,4)  CHECK (budget_limit >= 0),
    budget_used     numeric(19,4)  NOT NULL DEFAULT 0 CHECK (budget_used >= 0),
    status          varchar(16)    NOT NULL DEFAULT 'DRAFT',
    version         bigint         NOT NULL DEFAULT 0,
    CONSTRAINT ck_promotion_budget CHECK (budget_limit IS NULL OR budget_used <= budget_limit)
);

CREATE TABLE promotion_target(
    promotion_id     bigint NOT NULL REFERENCES promotion(id) PRIMARY KEY,
    target_type      varchar(50) NOT NULL,
    target_value     json NOT NULL DEFAULT '{}'::json
);