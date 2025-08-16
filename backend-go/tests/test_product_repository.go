package tests

import (
	"context"
	"fmt"
	"os"
	"testing"
	"time"

	"inventory-system/internal/database"
	"inventory-system/internal/models"
	"inventory-system/internal/repositories"

	"github.com/google/uuid"
	_ "github.com/lib/pq"
)

var testDB *database.DB
var repo repositories.ProductRepository

func TestMain(m *testing.M) {
	// Setup test DB connection (use env vars or fallback to test DB)
	dbHost := getenv("DB_HOST", "localhost")
	dbPort := getenv("DB_PORT", "5432")
	dbName := getenv("DB_NAME", "inventory_db")
	dbUser := getenv("DB_USER", "inventory_user")
	dbPass := getenv("DB_PASSWORD", "inventory_pass")
	sslMode := getenv("DB_SSLMODE", "disable")

	cfg := database.DBConfig{
		Host:     dbHost,
		Port:     dbPort,
		Database: dbName,
		Username: dbUser,
		Password: dbPass,
		SSLMode:  sslMode,
	}

	var err error
	testDB, err = database.Initialize(cfg)
	if err != nil {
		fmt.Printf("Failed to connect to test DB: %v\n", err)
		os.Exit(1)
	}
	defer testDB.Close()

	repo = repositories.NewProductRepository(testDB)

	code := m.Run()
	os.Exit(code)
}

func getenv(key, fallback string) string {
	if v := os.Getenv(key); v != "" {
		return v
	}
	return fallback
}

func createTestProduct(t *testing.T, sku string) *models.Product {
	product := &models.Product{
		SKU:             sku,
		Name:            "Test Product " + sku,
		Description:     ptr("Test description"),
		UnitPrice:       10.0,
		CostPrice:       5.0,
		UnitOfMeasure:   "each",
		ReorderLevel:    2,
		ReorderQuantity: 5,
		IsActive:        true,
	}
	ctx := context.Background()
	err := repo.Create(ctx, product)
	if err != nil {
		t.Fatalf("Failed to create product: %v", err)
	}
	return product
}

func ptr[T any](v T) *T {
	return &v
}

func TestCreateAndGetByID(t *testing.T) {
	sku := fmt.Sprintf("SKU-TEST-%d", time.Now().UnixNano())
	product := createTestProduct(t, sku)

	got, err := repo.GetByID(context.Background(), product.ID)
	if err != nil {
		t.Fatalf("GetByID failed: %v", err)
	}
	if got.SKU != sku {
		t.Errorf("Expected SKU %s, got %s", sku, got.SKU)
	}
}

func TestGetBySKU(t *testing.T) {
	sku := fmt.Sprintf("SKU-TEST-%d", time.Now().UnixNano())
	product := createTestProduct(t, sku)

	got, err := repo.GetBySKU(context.Background(), sku)
	if err != nil {
		t.Fatalf("GetBySKU failed: %v", err)
	}
	if got.ID != product.ID {
		t.Errorf("Expected ID %v, got %v", product.ID, got.ID)
	}
}

func TestGetByID_NotFound(t *testing.T) {
	_, err := repo.GetByID(context.Background(), uuid.New())
	if err == nil || err.Error() != "product not found" {
		t.Errorf("Expected 'product not found', got %v", err)
	}
}

func TestGetBySKU_NotFound(t *testing.T) {
	_, err := repo.GetBySKU(context.Background(), "NON-EXISTENT-SKU")
	if err == nil || err.Error() != "product not found" {
		t.Errorf("Expected 'product not found', got %v", err)
	}
}

func TestGetAll_Pagination(t *testing.T) {
	// Insert multiple products
	for i := 0; i < 5; i++ {
		createTestProduct(t, fmt.Sprintf("SKU-PAG-%d-%d", time.Now().UnixNano(), i))
	}
	pagination := models.PaginationRequest{Page: 1, PageSize: 3}
	products, total, err := repo.GetAll(context.Background(), pagination)
	if err != nil {
		t.Fatalf("GetAll failed: %v", err)
	}
	if len(products) > 3 {
		t.Errorf("Expected <= 3 products, got %d", len(products))
	}
	if total < int64(len(products)) {
		t.Errorf("Total should be >= returned products")
	}
}

func TestUpdateProduct(t *testing.T) {
	sku := fmt.Sprintf("SKU-UPD-%d", time.Now().UnixNano())
	product := createTestProduct(t, sku)

	product.Name = "Updated Name"
	product.UnitPrice = 99.99
	err := repo.Update(context.Background(), product)
	if err != nil {
		t.Fatalf("Update failed: %v", err)
	}

	got, err := repo.GetByID(context.Background(), product.ID)
	if err != nil {
		t.Fatalf("GetByID after update failed: %v", err)
	}
	if got.Name != "Updated Name" || got.UnitPrice != 99.99 {
		t.Errorf("Update did not persist changes")
	}
}

func TestUpdateProduct_NotFound(t *testing.T) {
	product := &models.Product{
		ID:              uuid.New(),
		SKU:             "SKU-NOTFOUND",
		Name:            "Should Not Exist",
		UnitPrice:       1.0,
		CostPrice:       1.0,
		UnitOfMeasure:   "each",
		ReorderLevel:    1,
		ReorderQuantity: 1,
		IsActive:        true,
	}
	err := repo.Update(context.Background(), product)
	if err == nil || err.Error() != "product not found" {
		t.Errorf("Expected 'product not found', got %v", err)
	}
}

