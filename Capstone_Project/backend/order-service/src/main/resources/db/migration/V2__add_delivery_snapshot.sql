ALTER TABLE orders
    ADD COLUMN delivery_fee DECIMAL(12,2) NOT NULL DEFAULT 0.00 AFTER total,
    ADD COLUMN address_label VARCHAR(40) NULL,
    ADD COLUMN recipient_name VARCHAR(100) NULL,
    ADD COLUMN recipient_phone VARCHAR(30) NULL,
    ADD COLUMN address_line1 VARCHAR(160) NULL,
    ADD COLUMN address_line2 VARCHAR(160) NULL,
    ADD COLUMN address_city VARCHAR(100) NULL,
    ADD COLUMN address_region VARCHAR(100) NULL,
    ADD COLUMN address_postal_code VARCHAR(20) NULL,
    ADD COLUMN address_country VARCHAR(80) NULL;
