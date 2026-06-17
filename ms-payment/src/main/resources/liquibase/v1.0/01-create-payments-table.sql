--liquibase formatted sql

--changeset elgun:01-create-payments-table
CREATE TABLE payments (
    id         BIGINT        NOT NULL AUTO_INCREMENT,
    order_id   BIGINT        NOT NULL,
    courier_id BIGINT        NOT NULL,
    amount     DECIMAL(10,2) NOT NULL,
    earning    DECIMAL(10,2) NULL,
    status     VARCHAR(20)   NOT NULL,
    created_at DATETIME      NULL,
    updated_at DATETIME      NULL,
    created_by VARCHAR(100)  NULL,
    updated_by VARCHAR(100)  NULL,
    CONSTRAINT pk_payments PRIMARY KEY (id),
    CONSTRAINT uq_payments_order_id UNIQUE (order_id)
);

--changeset elgun:02-index-payments-courier
CREATE INDEX idx_payments_courier_id ON payments (courier_id);
