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

type PurchaseOrderRepository interface {
	Create(ctx context.Context, po *models.PurchaseOrder) error
	GetByID(ctx context.Context, id uuid.UUID) (*models.PurchaseOrder, error)
	GetAll(ctx context.Context) ([]models.PurchaseOrder, error)
	Update(ctx context.Context, po *models.PurchaseOrder) error
	Delete(ctx context.Context, id uuid.UUID) error
}

type purchaseOrderRepository struct {
	db *database.DB
}

func NewPurchaseOrderRepository(db *database.DB) PurchaseOrderRepository {
	return &purchaseOrderRepository{db: db}
}

func (r *purchaseOrderRepository) Create(ctx context.Context, po *models.PurchaseOrder) error {
	tx, err := r.db.BeginTx(ctx, nil)
	if err != nil {
		return err
	}
	defer tx.Rollback()

	query := `
		INSERT INTO purchase_orders (id, po_number, supplier_id, location_id, status, order_date, expected_date, notes, created_by, created_at, updated_at, total_amount)
		VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10, $11, $12)
	`
	
	po.ID = uuid.New()
	now := time.Now()
	po.CreatedAt = now
	po.UpdatedAt = now

	_, err = tx.ExecContext(ctx, query,
		po.ID, po.PONumber, po.SupplierID, po.LocationID, po.Status, po.OrderDate, po.ExpectedDate,
		po.Notes, po.CreatedBy, po.CreatedAt, po.UpdatedAt, po.TotalAmount)
	if err != nil {
		return err
	}

	itemQuery := `
		INSERT INTO purchase_order_items (id, purchase_order_id, product_id, quantity_ordered, quantity_received, unit_price, total_price, created_at)
		VALUES ($1, $2, $3, $4, $5, $6, $7, $8)
	`
	
	for _, item := range po.Items {
		_, err = tx.ExecContext(ctx, itemQuery,
			uuid.New(), po.ID, item.ProductID, item.QuantityOrdered, item.QuantityReceived, item.UnitPrice, item.TotalPrice, now)
		if err != nil {
			return err
		}
	}

	return tx.Commit()
}

func (r *purchaseOrderRepository) GetByID(ctx context.Context, id uuid.UUID) (*models.PurchaseOrder, error) {
	query := `
		SELECT po.id, po.po_number, po.supplier_id, po.location_id, po.status, po.order_date, po.expected_date, 
		       po.received_date, po.total_amount, po.notes, po.created_by, po.created_at, po.updated_at,
		       s.name as supplier_name, l.name as location_name
		FROM purchase_orders po
		JOIN suppliers s ON po.supplier_id = s.id
		JOIN locations l ON po.location_id = l.id
		WHERE po.id = $1
	`
	
	var po models.PurchaseOrder
	err := r.db.QueryRowContext(ctx, query, id).Scan(
		&po.ID, &po.PONumber, &po.SupplierID, &po.LocationID, &po.Status, &po.OrderDate, &po.ExpectedDate,
		&po.ReceivedDate, &po.TotalAmount, &po.Notes, &po.CreatedBy, &po.CreatedAt, &po.UpdatedAt,
		&po.SupplierName, &po.LocationName)
	
	if err != nil {
		if errors.Is(err, sql.ErrNoRows) {
			return nil, errors.New("purchase order not found")
		}
		return nil, err
	}
	
	// Get items
	itemsQuery := `
		SELECT poi.id, poi.purchase_order_id, poi.product_id, poi.quantity_ordered, poi.quantity_received, 
		       poi.unit_price, poi.total_price, poi.created_at,
		       p.name as product_name, p.sku as product_sku
		FROM purchase_order_items poi
		JOIN products p ON poi.product_id = p.id
		WHERE poi.purchase_order_id = $1
	`
	
	rows, err := r.db.QueryContext(ctx, itemsQuery, id)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	
	for rows.Next() {
		var item models.PurchaseOrderItem
		if err := rows.Scan(
			&item.ID, &item.PurchaseOrderID, &item.ProductID, &item.QuantityOrdered, &item.QuantityReceived,
			&item.UnitPrice, &item.TotalPrice, &item.CreatedAt, &item.ProductName, &item.ProductSKU); err != nil {
			return nil, err
		}
		po.Items = append(po.Items, item)
	}
	
	return &po, nil
}

func (r *purchaseOrderRepository) GetAll(ctx context.Context) ([]models.PurchaseOrder, error) {
	query := `
		SELECT po.id, po.po_number, po.supplier_id, po.location_id, po.status, po.order_date, po.expected_date, 
		       po.received_date, po.total_amount, po.notes, po.created_by, po.created_at, po.updated_at,
		       s.name as supplier_name, l.name as location_name
		FROM purchase_orders po
		JOIN suppliers s ON po.supplier_id = s.id
		JOIN locations l ON po.location_id = l.id
		ORDER BY po.created_at DESC
	`
	
	rows, err := r.db.QueryContext(ctx, query)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	
	var orders []models.PurchaseOrder
	for rows.Next() {
		var po models.PurchaseOrder
		if err := rows.Scan(
			&po.ID, &po.PONumber, &po.SupplierID, &po.LocationID, &po.Status, &po.OrderDate, &po.ExpectedDate,
			&po.ReceivedDate, &po.TotalAmount, &po.Notes, &po.CreatedBy, &po.CreatedAt, &po.UpdatedAt,
			&po.SupplierName, &po.LocationName); err != nil {
			return nil, err
		}
		orders = append(orders, po)
	}
	
	return orders, rows.Err()
}

func (r *purchaseOrderRepository) Update(ctx context.Context, po *models.PurchaseOrder) error {
	tx, err := r.db.BeginTx(ctx, nil)
	if err != nil {
		return err
	}
	defer tx.Rollback()

	query := `
		UPDATE purchase_orders
		SET status = $1, received_date = $2, updated_at = $3
		WHERE id = $4
	`
	
	po.UpdatedAt = time.Now()
	
	result, err := tx.ExecContext(ctx, query, po.Status, po.ReceivedDate, po.UpdatedAt, po.ID)
	if err != nil {
		return err
	}
	
	rows, err := result.RowsAffected()
	if err != nil {
		return err
	}
	
	if rows == 0 {
		return errors.New("purchase order not found")
	}

	// Update items if needed (e.g., quantity_received)
	itemUpdateQuery := `
		UPDATE purchase_order_items
		SET quantity_received = $1
		WHERE id = $2
	`
	
	for _, item := range po.Items {
		_, err = tx.ExecContext(ctx, itemUpdateQuery, item.QuantityReceived, item.ID)
		if err != nil {
			return err
		}
	}
	
	return tx.Commit()
}

func (r *purchaseOrderRepository) Delete(ctx context.Context, id uuid.UUID) error {
	tx, err := r.db.BeginTx(ctx, nil)
	if err != nil {
		return err
	}
	defer tx.Rollback()

	// Delete items first
	_, err = tx.ExecContext(ctx, `DELETE FROM purchase_order_items WHERE purchase_order_id = $1`, id)
	if err != nil {
		return err
	}

	// Delete order
	result, err := tx.ExecContext(ctx, `DELETE FROM purchase_orders WHERE id = $1`, id)
	if err != nil {
		return err
	}
	
	rows, err := result.RowsAffected()
	if err != nil {
		return err
	}
	
	if rows == 0 {
		return errors.New("purchase order not found")
	}
	
	return tx.Commit()
}
