CREATE TABLE check_ins (
    id BIGINT NOT NULL AUTO_INCREMENT,
    allocation_id BIGINT NOT NULL,
    check_in_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    recorded_by_username VARCHAR(50) NOT NULL,
    activated_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_check_ins_allocation UNIQUE (allocation_id),
    CONSTRAINT fk_check_ins_allocation
        FOREIGN KEY (allocation_id) REFERENCES room_allocations (id)
);

CREATE TABLE deposits (
    id BIGINT NOT NULL AUTO_INCREMENT,
    check_in_id BIGINT NOT NULL,
    deposit_amount DECIMAL(12, 2) NOT NULL,
    first_rent_amount DECIMAL(12, 2) NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    payment_reference VARCHAR(100) NULL,
    status VARCHAR(30) NOT NULL,
    collected_by_username VARCHAR(50) NOT NULL,
    collected_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_deposits_check_in UNIQUE (check_in_id),
    CONSTRAINT chk_deposits_amount CHECK (deposit_amount >= 0),
    CONSTRAINT chk_first_rent_amount CHECK (first_rent_amount >= 0),
    CONSTRAINT fk_deposits_check_in
        FOREIGN KEY (check_in_id) REFERENCES check_ins (id)
);
