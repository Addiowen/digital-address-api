-- V3: Fix column type mismatch on tenants.country_code
-- Hibernate 6.x maps @Column(length=2) on a String field to VARCHAR (Types#VARCHAR),
-- but the original schema defined CHAR(2) which Postgres stores as bpchar (Types#CHAR).
-- This migration aligns the DB type with what Hibernate expects during schema validation.

ALTER TABLE tenants
    ALTER COLUMN country_code TYPE VARCHAR(2);
