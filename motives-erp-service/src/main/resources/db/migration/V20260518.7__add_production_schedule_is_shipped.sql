ALTER TABLE production_schedule DROP COLUMN delivery_progress;
ALTER TABLE production_schedule ADD COLUMN is_shipped BOOLEAN NOT NULL DEFAULT FALSE;