-- Inventory Management System Database Schema
-- PostgreSQL Database Initialization Script

-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Categories table
CREATE TABLE categories (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Suppliers table
CREATE TABLE suppliers (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(200) NOT NULL,
    contact_person VARCHAR(100),
    email VARCHAR(150),
    phone VARCHAR(20),
    address TEXT,
    city VARCHAR(100),
    state VARCHAR(100),
    zip_code VARCHAR(20),
    country VARCHAR(100) DEFAULT 'USA',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Locations table (warehouses, stores, etc.)
CREATE TABLE locations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(200) NOT NULL,
    address TEXT,
    city VARCHAR(100),
    state VARCHAR(100),
    zip_code VARCHAR(20),
    type VARCHAR(50) DEFAULT 'warehouse', -- warehouse, store, distribution_center
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Products table
CREATE TABLE products (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    sku VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    category_id UUID REFERENCES categories(id) ON DELETE SET NULL,
    supplier_id UUID REFERENCES suppliers(id) ON DELETE SET NULL,
    unit_price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    cost_price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    unit_of_measure VARCHAR(20) DEFAULT 'each', -- each, kg, lb, liter, etc.
    reorder_level INTEGER DEFAULT 10,
    reorder_quantity INTEGER DEFAULT 50,
    is_active BOOLEAN DEFAULT true,
    barcode VARCHAR(100),
    weight DECIMAL(8,3), -- in kg
    dimensions VARCHAR(50), -- LxWxH format
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Inventory table (stock levels at different locations)
CREATE TABLE inventory (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    location_id UUID NOT NULL REFERENCES locations(id) ON DELETE CASCADE,
    quantity_on_hand INTEGER NOT NULL DEFAULT 0,
    quantity_reserved INTEGER NOT NULL DEFAULT 0,
    quantity_available INTEGER GENERATED ALWAYS AS (quantity_on_hand - quantity_reserved) STORED,
    last_counted_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(product_id, location_id)
);

-- Stock movements table (for audit trail)
CREATE TABLE stock_movements (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    location_id UUID NOT NULL REFERENCES locations(id) ON DELETE CASCADE,
    movement_type VARCHAR(50) NOT NULL, -- in, out, transfer, adjustment, return
    quantity INTEGER NOT NULL,
    reference_number VARCHAR(100),
    notes TEXT,
    created_by VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Purchase orders table
CREATE TABLE purchase_orders (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    po_number VARCHAR(100) NOT NULL UNIQUE,
    supplier_id UUID NOT NULL REFERENCES suppliers(id),
    location_id UUID NOT NULL REFERENCES locations(id),
    status VARCHAR(50) DEFAULT 'pending', -- pending, approved, ordered, received, cancelled
    order_date DATE NOT NULL DEFAULT CURRENT_DATE,
    expected_date DATE,
    received_date DATE,
    total_amount DECIMAL(12,2) DEFAULT 0.00,
    notes TEXT,
    created_by VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Purchase order items table
CREATE TABLE purchase_order_items (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    purchase_order_id UUID NOT NULL REFERENCES purchase_orders(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES products(id),
    quantity_ordered INTEGER NOT NULL,
    quantity_received INTEGER DEFAULT 0,
    unit_price DECIMAL(10,2) NOT NULL,
    total_price DECIMAL(12,2) GENERATED ALWAYS AS (quantity_ordered * unit_price) STORED,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Users table (for authentication and audit)
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    role VARCHAR(50) DEFAULT 'user', -- admin, manager, user, readonly
    is_active BOOLEAN DEFAULT true,
    last_login TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better performance
CREATE INDEX idx_products_sku ON products(sku);
CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_products_supplier ON products(supplier_id);
CREATE INDEX idx_products_active ON products(is_active);
CREATE INDEX idx_inventory_product ON inventory(product_id);
CREATE INDEX idx_inventory_location ON inventory(location_id);
CREATE INDEX idx_inventory_quantity ON inventory(quantity_available);
CREATE INDEX idx_stock_movements_product ON stock_movements(product_id);
CREATE INDEX idx_stock_movements_location ON stock_movements(location_id);
CREATE INDEX idx_stock_movements_type ON stock_movements(movement_type);
CREATE INDEX idx_stock_movements_date ON stock_movements(created_at);
CREATE INDEX idx_po_supplier ON purchase_orders(supplier_id);
CREATE INDEX idx_po_status ON purchase_orders(status);
CREATE INDEX idx_po_date ON purchase_orders(order_date);

-- Create functions for updating timestamps
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Create triggers for auto-updating timestamps
CREATE TRIGGER update_categories_updated_at BEFORE UPDATE ON categories
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_suppliers_updated_at BEFORE UPDATE ON suppliers
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_locations_updated_at BEFORE UPDATE ON locations
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_products_updated_at BEFORE UPDATE ON products
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_inventory_updated_at BEFORE UPDATE ON inventory
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_purchase_orders_updated_at BEFORE UPDATE ON purchase_orders
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Function to automatically create stock movement records
CREATE OR REPLACE FUNCTION log_stock_movement()
RETURNS TRIGGER AS $$
BEGIN
    -- Only log if quantity_on_hand changed
    IF (TG_OP = 'UPDATE' AND OLD.quantity_on_hand != NEW.quantity_on_hand) THEN
        INSERT INTO stock_movements (
            product_id,
            location_id,
            movement_type,
            quantity,
            notes
        ) VALUES (
            NEW.product_id,
            NEW.location_id,
            CASE
                WHEN NEW.quantity_on_hand > OLD.quantity_on_hand THEN 'adjustment_in'
                ELSE 'adjustment_out'
            END,
            NEW.quantity_on_hand - OLD.quantity_on_hand,
            'Automatic adjustment from inventory update'
        );
    END IF;

    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER log_inventory_changes AFTER UPDATE ON inventory
    FOR EACH ROW EXECUTE FUNCTION log_stock_movement();

-- View for low stock alerts
CREATE VIEW low_stock_alert AS
SELECT
    p.id as product_id,
    p.sku,
    p.name as product_name,
    c.name as category_name,
    l.name as location_name,
    i.quantity_available,
    p.reorder_level,
    s.name as supplier_name,
    s.email as supplier_email
FROM products p
JOIN inventory i ON p.id = i.product_id
JOIN locations l ON i.location_id = l.id
LEFT JOIN categories c ON p.category_id = c.id
LEFT JOIN suppliers s ON p.supplier_id = s.id
WHERE i.quantity_available <= p.reorder_level
    AND p.is_active = true
    AND l.is_active = true;

-- View for inventory summary
CREATE VIEW inventory_summary AS
SELECT
    p.id as product_id,
    p.sku,
    p.name as product_name,
    p.unit_price,
    p.cost_price,
    c.name as category_name,
    s.name as supplier_name,
    SUM(i.quantity_on_hand) as total_quantity_on_hand,
    SUM(i.quantity_reserved) as total_quantity_reserved,
    SUM(i.quantity_available) as total_quantity_available,
    SUM(i.quantity_on_hand * p.cost_price) as total_inventory_value
FROM products p
LEFT JOIN inventory i ON p.id = i.product_id
LEFT JOIN categories c ON p.category_id = c.id
LEFT JOIN suppliers s ON p.supplier_id = s.id
LEFT JOIN locations l ON i.location_id = l.id
WHERE p.is_active = true AND (l.is_active = true OR l.id IS NULL)
GROUP BY p.id, p.sku, p.name, p.unit_price, p.cost_price, c.name, s.name
ORDER BY p.name;

-- Insert sample data
INSERT INTO categories (name, description) VALUES
('Electronics', 'Electronic devices and components'),
('Clothing', 'Apparel and fashion items'),
('Books', 'Books and publications'),
('Home & Garden', 'Home improvement and gardening supplies'),
('Sports', 'Sports and outdoor equipment');

INSERT INTO locations (name, address, city, state, type) VALUES
('Main Warehouse', '123 Industrial Blvd', 'City Name', 'State', 'warehouse'),
('Store Front', '456 Main Street', 'City Name', 'State', 'store'),
('Distribution Center', '789 Commerce Dr', 'Another City', 'State', 'distribution_center');

INSERT INTO suppliers (name, contact_person, email, phone, address) VALUES
('TechCorp Industries', 'John Smith', 'john@techcorp.com', '555-0101', '100 Tech Avenue'),
('Fashion Forward LLC', 'Jane Doe', 'jane@fashionforward.com', '555-0102', '200 Style Street'),
('Book Distributors Inc', 'Mike Johnson', 'mike@bookdist.com', '555-0103', '300 Reading Road');

-- Insert default admin user (password: admin123 - should be changed in production)
INSERT INTO users (username, email, password_hash, first_name, last_name, role) VALUES
('admin', 'admin@inventory.com', '$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6uk/S7P.SK', 'System', 'Administrator', 'admin');

-- Sample products
INSERT INTO products (sku, name, description, category_id, supplier_id, unit_price, cost_price, reorder_level, reorder_quantity)
SELECT
    'SKU-001',
    'Wireless Bluetooth Headphones',
    'Premium quality wireless headphones with noise cancellation',
    c.id,
    s.id,
    99.99,
    45.00,
    20,
    50
FROM categories c, suppliers s
WHERE c.name = 'Electronics' AND s.name = 'TechCorp Industries';

INSERT INTO products (sku, name, description, category_id, supplier_id, unit_price, cost_price, reorder_level, reorder_quantity)
SELECT
    'SKU-002',
    'Cotton T-Shirt',
    'Comfortable cotton t-shirt in various colors',
    c.id,
    s.id,
    19.99,
    8.50,
    50,
    100
FROM categories c, suppliers s
WHERE c.name = 'Clothing' AND s.name = 'Fashion Forward LLC';

-- Sample inventory records
INSERT INTO inventory (product_id, location_id, quantity_on_hand)
SELECT p.id, l.id, 100
FROM products p, locations l
WHERE p.sku = 'SKU-001' AND l.name = 'Main Warehouse';

INSERT INTO inventory (product_id, location_id, quantity_on_hand)
SELECT p.id, l.id, 75
FROM products p, locations l
WHERE p.sku = 'SKU-002' AND l.name = 'Main Warehouse';
