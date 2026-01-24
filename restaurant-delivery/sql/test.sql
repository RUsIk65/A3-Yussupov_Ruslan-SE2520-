INSERT INTO customers (name, phone, address)
VALUES
  ('Ariana', '+77010000001', 'Almaty, Abay ave 10'),
  ('Ruslan', '+77010000002', 'Astana, Turan ave 25');

INSERT INTO menu_items (name, price, is_available)
VALUES
  ('Margherita Pizza', 2500.00, TRUE),
  ('Pepperoni Pizza', 2900.00, TRUE),
  ('Caesar Salad', 1800.00, TRUE),
  ('Cola 0.5L', 500.00, TRUE);

INSERT INTO orders (customer_id, status, notes)
VALUES (2, 'CREATED', 'No onions, please');

INSERT INTO order_items (order_id, menu_item_id, qty, unit_price)
VALUES
  (1, 2, 1, 2900.00),
  (1, 4, 2, 500.00);
