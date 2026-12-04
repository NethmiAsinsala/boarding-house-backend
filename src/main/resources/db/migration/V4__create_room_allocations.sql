CREATE TABLE room_allocations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    application_id BIGINT NOT NULL,
    bed_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    confirmed_by_username VARCHAR(50) NOT NULL,
    reserved_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_room_allocations_application UNIQUE (application_id),
    CONSTRAINT fk_room_allocations_application
        FOREIGN KEY (application_id) REFERENCES accommodation_applications (id),
    CONSTRAINT fk_room_allocations_bed
        FOREIGN KEY (bed_id) REFERENCES beds (id)
);

CREATE INDEX idx_room_allocations_bed_status
    ON room_allocations (bed_id, status);
