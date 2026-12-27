CREATE TABLE product_info (
    product_id                    bigint      PRIMARY KEY,
    shop_id               int            NOT NULL,
    status               varchar(20)    NOT NULL DEFAULT 'PENDING'
);