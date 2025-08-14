package repositories

import (
	"context"
	"database/sql"
	"fmt"
	"strings"
	"time"

	"inventory-system/internal/database"
	"inventory-system/internal/models"

	"github.com/google/uuid"
)

type ProductRepository interface {
	Create(ctx context.Context, product *models.Product) error
	GetByID(ctx context.Context, id uuid.UUID) (*models.Product, error)
	GetBySKU(ctx context.Context, sku string) (*models.Product, error)
	GetAll(ctx context.Context, pagination models.PaginationRequest) ([]models.Product, int64, error)
	Update(ctx context.Context, product *models.Product) error
	Delete(ctx context.Context, id uuid.UUID) error
	Search(ctx context.Context, req models.SearchRequest) ([]models.Product, int64, error)
	GetLowStock(ctx context.Context, pagination models.PaginationRequest) ([]models.LowStockAlert, error)
}

type productRepository struct {
	db *database.DB
}

func NewProductRepository(db *database.DB) ProductRepository {
	return &productRepository{db: db}
}

func (r *productRepository) Create(ctx context.Context, product *models.Product) error {
	query := `
		INSERT INTO products (
			id, sku, name, description, category_id, supplier_id,
			unit_price, cost_price, unit_of_measure, reorder_level,
			reorder_quantity, is_active, barcode, weight, dimensions,
			created_at, updated_at
		) VALUES (
			$1, $2, $3, $4, $5, $6, $7, $8, $9, $10, $11, $12, $13, $14, $15, $16, $17
		)
	`

	product.ID = uuid.New()
	product.CreatedAt = time.Now()
	product.UpdatedAt = time.Now()

	_, err := r.db.ExecContext(ctx, query,
		product.ID, product.SKU, product.Name, product.Description,
		product.CategoryID, product.SupplierID, product.UnitPrice,
		product.CostPrice, product.UnitOfMeasure, product.ReorderLevel,
		product.ReorderQuantity, product.IsActive, product.Barcode,
		product.Weight, product.Dimensions, product.CreatedAt, product.UpdatedAt,
	)

	return err
}

func (r *productRepository) GetByID(ctx context.Context, id uuid.UUID) (*models.Product, error) {
	query := `
		SELECT
			p.id, p.sku, p.name, p.description, p.category_id, p.supplier_id,
			p.unit_price, p.cost_price, p.unit_of_measure, p.reorder_level,
			p.reorder_quantity, p.is_active, p.barcode, p.weight, p.dimensions,
			p.created_at, p.updated_at,
			c.name as category_name,
			s.name as supplier_name
		FROM products p
		LEFT JOIN categories c ON p.category_id = c.id
		LEFT JOIN suppliers s ON p.supplier_id = s.id
		WHERE p.id = $1
	`

	row := r.db.QueryRowContext(ctx, query, id)

	var product models.Product
	err := row.Scan(
		&product.ID, &product.SKU, &product.Name, &product.Description,
		&product.CategoryID, &product.SupplierID, &product.UnitPrice,
		&product.CostPrice, &product.UnitOfMeasure, &product.ReorderLevel,
		&product.ReorderQuantity, &product.IsActive, &product.Barcode,
		&product.Weight, &product.Dimensions, &product.CreatedAt,
		&product.UpdatedAt, &product.CategoryName, &product.SupplierName,
	)

	if err == sql.ErrNoRows {
		return nil, fmt.Errorf("product not found")
	}
	if err != nil {
		return nil, err
	}

	return &product, nil
}

func (r *productRepository) GetBySKU(ctx context.Context, sku string) (*models.Product, error) {
	query := `
		SELECT
			p.id, p.sku, p.name, p.description, p.category_id, p.supplier_id,
			p.unit_price, p.cost_price, p.unit_of_measure, p.reorder_level,
			p.reorder_quantity, p.is_active, p.barcode, p.weight, p.dimensions,
			p.created_at, p.updated_at,
			c.name as category_name,
			s.name as supplier_name
		FROM products p
		LEFT JOIN categories c ON p.category_id = c.id
		LEFT JOIN suppliers s ON p.supplier_id = s.id
		WHERE p.sku = $1
	`

	row := r.db.QueryRowContext(ctx, query, sku)

	var product models.Product
	err := row.Scan(
		&product.ID, &product.SKU, &product.Name, &product.Description,
		&product.CategoryID, &product.SupplierID, &product.UnitPrice,
		&product.CostPrice, &product.UnitOfMeasure, &product.ReorderLevel,
		&product.ReorderQuantity, &product.IsActive, &product.Barcode,
		&product.Weight, &product.Dimensions, &product.CreatedAt,
		&product.UpdatedAt, &product.CategoryName, &product.SupplierName,
	)

	if err == sql.ErrNoRows {
		return nil, fmt.Errorf("product not found")
	}
	if err != nil {
		return nil, err
	}

	return &product, nil
}

