CREATE TABLE rate_settings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    rate_type VARCHAR(50) NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    effective_from DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    requested_by_username VARCHAR(50) NOT NULL,
    requested_at DATETIME(6) NOT NULL,
    reviewed_by_username VARCHAR(50) NULL,
    reviewed_at DATETIME(6) NULL,
    rejection_reason VARCHAR(300) NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_rate_amount CHECK (amount >= 0)
);

CREATE INDEX idx_rate_settings_type_status_date
    ON rate_settings (rate_type, status, effective_from);
