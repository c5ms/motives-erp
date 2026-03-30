ALTER TABLE material_ledger
ADD COLUMN invoice_nos JSON,
ADD COLUMN invoiced_amount DECIMAL(18,4) DEFAULT 0,
ADD COLUMN invoice_status VARCHAR(20) DEFAULT 'NONE';