func (r *productRepository) GetAll(ctx context.Context, pagination models.PaginationRequest) ([]models.Product, int64, error) {
	// First get the total count
	countQuery := `
		SELECT COUNT(*)
		FROM products p
		WHERE p.is_active = true
	`

	var total int64
	err := r.db.QueryRowContext(ctx, countQuery).Scan(&total)
	if err != nil {
		return nil, 0, err
	}

	// Get paginated results
	query := `
		SELECT
			p.id, p.sku, p.name, p.description, p.category_id, p.supplier_id,
			p.unit_price, p.cost_price, p.unit_of_measure, p.reorder_level,
			p.reorder_quantity, p.is_active, p.barcode, p.weight, p.dimensions,
			p.created_at, p.updated_at,
			c.name as category_name,
			s.name as supplier_name
		FROM products p
		LEFT JOIN categories c ON p.category_id = c.id
		LEFT JOIN suppliers s ON p.supplier_id = s.id
		WHERE p.is_active = true
		ORDER BY p.name
		LIMIT $1 OFFSET $2
	`

	offset := (pagination.Page - 1) * pagination.PageSize
	rows, err := r.db.QueryContext(ctx, query, pagination.PageSize, offset)
	if err != nil {
		return nil, 0, err
	}
	defer rows.Close()

	var products []models.Product
	for rows.Next() {
		var product models.Product
		err := rows.Scan(
			&product.ID, &product.SKU, &product.Name, &product.Description,
			&product.CategoryID, &product.SupplierID, &product.UnitPrice,
			&product.CostPrice, &product.UnitOfMeasure, &product.ReorderLevel,
			&product.ReorderQuantity, &product.IsActive, &product.Barcode,
			&product.Weight, &product.Dimensions, &product.CreatedAt,
			&product.UpdatedAt, &product.CategoryName, &product.SupplierName,
		)
		if err != nil {
			return nil, 0, err
		}
		products = append(products, product)
	}

	return products, total, nil
}

func (r *productRepository) Update(ctx context.Context, product *models.Product) error {
	query := `
		UPDATE products SET
			sku = $2, name = $3, description = $4, category_id = $5,
			supplier_id = $6, unit_price = $7, cost_price = $8,
			unit_of_measure = $9, reorder_level = $10, reorder_quantity = $11,
			is_active = $12, barcode = $13, weight = $14, dimensions = $15,
			updated_at = $16
		WHERE id = $1
	`

	product.UpdatedAt = time.Now()

	result, err := r.db.ExecContext(ctx, query,
		product.ID, product.SKU, product.Name, product.Description,
		product.CategoryID, product.SupplierID, product.UnitPrice,
		product.CostPrice, product.UnitOfMeasure, product.ReorderLevel,
		product.ReorderQuantity, product.IsActive, product.Barcode,
		product.Weight, product.Dimensions, product.UpdatedAt,
	)
	if err != nil {
		return err
	}

	rowsAffected, err := result.RowsAffected()
	if err != nil {
		return err
	}

	if rowsAffected == 0 {
		return fmt.Errorf("product not found")
	}

	return nil
}

func (r *productRepository) Delete(ctx context.Context, id uuid.UUID) error {
	query := `UPDATE products SET is_active = false, updated_at = $2 WHERE id = $1`

	result, err := r.db.ExecContext(ctx, query, id, time.Now())
	if err != nil {
		return err
	}

	rowsAffected, err := result.RowsAffected()
	if err != nil {
		return err
	}

	if rowsAffected == 0 {
		return fmt.Errorf("product not found")
	}

	return nil
}

