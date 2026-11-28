-- V3: Update vehicles table schema to support new fields and remove company/type
ALTER TABLE vehicles DROP COLUMN company;
ALTER TABLE vehicles DROP COLUMN type;

ALTER TABLE vehicles ADD COLUMN vehicle_type VARCHAR(50) NOT NULL DEFAULT 'CAR';
ALTER TABLE vehicles ADD COLUMN manufacturing_year INT NULL;
ALTER TABLE vehicles ADD COLUMN color VARCHAR(50) NULL;
ALTER TABLE vehicles ADD COLUMN fuel_type VARCHAR(50) NOT NULL DEFAULT 'OCTANE';
ALTER TABLE vehicles ADD COLUMN seating_capacity INT NULL;
ALTER TABLE vehicles ADD COLUMN driver_name VARCHAR(100) NULL;
ALTER TABLE vehicles ADD COLUMN driver_phone VARCHAR(50) NULL;

CREATE INDEX idx_vehicles_vehicle_type ON vehicles (vehicle_type);
CREATE INDEX idx_vehicles_fuel_type ON vehicles (fuel_type);
