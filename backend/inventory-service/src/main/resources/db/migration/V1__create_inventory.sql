CREATE TABLE inventory_stock (
    product_id BIGINT NOT NULL,
    available_quantity INT NOT NULL,
    reserved_quantity INT NOT NULL DEFAULT 0,
    sold_quantity INT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (product_id),
    CONSTRAINT chk_inventory_available CHECK (available_quantity >= 0),
    CONSTRAINT chk_inventory_reserved CHECK (reserved_quantity >= 0),
    CONSTRAINT chk_inventory_sold CHECK (sold_quantity >= 0)
);

CREATE TABLE inventory_reservations (
    reservation_id VARCHAR(36) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    expires_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (reservation_id),
    CONSTRAINT chk_reservation_status CHECK (status IN ('RESERVED', 'RELEASED', 'COMMITTED')),
    INDEX idx_reservation_expiry (status, expires_at),
    INDEX idx_reservation_user (user_id)
);

CREATE TABLE inventory_reservation_lines (
    reservation_id VARCHAR(36) NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    PRIMARY KEY (reservation_id, product_id),
    CONSTRAINT fk_reservation_line_reservation FOREIGN KEY (reservation_id) REFERENCES inventory_reservations(reservation_id),
    CONSTRAINT chk_reservation_line_quantity CHECK (quantity > 0),
    INDEX idx_reservation_lines_product (product_id)
);

INSERT INTO inventory_stock (product_id, available_quantity) VALUES
(1, 18), (2, 26), (3, 35), (4, 14), (5, 21), (6, 12), (7, 48), (8, 17);
