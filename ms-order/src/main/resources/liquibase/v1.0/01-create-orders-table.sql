--liquibase formatted sql

--changeset elgun:01-create-orders-table
CREATE TABLE orders (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    customer_email   VARCHAR(255)  NOT NULL,
    pickup_address   VARCHAR(255)  NOT NULL,
    delivery_address VARCHAR(255)  NOT NULL,
    distance_km      DECIMAL(8,2)  NOT NULL,
    price            DECIMAL(10,2) NOT NULL,
    courier_id       BIGINT        NULL,
    status           VARCHAR(20)   NOT NULL,
    created_at       DATETIME      NULL,
    updated_at       DATETIME      NULL,
    created_by       VARCHAR(100)  NULL,
    updated_by       VARCHAR(100)  NULL,
    CONSTRAINT pk_orders PRIMARY KEY (id)
);

--changeset elgun:02-index-orders-customer-email
CREATE INDEX idx_orders_customer_email ON orders (customer_email);
