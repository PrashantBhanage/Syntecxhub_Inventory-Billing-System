CREATE DATABASE IF NOT EXISTS Syntecxhub_Inventory_Billing_System;
USE Syntecxhub_Inventory_Billing_System;

CREATE TABLE IF NOT EXISTS categories (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL UNIQUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  category_id INT NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  stock INT NOT NULL DEFAULT 0,
  unit VARCHAR(30) NOT NULL DEFAULT 'pcs',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE IF NOT EXISTS bills (
  id INT AUTO_INCREMENT PRIMARY KEY,
  customer_name VARCHAR(150) NOT NULL,
  customer_phone VARCHAR(20),
  subtotal DECIMAL(10,2) NOT NULL,
  tax_percent DECIMAL(5,2) NOT NULL DEFAULT 18.00,
  tax_amount DECIMAL(10,2) NOT NULL,
  discount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  total DECIMAL(10,2) NOT NULL,
  payment_mode VARCHAR(30) NOT NULL DEFAULT 'Cash',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS bill_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  bill_id INT NOT NULL,
  item_id INT NOT NULL,
  item_name VARCHAR(150) NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  quantity INT NOT NULL,
  total DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (bill_id) REFERENCES bills(id),
  FOREIGN KEY (item_id) REFERENCES items(id)
);

INSERT INTO categories (name) VALUES
  ('Electronics'),
  ('Stationery'),
  ('Grocery'),
  ('Clothing'),
  ('Hardware')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO items (name, category_id, price, stock, unit) VALUES
  ('USB-C Cable 2m',       1, 299.00,  45, 'pcs'),
  ('Wireless Mouse',       1, 799.00,  30, 'pcs'),
  ('HDMI Cable 1.5m',      1, 349.00,  20, 'pcs'),
  ('Bluetooth Speaker',    1, 1499.00, 15, 'pcs'),
  ('Power Bank 10000mAh',  1, 1199.00, 25, 'pcs'),
  ('Ball Pen (Pack of 10)',2, 49.00,  100, 'pack'),
  ('A4 Notebook 200pg',    2, 89.00,   80, 'pcs'),
  ('Sticky Notes Pack',    2, 65.00,   60, 'pack'),
  ('Highlighter Set',      2, 110.00,  55, 'set'),
  ('Stapler',              2, 145.00,  35, 'pcs'),
  ('Basmati Rice 5kg',     3, 375.00,  90, 'bag'),
  ('Toor Dal 1kg',         3, 129.00, 120, 'kg'),
  ('Sunflower Oil 1L',     3, 175.00,  70, 'bottle'),
  ('Whole Wheat Flour 5kg',3, 245.00,  50, 'bag'),
  ('Sugar 1kg',            3, 48.00,  150, 'kg'),
  ('Cotton T-Shirt M',     4, 349.00,  40, 'pcs'),
  ('Jeans 32W',            4, 899.00,  20, 'pcs'),
  ('Formal Shirt',         4, 649.00,  30, 'pcs'),
  ('Sports Socks 3-Pack',  4, 199.00,  60, 'pack'),
  ('Hammer 500g',          5, 229.00,  25, 'pcs'),
  ('Screwdriver Set 12pc', 5, 399.00,  20, 'set'),
  ('Measuring Tape 5m',    5, 179.00,  35, 'pcs'),
  ('Wire Cutter',          5, 259.00,  18, 'pcs');
