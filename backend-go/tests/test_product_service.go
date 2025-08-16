package tests

import (
	"context"
	"errors"
	"testing"

	"inventory-system/internal/models"
	"inventory-system/internal/services"

	"github.com/google/uuid"
	"github.com/stretchr/testify/assert"
)

// --- Mock ProductRepository ---

type mockProductRepo struct {
	productsByID   map[uuid.UUID]*models.Product
	productsBySKU  map[string]*models.Product
	createErr      error
	updateErr      error
	deleteErr      error
	searchProducts []models.Product
	searchTotal    int64
	searchErr      error
	lowStock       []models.LowStockAlert
	lowStockErr    error
}

func newMockProductRepo() *mockProductRepo {
	return &mockProductRepo{
		productsByID:  make(map[uuid.UUID]*models.Product),
		productsBySKU: make(map[string]*models.Product),
	}
}

func (m *mockProductRepo) Create(ctx context.Context, product *models.Product) error {
	if m.createErr != nil {
		return m.createErr
	}
	m.productsByID[product.ID] = product
	m.productsBySKU[product.SKU] = product
	return nil
}

func (m *mockProductRepo) GetByID(ctx context.Context, id uuid.UUID) (*models.Product, error) {
	if p, ok := m.productsByID[id]; ok {
		return p, nil
	}
	return nil, errors.New("product not found")
}

func (m *mockProductRepo) GetBySKU(ctx context.Context, sku string) (*models.Product, error) {
	if p, ok := m.productsBySKU[sku]; ok {
		return p, nil
	}
	return nil, errors.New("product not found")
}

func (m *mockProductRepo) GetAll(ctx context.Context, pagination models.PaginationRequest) ([]models.Product, int64, error) {
	var products []models.Product
	for _, p := range m.productsByID {
		products = append(products, *p)
	}
	return products, int64(len(products)), nil
}

func (m *mockProductRepo) Update(ctx context.Context, product *models.Product) error {
	if m.updateErr != nil {
		return m.updateErr
	}
	if _, ok := m.productsByID[product.ID]; !ok {
		return errors.New("product not found")
	}
	m.productsByID[product.ID] = product
	m.productsBySKU[product.SKU] = product
	return nil
}

func (m *mockProductRepo) Delete(ctx context.Context, id uuid.UUID) error {
	if m.deleteErr != nil {
		return m.deleteErr
	}
	if _, ok := m.productsByID[id]; !ok {
		return errors.New("product not found")
	}
	delete(m.productsBySKU, m.productsByID[id].SKU)
	delete(m.productsByID, id)
	return nil
}

func (m *mockProductRepo) Search(ctx context.Context, req models.SearchRequest) ([]models.Product, int64, error) {
	return m.searchProducts, m.searchTotal, m.searchErr
}

func (m *mockProductRepo) GetLowStock(ctx context.Context, pagination models.PaginationRequest) ([]models.LowStockAlert, error) {
	return m.lowStock, m.lowStockErr
}

// --- Tests ---

func TestProductService_CreateProduct_Success(t *testing.T) {
	repo := newMockProductRepo()
	service := services.NewProductService(repo)

	req := models.CreateProductRequest{
		SKU:             "SKU-TEST-1",
		Name:            "Test Product",
		UnitPrice:       100.0,
		CostPrice:       80.0,
		UnitOfMeasure:   "each",
		ReorderLevel:    10,
		ReorderQuantity: 20,
	}

	product, err := service.CreateProduct(context.Background(), req)
	assert.NoError(t, err)
	assert.NotNil(t, product)
	assert.Equal(t, req.SKU, product.SKU)
	assert.Equal(t, req.Name, product.Name)
	assert.Equal(t, req.UnitPrice, product.UnitPrice)
	assert.Equal(t, req.CostPrice, product.CostPrice)
	assert.Equal(t, req.UnitOfMeasure, product.UnitOfMeasure)
	assert.True(t, product.IsActive)
}

func TestProductService_CreateProduct_DuplicateSKU(t *testing.T) {
	repo := newMockProductRepo()
	service := services.NewProductService(repo)

	// Insert existing product
	existing := &models.Product{
		ID:              uuid.New(),
		SKU:             "SKU-DUPLICATE",
		Name:            "Existing",
		UnitPrice:       10,
		CostPrice:       5,
		UnitOfMeasure:   "each",
		ReorderLevel:    1,
		ReorderQuantity: 1,
		IsActive:        true,
	}
	repo.productsByID[existing.ID] = existing
	repo.productsBySKU[existing.SKU] = existing

	req := models.CreateProductRequest{
		SKU:             "SKU-DUPLICATE",
		Name:            "New Product",
		UnitPrice:       20,
		CostPrice:       10,
		UnitOfMeasure:   "each",
		ReorderLevel:    5,
		ReorderQuantity: 10,
	}

	product, err := service.CreateProduct(context.Background(), req)
	assert.Error(t, err)
	assert.Nil(t, product)
	assert.Contains(t, err.Error(), "already exists")
}

