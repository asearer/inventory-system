package services

import (
	"context"
	"testing"

	"inventory-system/internal/models"

	"github.com/google/uuid"
	"github.com/stretchr/testify/assert"
)

func TestProductService_ValidatePagination(t *testing.T) {
	repo := newMockProductRepo()
	service := NewProductService(repo)

	// Page < 1
	pagination := models.PaginationRequest{Page: 0, PageSize: 0}
	ps := service.(*productService)
	err := ps.validatePagination(&pagination)
	assert.NoError(t, err)
	assert.Equal(t, 1, pagination.Page)
	assert.Equal(t, 20, pagination.PageSize)

	// PageSize > 100
	pagination = models.PaginationRequest{Page: 1, PageSize: 200}
	err = ps.validatePagination(&pagination)
	assert.NoError(t, err)
	assert.Equal(t, 100, pagination.PageSize)
}

// --- Minimal mock for ProductRepository to satisfy NewProductService ---

type mockProductRepo struct{}

func (m *mockProductRepo) Create(ctx context.Context, product *models.Product) error {
	return nil
}
func (m *mockProductRepo) GetByID(ctx context.Context, id uuid.UUID) (*models.Product, error) {
	return nil, nil
}
func (m *mockProductRepo) GetBySKU(ctx context.Context, sku string) (*models.Product, error) {
	return nil, nil
}
func (m *mockProductRepo) GetAll(ctx context.Context, pagination models.PaginationRequest) ([]models.Product, int64, error) {
	return nil, 0, nil
}
func (m *mockProductRepo) Update(ctx context.Context, product *models.Product) error {
	return nil
}
func (m *mockProductRepo) Delete(ctx context.Context, id uuid.UUID) error {
	return nil
}
func (m *mockProductRepo) Search(ctx context.Context, req models.SearchRequest) ([]models.Product, int64, error) {
	return nil, 0, nil
}
func (m *mockProductRepo) GetLowStock(ctx context.Context, pagination models.PaginationRequest) ([]models.LowStockAlert, error) {
	return nil, nil
}

func newMockProductRepo() *mockProductRepo {
	return &mockProductRepo{}
}
