-- V2__seed_data.sql
-- Seed default rate limit rules and admin user

INSERT INTO rate_limit_rules (tier, endpoint_pattern, requests_per_minute, requests_per_day, burst_limit)
VALUES
    ('STARTER',    '/api/v1/addresses',  60,    5000,   80),
    ('GROWTH',     '/api/v1/addresses',  300,   200000, 400),
    ('ENTERPRISE', '/api/v1/addresses',  2000,  5000000,3000);

-- Default super admin (password: ChangeMe123! — bcrypt hash)
-- IMPORTANT: Change this immediately after first login!
INSERT INTO admin_users (email, password_hash, full_name, role)
VALUES (
    'admin@digitaladdress.ke',
    '$2a$12$8B/2noPRMwUoS38U60zIg.7zHa2TYyDXhNfyJMSjgVyUQY0KfhDWe',
    'System Administrator',
    'SUPER_ADMIN'
);
