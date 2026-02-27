-- V1__init_schema.sql
-- Digital Address Kenya - Initial Schema

-- Enable required extensions
CREATE EXTENSION IF NOT EXISTS postgis;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- ============================================================
-- TENANTS
-- ============================================================
CREATE TABLE tenants (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    business_name       VARCHAR(255) NOT NULL,
    business_email      VARCHAR(255) UNIQUE NOT NULL,
    business_phone      VARCHAR(20),
    country_code        CHAR(2) DEFAULT 'KE',
    tier                VARCHAR(20) DEFAULT 'STARTER'
                        CHECK (tier IN ('STARTER', 'GROWTH', 'ENTERPRISE')),
    status              VARCHAR(20) DEFAULT 'ACTIVE'
                        CHECK (status IN ('ACTIVE', 'SUSPENDED', 'PENDING')),
    monthly_quota       INTEGER DEFAULT 1000,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted_at          TIMESTAMPTZ
);

-- ============================================================
-- API CREDENTIALS
-- ============================================================
CREATE TABLE api_credentials (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id           UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    api_key             VARCHAR(64) UNIQUE NOT NULL,
    api_key_prefix      VARCHAR(12) NOT NULL,
    api_secret_hash     TEXT NOT NULL,
    environment         VARCHAR(10) DEFAULT 'LIVE'
                        CHECK (environment IN ('SANDBOX', 'LIVE')),
    is_active           BOOLEAN DEFAULT TRUE,
    last_used_at        TIMESTAMPTZ,
    expires_at          TIMESTAMPTZ,
    created_at          TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_api_credentials_key    ON api_credentials(api_key);
CREATE INDEX idx_api_credentials_tenant ON api_credentials(tenant_id);

-- ============================================================
-- ADDRESSES
-- ============================================================
CREATE TABLE addresses (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id               UUID NOT NULL REFERENCES tenants(id),
    address_code            VARCHAR(20) UNIQUE NOT NULL,

    location                GEOMETRY(POINT, 4326) NOT NULL,
    latitude                DECIMAL(10, 8) NOT NULL,
    longitude               DECIMAL(11, 8) NOT NULL,
    altitude_meters         DECIMAL(8, 2),

    country                 VARCHAR(100) DEFAULT 'Kenya',
    county                  VARCHAR(100) NOT NULL,
    sub_county              VARCHAR(100) NOT NULL,
    ward                    VARCHAR(100),
    estate_area             VARCHAR(150),

    landmark                VARCHAR(255),
    building_name           VARCHAR(150),
    floor_number            VARCHAR(20),
    house_number            VARCHAR(50),
    street_name             VARCHAR(150),
    description             TEXT,

    gate_photo_url          VARCHAR(500),
    plus_code               VARCHAR(20),

    status                  VARCHAR(20) DEFAULT 'ACTIVE'
                            CHECK (status IN ('ACTIVE', 'INACTIVE', 'FLAGGED')),
    is_verified             BOOLEAN DEFAULT FALSE,
    verification_count      INTEGER DEFAULT 0,
    failed_delivery_count   INTEGER DEFAULT 0,
    delivery_success_rate   DECIMAL(5, 2) DEFAULT 0.00,

    created_by_user_id      UUID,
    source                  VARCHAR(50) DEFAULT 'API',
    created_at              TIMESTAMPTZ DEFAULT NOW(),
    updated_at              TIMESTAMPTZ DEFAULT NOW(),
    deleted_at              TIMESTAMPTZ
);

CREATE INDEX idx_addresses_location   ON addresses USING GIST(location);
CREATE INDEX idx_addresses_code       ON addresses(address_code);
CREATE INDEX idx_addresses_tenant     ON addresses(tenant_id);
CREATE INDEX idx_addresses_county     ON addresses(county);
CREATE INDEX idx_addresses_verified   ON addresses(is_verified);
CREATE INDEX idx_addresses_status     ON addresses(status);
CREATE INDEX idx_addresses_composite  ON addresses(tenant_id, status, is_verified);

-- ============================================================
-- DELIVERY EVENTS
-- ============================================================
CREATE TABLE delivery_events (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    address_id          UUID NOT NULL REFERENCES addresses(id),
    tenant_id           UUID NOT NULL REFERENCES tenants(id),
    delivery_reference  VARCHAR(100),
    outcome             VARCHAR(20) NOT NULL
                        CHECK (outcome IN ('SUCCESS', 'FAILED', 'PARTIAL', 'RETURNED')),
    failure_reason      VARCHAR(255),
    delivery_location   GEOMETRY(POINT, 4326),
    accuracy_meters     DECIMAL(8, 2),
    courier_agent_id    VARCHAR(100),
    notes               TEXT,
    delivered_at        TIMESTAMPTZ,
    created_at          TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_delivery_events_address ON delivery_events(address_id);
CREATE INDEX idx_delivery_events_tenant  ON delivery_events(tenant_id);
CREATE INDEX idx_delivery_events_outcome ON delivery_events(outcome);
CREATE INDEX idx_delivery_events_date    ON delivery_events(created_at);

-- ============================================================
-- API USAGE LOGS
-- ============================================================
CREATE TABLE api_usage_logs (
    id                  BIGSERIAL PRIMARY KEY,
    tenant_id           UUID NOT NULL REFERENCES tenants(id),
    credential_id       UUID REFERENCES api_credentials(id),
    endpoint            VARCHAR(200) NOT NULL,
    http_method         VARCHAR(10) NOT NULL,
    status_code         INTEGER NOT NULL,
    response_time_ms    INTEGER,
    ip_address          INET,
    user_agent          TEXT,
    request_id          UUID,
    billed              BOOLEAN DEFAULT FALSE,
    created_at          TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_usage_logs_tenant_date ON api_usage_logs(tenant_id, created_at);
CREATE INDEX idx_usage_logs_endpoint    ON api_usage_logs(endpoint);

-- ============================================================
-- RATE LIMIT RULES
-- ============================================================
CREATE TABLE rate_limit_rules (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id           UUID REFERENCES tenants(id),
    tier                VARCHAR(20),
    endpoint_pattern    VARCHAR(200),
    requests_per_minute INTEGER DEFAULT 60,
    requests_per_day    INTEGER DEFAULT 10000,
    burst_limit         INTEGER DEFAULT 100,
    created_at          TIMESTAMPTZ DEFAULT NOW()
);

-- ============================================================
-- AUDIT LOGS
-- ============================================================
CREATE TABLE audit_logs (
    id              BIGSERIAL PRIMARY KEY,
    tenant_id       UUID,
    entity_type     VARCHAR(50) NOT NULL,
    entity_id       UUID NOT NULL,
    action          VARCHAR(50) NOT NULL,
    old_values      JSONB,
    new_values      JSONB,
    performed_by    VARCHAR(100),
    ip_address      INET,
    request_id      UUID,
    created_at      TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_audit_logs_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_logs_tenant ON audit_logs(tenant_id, created_at);

-- ============================================================
-- ADMIN USERS
-- ============================================================
CREATE TABLE admin_users (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    email           VARCHAR(255) UNIQUE NOT NULL,
    password_hash   TEXT NOT NULL,
    full_name       VARCHAR(200),
    role            VARCHAR(30) DEFAULT 'SUPPORT'
                    CHECK (role IN ('SUPER_ADMIN', 'ADMIN', 'SUPPORT', 'READ_ONLY')),
    is_active       BOOLEAN DEFAULT TRUE,
    last_login_at   TIMESTAMPTZ,
    created_at      TIMESTAMPTZ DEFAULT NOW()
);

-- ============================================================
-- AUTO-UPDATE TRIGGERS
-- ============================================================
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_addresses_updated_at
    BEFORE UPDATE ON addresses
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_tenants_updated_at
    BEFORE UPDATE ON tenants
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
