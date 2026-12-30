-- Change the sample password before running this file in MySQL Workbench.
CREATE USER IF NOT EXISTS 'nexora_local'@'localhost' IDENTIFIED BY 'replace-with-your-local-password';
GRANT ALL PRIVILEGES ON ecommerce_product_db.* TO 'nexora_local'@'localhost';
GRANT ALL PRIVILEGES ON ecommerce_auth_db.* TO 'nexora_local'@'localhost';
GRANT ALL PRIVILEGES ON ecommerce_cart_db.* TO 'nexora_local'@'localhost';
GRANT ALL PRIVILEGES ON ecommerce_inventory_db.* TO 'nexora_local'@'localhost';
GRANT ALL PRIVILEGES ON ecommerce_order_db.* TO 'nexora_local'@'localhost';
GRANT ALL PRIVILEGES ON ecommerce_payment_db.* TO 'nexora_local'@'localhost';
FLUSH PRIVILEGES;
