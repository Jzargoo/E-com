CREATE TABLE base_price_history (
                                    id                    bigserial      PRIMARY KEY,
                                    product_id            bigint         NOT NULL,
                                    price                 numeric(19,4)  NOT NULL CHECK (price >= 0),
                                    created_at            timestamp     NOT NULL,
                                    shop_id               int            NOT NULL
);

-- To quickly find the price on some date
CREATE INDEX idx_base_price_product_time
    ON base_price_history (product_id, created_at DESC);