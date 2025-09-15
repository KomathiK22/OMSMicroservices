-- Database setup script for OMS Microservices
-- Run this in your PostgreSQL client (psql, pgAdmin, etc.)

-- Create databases
CREATE DATABASE inventorydb;
CREATE DATABASE orderdb;

-- Create user (optional, if you want a specific user)
-- CREATE USER omsuser WITH PASSWORD 'omspassword';
-- GRANT ALL PRIVILEGES ON DATABASE inventorydb TO omsuser;
-- GRANT ALL PRIVILEGES ON DATABASE orderdb TO omsuser;

-- Verify databases were created
\l