func TestProductService_CreateProduct_InvalidUnitOfMeasure(t *testing.T) {
	repo := newMockProductRepo()
	service := services.NewProductService(repo)

	req := models.CreateProductRequest{
		SKU:             "SKU-INVALID-UOM",
		Name:            "Invalid UOM",
		UnitPrice:       10,
		CostPrice:       5,
		UnitOfMeasure:   "invalid_unit",
		ReorderLevel:    1,
		ReorderQuantity: 1,
	}

	product, err := service.CreateProduct(context.Background(), req)
	assert.Error(t, err)
	assert.Nil(t, product)
	assert.Contains(t, err.Error(), "invalid unit of measure")
}

func TestProductService_CreateProduct_UnitPriceLessThanCostPrice(t *testing.T) {
	repo := newMockProductRepo()
	service := services.NewProductService(repo)

	req := models.CreateProductRequest{
		SKU:             "SKU-PRICE-ERR",
		Name:            "Bad Price",
		UnitPrice:       5,
		CostPrice:       10,
		UnitOfMeasure:   "each",
		ReorderLevel:    1,
		ReorderQuantity: 1,
	}

	product, err := service.CreateProduct(context.Background(), req)
	assert.Error(t, err)
	assert.Nil(t, product)
	assert.Contains(t, err.Error(), "unit price should not be less than cost price")
}

func TestProductService_CreateProduct_NegativeReorderLevel(t *testing.T) {
	repo := newMockProductRepo()
	service := services.NewProductService(repo)

	req := models.CreateProductRequest{
		SKU:             "SKU-NEG-REORDER",
		Name:            "Negative Reorder",
		UnitPrice:       10,
		CostPrice:       5,
		UnitOfMeasure:   "each",
		ReorderLevel:    -1,
		ReorderQuantity: 1,
	}

	product, err := service.CreateProduct(context.Background(), req)
	assert.Error(t, err)
	assert.Nil(t, product)
	assert.Contains(t, err.Error(), "reorder level cannot be negative")
}

func TestProductService_CreateProduct_ZeroReorderQuantity(t *testing.T) {
	repo := newMockProductRepo()
	service := services.NewProductService(repo)

	req := models.CreateProductRequest{
		SKU:             "SKU-REORDER-0",
		Name:            "Zero Reorder Qty",
		UnitPrice:       10,
		CostPrice:       5,
		UnitOfMeasure:   "each",
		ReorderLevel:    1,
		ReorderQuantity: 0,
	}

	product, err := service.CreateProduct(context.Background(), req)
	assert.Error(t, err)
	assert.Nil(t, product)
	assert.Contains(t, err.Error(), "reorder quantity must be greater than zero")
}

func TestProductService_CreateProduct_NegativeWeight(t *testing.T) {
	repo := newMockProductRepo()
	service := services.NewProductService(repo)

	negWeight := -2.5
	req := models.CreateProductRequest{
		SKU:             "SKU-NEG-WEIGHT",
		Name:            "Negative Weight",
		UnitPrice:       10,
		CostPrice:       5,
		UnitOfMeasure:   "each",
		ReorderLevel:    1,
		ReorderQuantity: 1,
		Weight:          &negWeight,
	}

	product, err := service.CreateProduct(context.Background(), req)
	assert.Error(t, err)
	assert.Nil(t, product)
	assert.Contains(t, err.Error(), "weight cannot be negative")
}

func TestProductService_GetProduct_NotFound(t *testing.T) {
	repo := newMockProductRepo()
	service := services.NewProductService(repo)

	id := uuid.New()
	product, err := service.GetProduct(context.Background(), id)
	assert.Error(t, err)
	assert.Nil(t, product)
	assert.Contains(t, err.Error(), "failed to get product")
}

func TestProductService_UpdateProduct_Success(t *testing.T) {
	repo := newMockProductRepo()
	service := services.NewProductService(repo)

	// Insert existing product
	existing := &models.Product{
		ID:              uuid.New(),
		SKU:             "SKU-UPDATE",
		Name:            "Old Name",
		UnitPrice:       10,
		CostPrice:       5,
		UnitOfMeasure:   "each",
		ReorderLevel:    1,
		ReorderQuantity: 1,
		IsActive:        true,
	}
	repo.productsByID[existing.ID] = existing
	repo.productsBySKU[existing.SKU] = existing

	req := models.CreateProductRequest{
		SKU:             "SKU-UPDATE",
		Name:            "New Name",
		UnitPrice:       20,
		CostPrice:       10,
		UnitOfMeasure:   "kg",
		ReorderLevel:    2,
		ReorderQuantity: 5,
	}

	product, err := service.UpdateProduct(context.Background(), existing.ID, req)
	assert.NoError(t, err)
	assert.NotNil(t, product)
	assert.Equal(t, "New Name", product.Name)
	assert.Equal(t, "kg", product.UnitOfMeasure)
}

