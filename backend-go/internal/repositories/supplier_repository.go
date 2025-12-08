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

type SupplierRepository interface {
	Create(ctx context.Context, supplier *models.Supplier) error
	GetByID(ctx context.Context, id uuid.UUID) (*models.Supplier, error)
	GetAll(ctx context.Context) ([]models.Supplier, error)
	Update(ctx context.Context, supplier *models.Supplier) error
	Delete(ctx context.Context, id uuid.UUID) error
}

type supplierRepository struct {
	db *database.DB
}

func NewSupplierRepository(db *database.DB) SupplierRepository {
	return &supplierRepository{db: db}
}

func (r *supplierRepository) Create(ctx context.Context, supplier *models.Supplier) error {
	query := `
		INSERT INTO suppliers (id, name, contact_person, email, phone, address, city, state, zip_code, country, created_at, updated_at)
		VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10, $11, $12)
	`
	
	supplier.ID = uuid.New()
	now := time.Now()
	supplier.CreatedAt = now
	supplier.UpdatedAt = now

	_, err := r.db.ExecContext(ctx, query,
		supplier.ID, supplier.Name, supplier.ContactPerson, supplier.Email, supplier.Phone, 
		supplier.Address, supplier.City, supplier.State, supplier.ZipCode, supplier.Country,
		supplier.CreatedAt, supplier.UpdatedAt)
	
	return err
}

func (r *supplierRepository) GetByID(ctx context.Context, id uuid.UUID) (*models.Supplier, error) {
	query := `
		SELECT id, name, contact_person, email, phone, address, city, state, zip_code, country, created_at, updated_at
		FROM suppliers WHERE id = $1
	`
	
	var supplier models.Supplier
	err := r.db.QueryRowContext(ctx, query, id).Scan(
		&supplier.ID, &supplier.Name, &supplier.ContactPerson, &supplier.Email, &supplier.Phone,
		&supplier.Address, &supplier.City, &supplier.State, &supplier.ZipCode, &supplier.Country,
		&supplier.CreatedAt, &supplier.UpdatedAt)
	
	if err != nil {
		if errors.Is(err, sql.ErrNoRows) {
			return nil, errors.New("supplier not found")
		}
		return nil, err
	}
	
	return &supplier, nil
}

func (r *supplierRepository) GetAll(ctx context.Context) ([]models.Supplier, error) {
	query := `
		SELECT id, name, contact_person, email, phone, address, city, state, zip_code, country, created_at, updated_at
		FROM suppliers
		ORDER BY name
	`
	
	rows, err := r.db.QueryContext(ctx, query)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	
	var suppliers []models.Supplier
	for rows.Next() {
		var supplier models.Supplier
		if err := rows.Scan(
			&supplier.ID, &supplier.Name, &supplier.ContactPerson, &supplier.Email, &supplier.Phone,
			&supplier.Address, &supplier.City, &supplier.State, &supplier.ZipCode, &supplier.Country,
			&supplier.CreatedAt, &supplier.UpdatedAt); err != nil {
			return nil, err
		}
		suppliers = append(suppliers, supplier)
	}
	
	return suppliers, rows.Err()
}

func (r *supplierRepository) Update(ctx context.Context, supplier *models.Supplier) error {
	query := `
		UPDATE suppliers
		SET name = $1, contact_person = $2, email = $3, phone = $4, address = $5, 
		city = $6, state = $7, zip_code = $8, country = $9, updated_at = $10
		WHERE id = $11
	`
	
	supplier.UpdatedAt = time.Now()
	
	result, err := r.db.ExecContext(ctx, query,
		supplier.Name, supplier.ContactPerson, supplier.Email, supplier.Phone, supplier.Address,
		supplier.City, supplier.State, supplier.ZipCode, supplier.Country, supplier.UpdatedAt, supplier.ID)
	
	if err != nil {
		return err
	}
	
	rows, err := result.RowsAffected()
	if err != nil {
		return err
	}
	
	if rows == 0 {
		return errors.New("supplier not found")
	}
	
	return nil
}

func (r *supplierRepository) Delete(ctx context.Context, id uuid.UUID) error {
	query := `DELETE FROM suppliers WHERE id = $1`
	
	result, err := r.db.ExecContext(ctx, query, id)
	if err != nil {
		return err
	}
	
	rows, err := result.RowsAffected()
	if err != nil {
		return err
	}
	
	if rows == 0 {
		return errors.New("supplier not found")
	}
	
	return nil
}
