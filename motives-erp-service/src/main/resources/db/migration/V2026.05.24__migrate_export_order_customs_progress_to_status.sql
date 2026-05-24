UPDATE export_order SET status = 'DRAFT' WHERE customs_progress IN ('NA', 'NONE', 'PENDING');
UPDATE export_order SET status = 'SUBMITTED' WHERE customs_progress = 'ONGOING';
UPDATE export_order SET status = 'COMPLETED' WHERE customs_progress = 'COMPLETED';

ALTER TABLE export_order DROP COLUMN customs_progress;