func TestProductService_UpdateProduct_SKUConflict(t *testing.T) {
	repo := newMockProductRepo()
	service := services.NewProductService(repo)

	// Existing products
	id1 := uuid.New()
	id2 := uuid.New()
	p1 := &models.Product{
		ID:              id1,
		SKU:             "SKU-1",
		Name:            "Product 1",
		UnitPrice:       10,
		CostPrice:       5,
		UnitOfMeasure:   "each",
		ReorderLevel:    1,
		ReorderQuantity: 1,
		IsActive:        true,
	}
	p2 := &models.Product{
		ID:              id2,
		SKU:             "SKU-2",
		Name:            "Product 2",
		UnitPrice:       20,
		CostPrice:       10,
		UnitOfMeasure:   "each",
		ReorderLevel:    2,
		ReorderQuantity: 2,
		IsActive:        true,
	}
	repo.productsByID[id1] = p1
	repo.productsBySKU[p1.SKU] = p1
	repo.productsByID[id2] = p2
	repo.productsBySKU[p2.SKU] = p2

	req := models.CreateProductRequest{
		SKU:             "SKU-2", // Conflicting SKU
		Name:            "Product 1 Updated",
		UnitPrice:       15,
		CostPrice:       7,
		UnitOfMeasure:   "each",
		ReorderLevel:    1,
		ReorderQuantity: 1,
	}

	product, err := service.UpdateProduct(context.Background(), id1, req)
	assert.Error(t, err)
	assert.Nil(t, product)
	assert.Contains(t, err.Error(), "already exists")
}

func TestProductService_DeleteProduct_Success(t *testing.T) {
	repo := newMockProductRepo()
	service := services.NewProductService(repo)

	// Insert product
	id := uuid.New()
	p := &models.Product{
		ID:              id,
		SKU:             "SKU-DEL",
		Name:            "To Delete",
		UnitPrice:       10,
		CostPrice:       5,
		UnitOfMeasure:   "each",
		ReorderLevel:    1,
		ReorderQuantity: 1,
		IsActive:        true,
	}
	repo.productsByID[id] = p
	repo.productsBySKU[p.SKU] = p

	err := service.DeleteProduct(context.Background(), id)
	assert.NoError(t, err)
	_, exists := repo.productsByID[id]
	assert.False(t, exists)
}

func TestProductService_DeleteProduct_NotFound(t *testing.T) {
	repo := newMockProductRepo()
	service := services.NewProductService(repo)

	id := uuid.New()
	err := service.DeleteProduct(context.Background(), id)
	assert.Error(t, err)
	assert.Contains(t, err.Error(), "product not found")
}

func TestProductService_SearchProducts(t *testing.T) {
	repo := newMockProductRepo()
	service := services.NewProductService(repo)

	repo.searchProducts = []models.Product{
		{
			ID:              uuid.New(),
			SKU:             "SKU-SEARCH",
			Name:            "Searchable Product",
			UnitPrice:       10,
			CostPrice:       5,
			UnitOfMeasure:   "each",
			ReorderLevel:    1,
			ReorderQuantity: 1,
			IsActive:        true,
		},
	}
	repo.searchTotal = 1

	req := models.SearchRequest{
		Query: "Searchable",
		PaginationRequest: models.PaginationRequest{
			Page:     1,
			PageSize: 10,
		},
	}
	products, total, err := service.SearchProducts(context.Background(), req)
	assert.NoError(t, err)
	assert.Equal(t, int64(1), total)
	assert.Len(t, products, 1)
	assert.Equal(t, "SKU-SEARCH", products[0].SKU)
}

func TestProductService_GetLowStockProducts(t *testing.T) {
	repo := newMockProductRepo()
	service := services.NewProductService(repo)

	repo.lowStock = []models.LowStockAlert{
		{
			ProductID:         uuid.New(),
			SKU:               "SKU-LOW",
			ProductName:       "Low Stock Product",
			QuantityAvailable: 2,
			ReorderLevel:      5,
		},
	}
	repo.lowStockErr = nil

	pagination := models.PaginationRequest{Page: 1, PageSize: 10}
	alerts, err := service.GetLowStockProducts(context.Background(), pagination)
	assert.NoError(t, err)
	assert.Len(t, alerts, 1)
	assert.Equal(t, "SKU-LOW", alerts[0].SKU)
}
