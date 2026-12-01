CREATE TABLE rooms (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_number VARCHAR(20) NOT NULL,
    floor INT NOT NULL,
    gender_designation VARCHAR(10) NOT NULL,
    room_type VARCHAR(20) NOT NULL,
    monthly_rent DECIMAL(10, 2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_rooms_room_number UNIQUE (room_number),
    CONSTRAINT chk_rooms_floor CHECK (floor >= 0),
    CONSTRAINT chk_rooms_monthly_rent CHECK (monthly_rent >= 0)
);

CREATE TABLE beds (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    bed_number VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_beds_room_and_number UNIQUE (room_id, bed_number),
    CONSTRAINT fk_beds_room FOREIGN KEY (room_id) REFERENCES rooms (id)
);
