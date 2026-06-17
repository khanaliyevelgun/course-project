--liquibase formatted sql

--changeset elgun:01-create-users-table
CREATE TABLE users (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    username             VARCHAR(255) NOT NULL,
    password             VARCHAR(255) NOT NULL,
    firstname            VARCHAR(255),
    lastname             VARCHAR(255),
    email                VARCHAR(255) NOT NULL,
    role                 VARCHAR(255) NOT NULL,
    is_enabled           BIT          NOT NULL,
    has_changed_password BIT          NOT NULL,
    created_at           DATETIME(6),
    updated_at           DATETIME(6),
    created_by           VARCHAR(255),
    updated_by           VARCHAR(255),
    PRIMARY KEY (id),
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email UNIQUE (email)
) ENGINE = InnoDB;
--rollback DROP TABLE users;
