CREATE TABLE base_price_history (
                                    id                    bigserial      PRIMARY KEY,
                                    price                 numeric(19,4)  NOT NULL CHECK (price >= 0),
                                    created_at            timestamp     NOT NULL,
                                    product_info_id       bigint        NOT NULL REFERENCES product_info(product_id)
);

-- To quickly find the price on some date
CREATE INDEX idx_base_price_product_time
    ON base_price_history (created_at DESC);