-- PostgreSQL setup for SDA Tithe Management System
-- 1) Create the database (run as the postgres superuser):
--      CREATE DATABASE sda_tithe;
-- 2) Tables are created automatically by Hibernate (spring.jpa.hibernate.ddl-auto=update).
--    This script is the equivalent manual DDL if you prefer to create them yourself
--    (then set spring.jpa.hibernate.ddl-auto=validate).
-- 3) The default manager account (name: manager) is seeded by the app on first start.

CREATE TABLE IF NOT EXISTS tithe_managers (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(80)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS churches (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(120) NOT NULL UNIQUE,
    district      VARCHAR(80),
    sector        VARCHAR(80),
    password_hash VARCHAR(255) NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW(),
    manager_id    BIGINT REFERENCES tithe_managers(id)
);

CREATE TABLE IF NOT EXISTS members (
    id                 BIGSERIAL PRIMARY KEY,
    full_name          VARCHAR(120) NOT NULL,
    phone              VARCHAR(20)  NOT NULL UNIQUE,
    email              VARCHAR(120) UNIQUE,
    password_hash      VARCHAR(255) NOT NULL,
    preferred_language VARCHAR(5)   NOT NULL DEFAULT 'en',
    church_id          BIGINT       NOT NULL REFERENCES churches(id)
);

CREATE TABLE IF NOT EXISTS tithes (
    id                BIGSERIAL PRIMARY KEY,
    amount            NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    method            VARCHAR(10)   NOT NULL,
    status            VARCHAR(10)   NOT NULL,
    payer_type        VARCHAR(10)   NOT NULL,
    payment_date      TIMESTAMP     NOT NULL,
    receipt_number    VARCHAR(40)   NOT NULL UNIQUE,
    payment_reference VARCHAR(60),
    recorded_by       VARCHAR(80),
    member_id         BIGINT REFERENCES members(id),
    church_id         BIGINT REFERENCES churches(id),
    manager_id        BIGINT REFERENCES tithe_managers(id)
);

CREATE INDEX IF NOT EXISTS idx_tithes_church_date ON tithes(church_id, payment_date);
CREATE INDEX IF NOT EXISTS idx_tithes_member      ON tithes(member_id);
