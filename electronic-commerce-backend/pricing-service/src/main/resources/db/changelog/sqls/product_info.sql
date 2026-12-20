CREATE TABLE product_info (
    id                    bigserial      PRIMARY KEY,
    product_id            bigint         NOT NULL,
    shop_id               int            NOT NULL,
    status               varchar(20)    NOT NULL DEFAULT 'PENDING'
);