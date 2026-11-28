-- ============================================================================
-- Stark VMS Mock Data Script
-- Extracted and adapted from reference dataset (square stark-vms-backend)
-- Compatible with MySQL 8+
-- ============================================================================

-- 1. Default Users
-- Default credentials:
--   User:  fleet@stark.com  / FleetPass123!
--   Admin: admin@stark.com  / AdminPass123!
INSERT INTO users (full_name, email, password, role)
VALUES 
  ('Fleet Manager', 'fleet@stark.com', '$2a$10$wN18U.z/2Wk1.mH1rQ4Yveq8f74F75q5uP7RkeFh2KzBqXyC2Pqfa', 'USER'),
  ('System Administrator', 'admin@stark.com', '$2a$10$wN18U.z/2Wk1.mH1rQ4Yveq8f74F75q5uP7RkeFh2KzBqXyC2Pqfa', 'ADMIN')
ON DUPLICATE KEY UPDATE full_name = VALUES(full_name);

-- 2. Mock Fleet Vehicles (20 vehicles from square stark-vms-backend reference dataset)
INSERT INTO vehicles (vehicle_number, vehicle_type, brand, model, manufacturing_year, color, fuel_type, seating_capacity, driver_name, driver_phone, status)
VALUES
  ('DHA-METRO-GA-11-1001', 'CAR', 'Toyota', 'Corolla Altis', 2022, 'Silver', 'OCTANE', 5, 'Rahim Uddin', '+8801711000001', 'Available'),
  ('DHA-METRO-GA-11-1002', 'CAR', 'Honda', 'Civic', 2023, 'White', 'PETROL', 5, 'Karim Ahmed', '+8801711000002', 'Active'),
  ('DHA-METRO-GHA-13-2001', 'SUV', 'Toyota', 'Land Cruiser Prado', 2021, 'Black', 'DIESEL', 7, 'Jamal Hossain', '+8801711000003', 'Available'),
  ('DHA-METRO-GHA-13-2002', 'SUV', 'Mitsubishi', 'Pajero Sport', 2020, 'Pearl White', 'DIESEL', 7, 'Kamal Mia', '+8801711000004', 'Maintence'),
  ('DHA-METRO-CHA-15-3001', 'MICROBUS', 'Toyota', 'HiAce', 2022, 'Silver', 'CNG', 12, 'Rafiqul Islam', '+8801711000005', 'Available'),
  ('DHA-METRO-CHA-15-3002', 'MICROBUS', 'Nissan', 'Urvan', 2019, 'White', 'DIESEL', 14, 'Shafiqul Alam', '+8801711000006', 'Active'),
  ('DHA-METRO-MA-17-4001', 'VAN', 'Suzuki', 'Every', 2021, 'White', 'LPG', 7, 'bellal Hossain', '+8801711000007', 'Available'),
  ('DHA-METRO-TA-19-5001', 'TRUCK', 'Tata', 'LPT 1615', 2018, 'Blue', 'DIESEL', 3, 'Monirul Islam', '+8801711000008', 'Active'),
  ('DHA-METRO-TA-19-5002', 'TRUCK', 'Isuzu', 'NKR', 2020, 'White', 'DIESEL', 3, 'Habibur Rahman', '+8801711000009', 'Available'),
  ('DHA-METRO-NA-21-6001', 'PICKUP', 'Mahindra', 'Bolero Pik-Up', 2021, 'White', 'DIESEL', 2, 'Sohrab Ali', '+8801711000010', 'Available'),
  ('DHA-METRO-NA-21-6002', 'PICKUP', 'Toyota', 'Hilux', 2023, 'Grey', 'DIESEL', 5, 'Anwar Hossain', '+8801711000011', 'Active'),
  ('DHA-METRO-BA-23-7001', 'BUS', 'Hino', '1J Plus', 2019, 'Green', 'DIESEL', 40, 'Delwar Hossain', '+8801711000012', 'Available'),
  ('DHA-METRO-BA-23-7002', 'BUS', 'Ashok Leyland', 'Viking', 2018, 'Blue', 'CNG', 45, 'Mizanur Rahman', '+8801711000013', 'Maintence'),
  ('DHA-METRO-LA-25-8001', 'MOTORCYCLE', 'Yamaha', 'FZ-S V3', 2023, 'Matte Black', 'OCTANE', 2, 'Tanvir Hasan', '+8801711000014', 'Available'),
  ('DHA-METRO-LA-25-8002', 'MOTORCYCLE', 'Bajaj', 'Pulsar 150', 2022, 'Red', 'PETROL', 2, 'Sajid Khan', '+8801711000015', 'Active'),
  ('CTG-METRO-GA-11-9001', 'CAR', 'Toyota', 'Axio Hybrid', 2021, 'Pearl', 'HYBRID', 5, 'Faruk Ahmed', '+8801711000016', 'Available'),
  ('CTG-METRO-GA-11-9002', 'CAR', 'Toyota', 'Premio', 2020, 'Red Wine', 'OCTANE', 5, 'Nasir Uddin', '+8801711000017', 'Available'),
  ('CTG-METRO-GHA-13-9003', 'SUV', 'Hyundai', 'Tucson', 2023, 'Dark Grey', 'HYBRID', 5, 'Imran Hossain', '+8801711000018', 'Available'),
  ('SYL-METRO-GA-11-9004', 'CAR', 'BYD', 'Atto 3', 2024, 'Blue', 'ELECTRIC', 5, 'Zahidul Islam', '+8801711000019', 'Available'),
  ('RAJ-METRO-CHA-15-9005', 'MICROBUS', 'Toyota', 'Noah', 2021, 'Black', 'HYBRID', 8, 'Alamin Mia', '+8801711000020', 'Inactive')
ON DUPLICATE KEY UPDATE
  vehicle_type = VALUES(vehicle_type),
  brand = VALUES(brand),
  model = VALUES(model),
  manufacturing_year = VALUES(manufacturing_year),
  color = VALUES(color),
  fuel_type = VALUES(fuel_type),
  seating_capacity = VALUES(seating_capacity),
  driver_name = VALUES(driver_name),
  driver_phone = VALUES(driver_phone),
  status = VALUES(status);
