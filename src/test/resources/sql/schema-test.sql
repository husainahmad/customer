-- Portable DDL for integration tests (H2 in MySQL compatibility mode).
-- Functional parity with V1 + V2 Flyway migrations; MySQL-only clauses
-- (ENGINE/CHARSET/ON UPDATE) and secondary indexes are omitted because they
-- do not affect query semantics under test.

CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    brand_id INT NULL,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(30),
    email VARCHAR(150),
    whatsapp_opt_in BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_customers_phone UNIQUE (phone)
);

CREATE TABLE customer_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT,
    session_token VARCHAR(100) NOT NULL,
    source VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_customer_sessions_token UNIQUE (session_token),
    CONSTRAINT fk_customer_sessions_customer FOREIGN KEY (customer_id) REFERENCES customers (id)
);

CREATE TABLE customer_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL,
    message TEXT NOT NULL,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_customer_messages_session FOREIGN KEY (session_id) REFERENCES customer_sessions (id)
);

CREATE TABLE customer_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    customer_id BIGINT NULL,
    store_id INT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    paid_at TIMESTAMP NULL,
    items_json TEXT NULL,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_ct_order_id UNIQUE (order_id)
);

CREATE TABLE customer_identities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    provider VARCHAR(30) NOT NULL,
    external_id VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_ci_provider_external UNIQUE (provider, external_id)
);

CREATE TABLE loyalty_accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    points_balance INT NOT NULL DEFAULT 0,
    lifetime_points INT NOT NULL DEFAULT 0,
    tier VARCHAR(30) NOT NULL DEFAULT 'BRONZE',
    updated_at TIMESTAMP NULL,
    CONSTRAINT uk_la_customer_id UNIQUE (customer_id)
);

CREATE TABLE loyalty_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id BIGINT NOT NULL,
    type VARCHAR(20) NOT NULL,
    points INT NOT NULL,
    order_id INT NULL,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_lt_order_type UNIQUE (order_id, type)
);

CREATE TABLE visits (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    store_id INT NULL,
    visit_token VARCHAR(64) NOT NULL,
    started_at TIMESTAMP NOT NULL,
    ended_at TIMESTAMP NULL,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_v_visit_token UNIQUE (visit_token)
);

CREATE TABLE customer_metrics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    total_spend DECIMAL(14,2) NOT NULL DEFAULT 0,
    visit_count INT NOT NULL DEFAULT 0,
    avg_order_value DECIMAL(12,2) NOT NULL DEFAULT 0,
    last_visit_at TIMESTAMP NULL,
    favorite_category_id INT NULL,
    churn_score DECIMAL(10,4) NULL,
    updated_at TIMESTAMP NULL,
    CONSTRAINT uk_cm_customer_id UNIQUE (customer_id)
);

CREATE TABLE customer_segments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    segment_code VARCHAR(40) NOT NULL,
    score DECIMAL(10,4) NULL,
    assigned_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    CONSTRAINT uk_cs_customer_segment UNIQUE (customer_id, segment_code)
);

CREATE TABLE campaigns (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(150) NOT NULL,
    type VARCHAR(40) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    brand_id INT NOT NULL DEFAULT 1,
    discount_type VARCHAR(20) NULL,
    discount_value DECIMAL(12,2) NULL,
    start_at TIMESTAMP NULL,
    end_at TIMESTAMP NULL,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_c_code UNIQUE (code)
);

CREATE TABLE campaign_rules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campaign_id BIGINT NOT NULL,
    rule_type VARCHAR(40) NOT NULL,
    rule_value VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE vouchers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL,
    campaign_id BIGINT NOT NULL,
    customer_id BIGINT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    expires_at TIMESTAMP NULL,
    redeemed_at TIMESTAMP NULL,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_v_code UNIQUE (code)
);

CREATE TABLE voucher_redemptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    voucher_id BIGINT NOT NULL,
    order_id INT NOT NULL,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_vr_order_id UNIQUE (order_id)
);

CREATE TABLE campaign_audiences (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campaign_id BIGINT NOT NULL,
    brand_id INT NOT NULL,
    filter_json TEXT NULL,
    audience_size INT NOT NULL DEFAULT 0,
    expected_redemptions INT NOT NULL DEFAULT 0,
    discount_exposure DECIMAL(14,2) NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'PREVIEW',
    created_by VARCHAR(100) NULL,
    approved_by VARCHAR(100) NULL,
    approved_at TIMESTAMP NULL,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE insights (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NULL,
    type VARCHAR(30) NOT NULL,
    title VARCHAR(200) NOT NULL,
    body TEXT NULL,
    confidence DECIMAL(6,4) NULL,
    generated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP
);
