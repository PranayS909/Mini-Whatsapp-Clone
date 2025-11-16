-- Supabase Cleanup Function
-- Run this in Supabase SQL Editor to create a function that clears all tables
-- This allows clearing tables via RPC call

CREATE OR REPLACE FUNCTION clear_all_tables()
RETURNS void
LANGUAGE plpgsql
SECURITY DEFINER
AS $$
BEGIN
    TRUNCATE TABLE server_table CASCADE;
    TRUNCATE TABLE person1_table CASCADE;
    TRUNCATE TABLE person2_table CASCADE;
END;
$$;

-- Grant execute permission to anon role
GRANT EXECUTE ON FUNCTION clear_all_tables() TO anon;
GRANT EXECUTE ON FUNCTION clear_all_tables() TO authenticated;

