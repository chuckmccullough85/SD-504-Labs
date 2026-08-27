-- The four-product catalog every lesson works against.
--
-- Kept deliberately tiny. A student can hold four products in their head, spot a
-- wrong price in a JSON response without scrolling, and diff a CSV export by eye.
-- SD-1003 is out of stock on purpose: it is the row that makes the 409 in Lesson 10
-- reachable without editing any data.

INSERT INTO product (sku, name, description, price, in_stock) VALUES
  ('SD-1001', 'Mechanical Keyboard',      'Tenkeyless mechanical keyboard, tactile switches',  89.99,  TRUE),
  ('SD-1002', '27-inch Monitor',          '27-inch 1440p IPS display',                        249.00, TRUE),
  ('SD-1003', 'USB-C Dock',               'Nine-port USB-C docking station',                  129.50, FALSE),
  ('SD-1004', 'Noise-Cancelling Headset', 'Over-ear headset with active noise cancelling',    199.99, TRUE);
