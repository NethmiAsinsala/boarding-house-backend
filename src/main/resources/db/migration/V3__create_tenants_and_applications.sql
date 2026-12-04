CREATE TABLE tenant_profiles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_account_id BIGINT NOT NULL,
    national_id VARCHAR(20) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    email VARCHAR(100) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(10) NOT NULL,
    address VARCHAR(300) NOT NULL,
    emergency_contact_name VARCHAR(100) NOT NULL,
    emergency_contact_phone VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_tenant_profiles_user UNIQUE (user_account_id),
    CONSTRAINT uk_tenant_profiles_national_id UNIQUE (national_id),
    CONSTRAINT fk_tenant_profiles_user
        FOREIGN KEY (user_account_id) REFERENCES user_accounts (id)
);

CREATE TABLE accommodation_applications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_profile_id BIGINT NOT NULL,
    preferred_room_type VARCHAR(20) NOT NULL,
    preferred_floor INT NULL,
    intended_check_in_date DATE NOT NULL,
    notes VARCHAR(500) NULL,
    status VARCHAR(20) NOT NULL,
    review_note VARCHAR(500) NULL,
    reviewed_by_username VARCHAR(50) NULL,
    reviewed_at DATETIME(6) NULL,
    submitted_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_applications_preferred_floor
        CHECK (preferred_floor IS NULL OR preferred_floor >= 0),
    CONSTRAINT fk_applications_tenant
        FOREIGN KEY (tenant_profile_id) REFERENCES tenant_profiles (id)
);

CREATE INDEX idx_applications_status
    ON accommodation_applications (status);

CREATE INDEX idx_applications_tenant
    ON accommodation_applications (tenant_profile_id);
