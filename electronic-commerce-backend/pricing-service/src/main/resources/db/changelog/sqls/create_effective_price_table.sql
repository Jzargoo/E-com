-- Read model of price calculation for products. This table is used to store the effective price of a product after applying all discount
CREATE TABLE effective_price (
                                 id            bigserial PRIMARY KEY,
                                 product_id    bigint,
                                 base_price    numeric(19,4)  NOT NULL CHECK (base_price >= 0),
                                 final_price   numeric(19,4)  NOT NULL CHECK (final_price >= 0),
                                 breakdown     json           NOT NULL DEFAULT '[]'::json,
                                 version       bigint         NOT NULL,
                                 calculated_at timestamp    NOT NULL DEFAULT now()
);

CREATE INDEX idx_effective_price_product ON effective_price (product_id);