CREATE TABLE base_price_history (
                                    id                    Bigserial      PRIMARY KEY,
                                    product_id            bigint         NOT NULL,
                                    amount                numeric(19,4)  NOT NULL CHECK (amount >= 0),
                                    currency              char(3)        NOT NULL,
                                    valid_from            timestamptz    NOT NULL,
                                    source_event_version  bigint         NOT NULL,
                                    CONSTRAINT uq_base_price_event UNIQUE (product_id, source_event_version)
);

-- To quickly find the price on some date
CREATE INDEX idx_base_price_product_time
    ON base_price_history (product_id, valid_from DESC);



-- ---------------------------------------------------------------
-- Атомарное списание бюджета и лимита (вместо read-modify-write)
-- ---------------------------------------------------------------
-- UPDATE promotion
--    SET budget_used = budget_used + :amount
--  WHERE id = :id
--    AND (budget_limit IS NULL OR budget_used + :amount <= budget_limit);
--
-- UPDATE promo_code
--    SET used_count = used_count + 1
--  WHERE id = :id
--    AND (max_total_uses IS NULL OR used_count < max_total_uses);
-- Если затронуто 0 строк, лимит исчерпан.