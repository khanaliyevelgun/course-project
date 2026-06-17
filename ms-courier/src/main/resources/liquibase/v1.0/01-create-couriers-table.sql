--liquibase formatted sql

--changeset elgun:01-create-couriers-table
CREATE TABLE couriers (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    full_name    VARCHAR(150) NOT NULL,
    phone        VARCHAR(30)  NOT NULL,
    vehicle_type VARCHAR(20)  NOT NULL,
    status       VARCHAR(20)  NOT NULL,
    user_id      BIGINT       NULL,
    created_at   DATETIME     NULL,
    updated_at   DATETIME     NULL,
    created_by   VARCHAR(100) NULL,
    updated_by   VARCHAR(100) NULL,
    CONSTRAINT pk_couriers PRIMARY KEY (id),
    CONSTRAINT uq_couriers_phone UNIQUE (phone)
);

--changeset elgun:02-seed-demo-couriers
INSERT INTO couriers (full_name, phone, vehicle_type, status, created_by, updated_by)
VALUES ('Ali Mammadov', '+994500000001', 'BIKE',    'FREE', 'system', 'system'),
       ('Nigar Aliyeva', '+994500000002', 'SCOOTER', 'FREE', 'system', 'system'),
       ('Tural Hasanov', '+994500000003', 'CAR',     'FREE', 'system', 'system');
