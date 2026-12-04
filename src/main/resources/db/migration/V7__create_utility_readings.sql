CREATE TABLE utility_readings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    utility_type VARCHAR(20) NOT NULL,
    billing_month VARCHAR(7) NOT NULL,
    previous_reading DECIMAL(14, 3) NOT NULL,
    current_reading DECIMAL(14, 3) NOT NULL,
    units_consumed DECIMAL(14, 3) NOT NULL,
    recorded_by_username VARCHAR(50) NOT NULL,
    recorded_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_utility_reading_room_type_month
        UNIQUE (room_id, utility_type, billing_month),
    CONSTRAINT chk_utility_previous_reading CHECK (previous_reading >= 0),
    CONSTRAINT chk_utility_current_reading CHECK (current_reading >= previous_reading),
    CONSTRAINT chk_utility_units CHECK (units_consumed >= 0),
    CONSTRAINT fk_utility_readings_room
        FOREIGN KEY (room_id) REFERENCES rooms (id)
);

CREATE INDEX idx_utility_readings_month
    ON utility_readings (billing_month);
