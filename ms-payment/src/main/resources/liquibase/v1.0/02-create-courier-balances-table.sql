--liquibase formatted sql

--changeset elgun:03-create-courier-balances-table
CREATE TABLE courier_balances (
    id         BIGINT        NOT NULL AUTO_INCREMENT,
    courier_id BIGINT        NOT NULL,
    balance    DECIMAL(12,2) NOT NULL,
    turnover   DECIMAL(12,2) NOT NULL,
    created_at DATETIME      NULL,
    updated_at DATETIME      NULL,
    created_by VARCHAR(100)  NULL,
    updated_by VARCHAR(100)  NULL,
    CONSTRAINT pk_courier_balances PRIMARY KEY (id),
    CONSTRAINT uq_courier_balances_courier_id UNIQUE (courier_id)
);
