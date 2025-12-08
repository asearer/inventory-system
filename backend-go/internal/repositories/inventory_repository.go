package repositories

import (
	"context"
	"database/sql"
	"errors"
	"time"

	"inventory-system/internal/database"
	"inventory-system/internal/models"

	"github.com/google/uuid"
)

type InventoryRepository interface {
	GetByProductAndLocation(ctx context.Context, productID, locationID uuid.UUID) (*models.Inventory, error)
	Update(ctx context.Context, inventory *models.Inventory) error
	Create(ctx context.Context, inventory *models.Inventory) error
	GetLowStockAlerts(ctx context.Context, page, pageSize int) ([]models.LowStockAlert, error)
	GetInventorySummary(ctx context.Context) ([]models.InventorySummary, error)
}

type inventoryRepository struct {
	db *database.DB
}

func NewInventoryRepository(db *database.DB) InventoryRepository {
	return &inventoryRepository{db: db}
}

func (r *inventoryRepository) GetByProductAndLocation(ctx context.Context, productID, locationID uuid.UUID) (*models.Inventory, error) {
	query := `
		SELECT id, product_id, location_id, quantity_on_hand, quantity_reserved, quantity_available, last_counted_at, created_at, updated_at
		FROM inventory
		WHERE product_id = $1 AND location_id = $2
	`
	
	var inv models.Inventory
	err := r.db.QueryRowContext(ctx, query, productID, locationID).Scan(
		&inv.ID, &inv.ProductID, &inv.LocationID, &inv.QuantityOnHand, &inv.QuantityReserved,
		&inv.QuantityAvailable, &inv.LastCountedAt, &inv.CreatedAt, &inv.UpdatedAt)
	
	if err != nil {
		if errors.Is(err, sql.ErrNoRows) {
			return nil, errors.New("inventory record not found")
		}
		return nil, err
	}
	
	return &inv, nil
}

func (r *inventoryRepository) Update(ctx context.Context, inventory *models.Inventory) error {
	query := `
		UPDATE inventory
		SET quantity_on_hand = $1, quantity_reserved = $2, quantity_available = $3, last_counted_at = $4, updated_at = $5
		WHERE id = $6
	`
	
	inventory.UpdatedAt = time.Now()
	
	result, err := r.db.ExecContext(ctx, query,
		inventory.QuantityOnHand, inventory.QuantityReserved, inventory.QuantityAvailable,
		inventory.LastCountedAt, inventory.UpdatedAt, inventory.ID)
	
	if err != nil {
		return err
	}
	
	rows, err := result.RowsAffected()
	if err != nil {
		return err
	}
	
	if rows == 0 {
		return errors.New("inventory record not found")
	}
	
	return nil
}

func (r *inventoryRepository) Create(ctx context.Context, inventory *models.Inventory) error {
	query := `
		INSERT INTO inventory (id, product_id, location_id, quantity_on_hand, quantity_reserved, quantity_available, last_counted_at, created_at, updated_at)
		VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9)
	`
	
	inventory.ID = uuid.New()
	now := time.Now()
	inventory.CreatedAt = now
	inventory.UpdatedAt = now

	_, err := r.db.ExecContext(ctx, query,
		inventory.ID, inventory.ProductID, inventory.LocationID, inventory.QuantityOnHand,
		inventory.QuantityReserved, inventory.QuantityAvailable, inventory.LastCountedAt,
		inventory.CreatedAt, inventory.UpdatedAt)
	
	return err
}

func (r *inventoryRepository) GetLowStockAlerts(ctx context.Context, page, pageSize int) ([]models.LowStockAlert, error) {
	offset := (page - 1) * pageSize
	query := `
		SELECT 
			p.id as product_id, p.sku, p.name as product_name, c.name as category_name, 
			l.name as location_name, i.quantity_available, p.reorder_level,
			s.name as supplier_name, s.email as supplier_email
		FROM inventory i
		JOIN products p ON i.product_id = p.id
		JOIN locations l ON i.location_id = l.id
		LEFT JOIN categories c ON p.category_id = c.id
		LEFT JOIN suppliers s ON p.supplier_id = s.id
		WHERE i.quantity_available <= p.reorder_level
		ORDER BY i.quantity_available ASC
		LIMIT $1 OFFSET $2
	`
	
	rows, err := r.db.QueryContext(ctx, query, pageSize, offset)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	
	var alerts []models.LowStockAlert
	for rows.Next() {
		var alert models.LowStockAlert
		if err := rows.Scan(
			&alert.ProductID, &alert.SKU, &alert.ProductName, &alert.CategoryName,
			&alert.LocationName, &alert.QuantityAvailable, &alert.ReorderLevel,
			&alert.SupplierName, &alert.SupplierEmail); err != nil {
			return nil, err
		}
		alerts = append(alerts, alert)
	}
	
	return alerts, rows.Err()
}

func (r *inventoryRepository) GetInventorySummary(ctx context.Context) ([]models.InventorySummary, error) {
	query := `
		SELECT 
			p.id, p.sku, p.name, p.unit_price, p.cost_price, 
			c.name as category, s.name as supplier,
			COALESCE(SUM(i.quantity_on_hand), 0) as total_on_hand,
			COALESCE(SUM(i.quantity_reserved), 0) as total_reserved,
			COALESCE(SUM(i.quantity_available), 0) as total_available,
			COALESCE(SUM(i.quantity_on_hand * p.cost_price), 0) as total_value
		FROM products p
		LEFT JOIN inventory i ON p.id = i.product_id
		LEFT JOIN categories c ON p.category_id = c.id
		LEFT JOIN suppliers s ON p.supplier_id = s.id
		GROUP BY p.id, c.name, s.name
	`
	
	rows, err := r.db.QueryContext(ctx, query)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	
	var summaries []models.InventorySummary
	for rows.Next() {
		var s models.InventorySummary
		if err := rows.Scan(
			&s.ProductID, &s.SKU, &s.ProductName, &s.UnitPrice, &s.CostPrice,
			&s.CategoryName, &s.SupplierName, &s.TotalQuantityOnHand,
			&s.TotalQuantityReserved, &s.TotalQuantityAvailable, &s.TotalInventoryValue); err != nil {
			return nil, err
		}
		summaries = append(summaries, s)
	}
	
	return summaries, rows.Err()
}
