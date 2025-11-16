-- Supabase PostgreSQL Schema for Encrypted Messaging System
-- Run this in Supabase SQL Editor


-- Person 1 table: stores P1's keys and messages
CREATE TABLE IF NOT EXISTS person1_table (
    id SERIAL PRIMARY KEY,
    sender_id VARCHAR(50),
    receiver_id VARCHAR(50),
    encrypted_message TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Person 2 table: stores P2's keys and messages
CREATE TABLE IF NOT EXISTS person2_table (
    id SERIAL PRIMARY KEY,
    sender_id VARCHAR(50),
    receiver_id VARCHAR(50),
    encrypted_message TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Enable Row Level Security (optional, for security)
-- ALTER TABLE server_table ENABLE ROW LEVEL SECURITY;
-- ALTER TABLE person1_table ENABLE ROW LEVEL SECURITY;
-- ALTER TABLE person2_table ENABLE ROW LEVEL SECURITY;

-- Create policies to allow access via API (using anon key)
-- For this prototype, we'll allow all operations
-- In production, implement proper RLS policies

-- Allow all operations for anon users (for prototype only)
-- DROP POLICY IF EXISTS "Allow all for anon" ON server_table;
-- CREATE POLICY "Allow all for anon" ON server_table
--     FOR ALL USING (true) WITH CHECK (true);

-- DROP POLICY IF EXISTS "Allow all for anon" ON person1_table;
-- CREATE POLICY "Allow all for anon" ON person1_table
--     FOR ALL USING (true) WITH CHECK (true);

-- DROP POLICY IF EXISTS "Allow all for anon" ON person2_table;
-- CREATE POLICY "Allow all for anon" ON person2_table
--     FOR ALL USING (true) WITH CHECK (true);

-- Note: For production, implement proper authentication and RLS policies
-- For now, using service key bypasses RLS if enabled

