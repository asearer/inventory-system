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

type LocationRepository interface {
	Create(ctx context.Context, location *models.Location) error
	GetByID(ctx context.Context, id uuid.UUID) (*models.Location, error)
	GetAll(ctx context.Context) ([]models.Location, error)
	Update(ctx context.Context, location *models.Location) error
	Delete(ctx context.Context, id uuid.UUID) error
}

type locationRepository struct {
	db *database.DB
}

func NewLocationRepository(db *database.DB) LocationRepository {
	return &locationRepository{db: db}
}

func (r *locationRepository) Create(ctx context.Context, location *models.Location) error {
	query := `
		INSERT INTO locations (id, name, address, city, state, zip_code, type, is_active, created_at, updated_at)
		VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10)
	`
	
	location.ID = uuid.New()
	now := time.Now()
	location.CreatedAt = now
	location.UpdatedAt = now

	_, err := r.db.ExecContext(ctx, query,
		location.ID, location.Name, location.Address, location.City, location.State, location.ZipCode,
		location.Type, location.IsActive, location.CreatedAt, location.UpdatedAt)
	
	return err
}

func (r *locationRepository) GetByID(ctx context.Context, id uuid.UUID) (*models.Location, error) {
	query := `
		SELECT id, name, address, city, state, zip_code, type, is_active, created_at, updated_at
		FROM locations WHERE id = $1
	`
	
	var location models.Location
	err := r.db.QueryRowContext(ctx, query, id).Scan(
		&location.ID, &location.Name, &location.Address, &location.City, &location.State, 
		&location.ZipCode, &location.Type, &location.IsActive, &location.CreatedAt, &location.UpdatedAt)
	
	if err != nil {
		if errors.Is(err, sql.ErrNoRows) {
			return nil, errors.New("location not found")
		}
		return nil, err
	}
	
	return &location, nil
}

func (r *locationRepository) GetAll(ctx context.Context) ([]models.Location, error) {
	query := `
		SELECT id, name, address, city, state, zip_code, type, is_active, created_at, updated_at
		FROM locations
		ORDER BY name
	`
	
	rows, err := r.db.QueryContext(ctx, query)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	
	var locations []models.Location
	for rows.Next() {
		var location models.Location
		if err := rows.Scan(
			&location.ID, &location.Name, &location.Address, &location.City, &location.State,
			&location.ZipCode, &location.Type, &location.IsActive, &location.CreatedAt, &location.UpdatedAt); err != nil {
			return nil, err
		}
		locations = append(locations, location)
	}
	
	return locations, rows.Err()
}

func (r *locationRepository) Update(ctx context.Context, location *models.Location) error {
	query := `
		UPDATE locations
		SET name = $1, address = $2, city = $3, state = $4, zip_code = $5, type = $6, is_active = $7, updated_at = $8
		WHERE id = $9
	`
	
	location.UpdatedAt = time.Now()
	
	result, err := r.db.ExecContext(ctx, query,
		location.Name, location.Address, location.City, location.State, location.ZipCode,
		location.Type, location.IsActive, location.UpdatedAt, location.ID)
	
	if err != nil {
		return err
	}
	
	rows, err := result.RowsAffected()
	if err != nil {
		return err
	}
	
	if rows == 0 {
		return errors.New("location not found")
	}
	
	return nil
}

func (r *locationRepository) Delete(ctx context.Context, id uuid.UUID) error {
	query := `DELETE FROM locations WHERE id = $1`
	
	result, err := r.db.ExecContext(ctx, query, id)
	if err != nil {
		return err
	}
	
	rows, err := result.RowsAffected()
	if err != nil {
		return err
	}
	
	if rows == 0 {
		return errors.New("location not found")
	}
	
	return nil
}
