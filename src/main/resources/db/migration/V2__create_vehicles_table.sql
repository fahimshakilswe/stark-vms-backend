-- V2: Create vehicles table
CREATE TABLE IF NOT EXISTS vehicles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_number VARCHAR(50) NOT NULL,
    company VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    brand VARCHAR(50) NOT NULL,
    model VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_vehicles_vehicle_number UNIQUE (vehicle_number)
);

CREATE INDEX idx_vehicles_company ON vehicles (company);
CREATE INDEX idx_vehicles_type ON vehicles (type);
CREATE INDEX idx_vehicles_brand ON vehicles (brand);
CREATE INDEX idx_vehicles_model ON vehicles (model);
CREATE INDEX idx_vehicles_status ON vehicles (status);