func (r *productRepository) Search(ctx context.Context, req models.SearchRequest) ([]models.Product, int64, error) {
	var conditions []string
	var args []interface{}
	argIndex := 1

	// Base condition
	conditions = append(conditions, "p.is_active = true")

	// Search query
	if req.Query != "" {
		conditions = append(conditions, fmt.Sprintf("(p.name ILIKE $%d OR p.sku ILIKE $%d OR p.description ILIKE $%d)", argIndex, argIndex, argIndex))
		args = append(args, "%"+req.Query+"%")
		argIndex++
	}

	// Category filter
	if req.Category != "" {
		conditions = append(conditions, fmt.Sprintf("c.name ILIKE $%d", argIndex))
		args = append(args, "%"+req.Category+"%")
		argIndex++
	}

	// Supplier filter
	if req.Supplier != "" {
		conditions = append(conditions, fmt.Sprintf("s.name ILIKE $%d", argIndex))
		args = append(args, "%"+req.Supplier+"%")
		argIndex++
	}

	whereClause := ""
	if len(conditions) > 0 {
		whereClause = "WHERE " + strings.Join(conditions, " AND ")
	}

	// Count query
	countQuery := fmt.Sprintf(`
		SELECT COUNT(*)
		FROM products p
		LEFT JOIN categories c ON p.category_id = c.id
		LEFT JOIN suppliers s ON p.supplier_id = s.id
		%s
	`, whereClause)

	var total int64
	err := r.db.QueryRowContext(ctx, countQuery, args...).Scan(&total)
	if err != nil {
		return nil, 0, err
	}

	// Main query with pagination
	query := fmt.Sprintf(`
		SELECT
			p.id, p.sku, p.name, p.description, p.category_id, p.supplier_id,
			p.unit_price, p.cost_price, p.unit_of_measure, p.reorder_level,
			p.reorder_quantity, p.is_active, p.barcode, p.weight, p.dimensions,
			p.created_at, p.updated_at,
			c.name as category_name,
			s.name as supplier_name
		FROM products p
		LEFT JOIN categories c ON p.category_id = c.id
		LEFT JOIN suppliers s ON p.supplier_id = s.id
		%s
		ORDER BY p.name
		LIMIT $%d OFFSET $%d
	`, whereClause, argIndex, argIndex+1)

	offset := (req.Page - 1) * req.PageSize
	args = append(args, req.PageSize, offset)

	rows, err := r.db.QueryContext(ctx, query, args...)
	if err != nil {
		return nil, 0, err
	}
	defer rows.Close()

	var products []models.Product
	for rows.Next() {
		var product models.Product
		err := rows.Scan(
			&product.ID, &product.SKU, &product.Name, &product.Description,
			&product.CategoryID, &product.SupplierID, &product.UnitPrice,
			&product.CostPrice, &product.UnitOfMeasure, &product.ReorderLevel,
			&product.ReorderQuantity, &product.IsActive, &product.Barcode,
			&product.Weight, &product.Dimensions, &product.CreatedAt,
			&product.UpdatedAt, &product.CategoryName, &product.SupplierName,
		)
		if err != nil {
			return nil, 0, err
		}
		products = append(products, product)
	}

	return products, total, nil
}

func (r *productRepository) GetLowStock(ctx context.Context, pagination models.PaginationRequest) ([]models.LowStockAlert, error) {
	query := `
		SELECT
			product_id, sku, product_name, category_name,
			location_name, quantity_available, reorder_level,
			supplier_name, supplier_email
		FROM low_stock_alert
		ORDER BY quantity_available ASC, product_name
		LIMIT $1 OFFSET $2
	`

	offset := (pagination.Page - 1) * pagination.PageSize
	rows, err := r.db.QueryContext(ctx, query, pagination.PageSize, offset)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var alerts []models.LowStockAlert
	for rows.Next() {
		var alert models.LowStockAlert
		err := rows.Scan(
			&alert.ProductID, &alert.SKU, &alert.ProductName,
			&alert.CategoryName, &alert.LocationName, &alert.QuantityAvailable,
			&alert.ReorderLevel, &alert.SupplierName, &alert.SupplierEmail,
		)
		if err != nil {
			return nil, err
		}
		alerts = append(alerts, alert)
	}

	return alerts, nil
}
