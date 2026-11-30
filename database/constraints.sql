
-- ============================================
-- LibTrack PostgreSQL database constraints
-- ============================================

-- Instructions:
-- 1. Create the libtrack_db PostgreSQL database.
-- 2. Start the Spring Boot backend to create tables.
-- 3. Run this file against libtrack_db.
-- 4. These commands can safely be executed again
--    when the expected indexes already exist.

BEGIN;

-- Prevent category names that differ only by case.
CREATE UNIQUE INDEX IF NOT EXISTS categories_name_ci_unique
ON public.categories (LOWER(name));

-- Allow only one active loan per physical book copy.
CREATE UNIQUE INDEX IF NOT EXISTS loans_one_active_copy
ON public.loans (book_copy_id)
WHERE status = 'BORROWED';

COMMIT;