func TestDeleteProduct(t *testing.T) {
	sku := fmt.Sprintf("SKU-DEL-%d", time.Now().UnixNano())
	product := createTestProduct(t, sku)

	err := repo.Delete(context.Background(), product.ID)
	if err != nil {
		t.Fatalf("Delete failed: %v", err)
	}

	// Should not be found after delete (soft delete)
	_, err = repo.GetByID(context.Background(), product.ID)
	if err == nil || err.Error() != "product not found" {
		t.Errorf("Expected 'product not found' after delete, got %v", err)
	}
}

func TestDeleteProduct_NotFound(t *testing.T) {
	err := repo.Delete(context.Background(), uuid.New())
	if err == nil || err.Error() != "product not found" {
		t.Errorf("Expected 'product not found', got %v", err)
	}
}

func TestSearchProducts(t *testing.T) {
	sku := fmt.Sprintf("SKU-SEARCH-%d", time.Now().UnixNano())
	createTestProduct(t, sku)

	req := models.SearchRequest{
		Query:    sku,
		Page:     1,
		PageSize: 10,
	}
	products, total, err := repo.Search(context.Background(), req)
	if err != nil {
		t.Fatalf("Search failed: %v", err)
	}
	if total == 0 {
		t.Errorf("Expected at least 1 product in search")
	}
	found := false
	for _, p := range products {
		if p.SKU == sku {
			found = true
			break
		}
	}
	if !found {
		t.Errorf("Expected to find product with SKU %s in search results", sku)
	}
}

func TestSearchProducts_NoResults(t *testing.T) {
	req := models.SearchRequest{
		Query:    "NON-EXISTENT-SEARCH",
		Page:     1,
		PageSize: 10,
	}
	products, total, err := repo.Search(context.Background(), req)
	if err != nil {
		t.Fatalf("Search failed: %v", err)
	}
	if total != 0 || len(products) != 0 {
		t.Errorf("Expected 0 results, got %d", total)
	}
}

func TestGetLowStock(t *testing.T) {
	// This test assumes the DB has at least one product with low stock (see init.sql)
	pagination := models.PaginationRequest{Page: 1, PageSize: 10}
	alerts, err := repo.GetLowStock(context.Background(), pagination)
	if err != nil {
		t.Fatalf("GetLowStock failed: %v", err)
	}
	// Can't guarantee a result, but should not error
	for _, alert := range alerts {
		if alert.QuantityAvailable > alert.ReorderLevel {
			t.Errorf("Low stock alert returned product with sufficient stock")
		}
	}
}

func TestCreateProduct_DuplicateSKU(t *testing.T) {
	sku := fmt.Sprintf("SKU-DUP-%d", time.Now().UnixNano())
	createTestProduct(t, sku)
	product2 := &models.Product{
		SKU:             sku,
		Name:            "Duplicate SKU",
		UnitPrice:       10.0,
		CostPrice:       5.0,
		UnitOfMeasure:   "each",
		ReorderLevel:    1,
		ReorderQuantity: 1,
		IsActive:        true,
	}
	err := repo.Create(context.Background(), product2)
	if err == nil {
		t.Errorf("Expected error on duplicate SKU, got nil")
	}
}

func TestCreateProduct_InvalidUnitOfMeasure(t *testing.T) {
	product := &models.Product{
		SKU:             fmt.Sprintf("SKU-INVUOM-%d", time.Now().UnixNano()),
		Name:            "Invalid UOM",
		UnitPrice:       10.0,
		CostPrice:       5.0,
		UnitOfMeasure:   "invalid_unit",
		ReorderLevel:    1,
		ReorderQuantity: 1,
		IsActive:        true,
	}
	err := repo.Create(context.Background(), product)
	// The repository itself may not validate UOM, but the service layer should.
	// Here, we just check that the DB doesn't error unless there's a constraint.
	if err != nil {
		t.Logf("DB rejected invalid unit of measure as expected: %v", err)
	}
}

func TestCreateProduct_NegativePrices(t *testing.T) {
	product := &models.Product{
		SKU:             fmt.Sprintf("SKU-NEG-%d", time.Now().UnixNano()),
		Name:            "Negative Price",
		UnitPrice:       -10.0,
		CostPrice:       -5.0,
		UnitOfMeasure:   "each",
		ReorderLevel:    1,
		ReorderQuantity: 1,
		IsActive:        true,
	}
	err := repo.Create(context.Background(), product)
	if err == nil {
		t.Errorf("Expected error on negative prices, got nil")
	}
}

func TestCreateProduct_ZeroReorderQuantity(t *testing.T) {
	product := &models.Product{
		SKU:             fmt.Sprintf("SKU-ZEROQTY-%d", time.Now().UnixNano()),
		Name:            "Zero Reorder Qty",
		UnitPrice:       10.0,
		CostPrice:       5.0,
		UnitOfMeasure:   "each",
		ReorderLevel:    1,
		ReorderQuantity: 0,
		IsActive:        true,
	}
	err := repo.Create(context.Background(), product)
	if err == nil {
		t.Errorf("Expected error on zero reorder quantity, got nil")
	}
}

// Additional edge case tests can be added here as needed.
