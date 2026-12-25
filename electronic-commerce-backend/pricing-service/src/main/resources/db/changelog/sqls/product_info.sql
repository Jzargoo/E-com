CREATE TABLE product_info (
    id                    bigint      PRIMARY KEY,
    shop_id               int            NOT NULL,
    status               varchar(20)    NOT NULL DEFAULT 'PENDING'
);