-- Fix database schema mismatch for products table
-- The database has an extra 'category' column that conflicts with the JPA mapping

-- Option 1: Drop the 'category' column (RECOMMENDED)
ALTER TABLE products DROP COLUMN category;

-- If Option 1 doesn't work, try Option 2: Make it nullable
-- ALTER TABLE products MODIFY COLUMN category VARCHAR(255);
