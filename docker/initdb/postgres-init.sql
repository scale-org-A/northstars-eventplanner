-- create databases
CREATE DATABASE userdb;
CREATE DATABASE bookingdb;
CREATE DATABASE paymentdb;

-- create minimal tables and demo rows
\connect userdb;
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE TABLE IF NOT EXISTS users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  username VARCHAR(64) UNIQUE NOT NULL,
  email VARCHAR(255) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  roles VARCHAR(255) NOT NULL DEFAULT 'USER',
  created_at TIMESTAMP DEFAULT NOW()
);
INSERT INTO users (username, email, password_hash)
VALUES ('demo', 'demo@northstars.dev', 'demo123') ON CONFLICT DO NOTHING;

\connect bookingdb;
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE TABLE IF NOT EXISTS bookings (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL,
  event_id VARCHAR(64) NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
  payment_id UUID,
  created_at TIMESTAMP DEFAULT NOW(),
  updated_at TIMESTAMP,
  -- Prevent duplicate active bookings for same user and event
  -- Application logic handles CANCELED/EXPIRED bookings separately
  CONSTRAINT uk_user_event_active UNIQUE (user_id, event_id)
);
-- Create indexes for faster queries
CREATE INDEX IF NOT EXISTS idx_bookings_user_id ON bookings(user_id);
CREATE INDEX IF NOT EXISTS idx_bookings_event_id ON bookings(event_id);
CREATE INDEX IF NOT EXISTS idx_bookings_status ON bookings(status);
CREATE INDEX IF NOT EXISTS idx_bookings_event_status ON bookings(event_id, status);

\connect paymentdb;
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE TABLE IF NOT EXISTS payments (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  booking_id UUID NOT NULL,
  amount DECIMAL(10, 2) NOT NULL,
  currency VARCHAR(3) NOT NULL DEFAULT 'TRY',
  status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
  provider_ref VARCHAR(255),
  created_at TIMESTAMP DEFAULT NOW(),
  updated_at TIMESTAMP
);
