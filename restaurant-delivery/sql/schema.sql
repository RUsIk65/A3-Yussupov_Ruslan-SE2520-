CREATE TABLE customers (
  id          SERIAL PRIMARY KEY,
  name        VARCHAR(120) NOT NULL CHECK (length(trim(name)) > 0),
  phone       VARCHAR(30)  NOT NULL UNIQUE,
  address     VARCHAR(255),
  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE menu_items (
  id           SERIAL PRIMARY KEY,
  name         VARCHAR(150) NOT NULL UNIQUE CHECK (length(trim(name)) > 0),
  price        NUMERIC(10,2) NOT NULL CHECK (price > 0),
  is_available BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE orders (
  id           SERIAL PRIMARY KEY,
  customer_id  INT NOT NULL REFERENCES customers(id) ON DELETE RESTRICT,
  status       VARCHAR(20) NOT NULL DEFAULT 'CREATED'
               CHECK (status IN ('CREATED','PAID','COOKING','DELIVERING','DONE','CANCELLED')),
  created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  notes        VARCHAR(500)
);

CREATE TABLE order_items (
  id            SERIAL PRIMARY KEY,
  order_id      INT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
  menu_item_id  INT NOT NULL REFERENCES menu_items(id) ON DELETE RESTRICT,
  qty           INT NOT NULL CHECK (qty > 0),
  unit_price    NUMERIC(10,2) NOT NULL CHECK (unit_price > 0),
  UNIQUE(order_id, menu_item_id)
);

CREATE INDEX idx_orders_customer_id ON orders(customer_id);
CREATE INDEX idx_order_items_order_id ON order_items(order_id);
CREATE INDEX idx_order_items_menu_item_id ON order_items(menu_item_id);
