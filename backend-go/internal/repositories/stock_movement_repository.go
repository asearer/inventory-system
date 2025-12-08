package repositories

import (
	"context"
	"time"

	"inventory-system/internal/database"
	"inventory-system/internal/models"

	"github.com/google/uuid"
)

type StockMovementRepository interface {
	Create(ctx context.Context, movement *models.StockMovement) error
	GetByProduct(ctx context.Context, productID uuid.UUID) ([]models.StockMovement, error)
	GetAll(ctx context.Context) ([]models.StockMovement, error)
}

type stockMovementRepository struct {
	db *database.DB
}

func NewStockMovementRepository(db *database.DB) StockMovementRepository {
	return &stockMovementRepository{db: db}
}

func (r *stockMovementRepository) Create(ctx context.Context, movement *models.StockMovement) error {
	query := `
		INSERT INTO stock_movements (id, product_id, location_id, movement_type, quantity, reference_number, notes, created_by, created_at)
		VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9)
	`
	
	movement.ID = uuid.New()
	movement.CreatedAt = time.Now()

	_, err := r.db.ExecContext(ctx, query,
		movement.ID, movement.ProductID, movement.LocationID, movement.MovementType,
		movement.Quantity, movement.ReferenceNumber, movement.Notes, movement.CreatedBy, movement.CreatedAt)
	
	return err
}

func (r *stockMovementRepository) GetByProduct(ctx context.Context, productID uuid.UUID) ([]models.StockMovement, error) {
	query := `
		SELECT sm.id, sm.product_id, sm.location_id, sm.movement_type, sm.quantity, sm.reference_number, sm.notes, sm.created_by, sm.created_at,
		       p.name as product_name, p.sku as product_sku, l.name as location_name
		FROM stock_movements sm
		JOIN products p ON sm.product_id = p.id
		JOIN locations l ON sm.location_id = l.id
		WHERE sm.product_id = $1
		ORDER BY sm.created_at DESC
	`
	
	rows, err := r.db.QueryContext(ctx, query, productID)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	
	var movements []models.StockMovement
	for rows.Next() {
		var sm models.StockMovement
		if err := rows.Scan(
			&sm.ID, &sm.ProductID, &sm.LocationID, &sm.MovementType, &sm.Quantity, &sm.ReferenceNumber,
			&sm.Notes, &sm.CreatedBy, &sm.CreatedAt, &sm.ProductName, &sm.ProductSKU, &sm.LocationName); err != nil {
			return nil, err
		}
		movements = append(movements, sm)
	}
	
	return movements, rows.Err()
}

func (r *stockMovementRepository) GetAll(ctx context.Context) ([]models.StockMovement, error) {
	query := `
		SELECT sm.id, sm.product_id, sm.location_id, sm.movement_type, sm.quantity, sm.reference_number, sm.notes, sm.created_by, sm.created_at,
		       p.name as product_name, p.sku as product_sku, l.name as location_name
		FROM stock_movements sm
		JOIN products p ON sm.product_id = p.id
		JOIN locations l ON sm.location_id = l.id
		ORDER BY sm.created_at DESC
		LIMIT 1000
	`
	
	rows, err := r.db.QueryContext(ctx, query)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	
	var movements []models.StockMovement
	for rows.Next() {
		var sm models.StockMovement
		if err := rows.Scan(
			&sm.ID, &sm.ProductID, &sm.LocationID, &sm.MovementType, &sm.Quantity, &sm.ReferenceNumber,
			&sm.Notes, &sm.CreatedBy, &sm.CreatedAt, &sm.ProductName, &sm.ProductSKU, &sm.LocationName); err != nil {
			return nil, err
		}
		movements = append(movements, sm)
	}
	
	return movements, rows.Err()
}
