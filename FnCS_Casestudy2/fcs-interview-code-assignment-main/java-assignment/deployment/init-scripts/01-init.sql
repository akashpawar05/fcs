-- Initialize warehouse_management database
-- This script runs automatically when the database container starts

-- Create extensions if needed
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Log initialization
DO $$
BEGIN
    RAISE NOTICE 'Warehouse Management Database initialized successfully';
END $$;
