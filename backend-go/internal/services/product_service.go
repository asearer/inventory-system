package services

import (
	"context"
	"fmt"

	"inventory-system/internal/models"
	"inventory-system/internal/repositories"

	"github.com/google/uuid"
)

type ProductService interface {
	CreateProduct(ctx context.Context, req models.CreateProductRequest) (*models.Product, error)
	GetProduct(ctx context.Context, id uuid.UUID) (*models.Product, error)
	GetProductBySKU(ctx context.Context, sku string) (*models.Product, error)
	GetAllProducts(ctx context.Context, pagination models.PaginationRequest) ([]models.Product, int64, error)
	UpdateProduct(ctx context.Context, id uuid.UUID, req models.CreateProductRequest) (*models.Product, error)
	DeleteProduct(ctx context.Context, id uuid.UUID) error
	SearchProducts(ctx context.Context, req models.SearchRequest) ([]models.Product, int64, error)
	GetLowStockProducts(ctx context.Context, pagination models.PaginationRequest) ([]models.LowStockAlert, error)
}

type productService struct {
	productRepo repositories.ProductRepository
}

func NewProductService(productRepo repositories.ProductRepository) ProductService {
	return &productService{
		productRepo: productRepo,
	}
}

func (s *productService) CreateProduct(ctx context.Context, req models.CreateProductRequest) (*models.Product, error) {
	// Check if SKU already exists
	existingProduct, err := s.productRepo.GetBySKU(ctx, req.SKU)
	if err == nil && existingProduct != nil {
		return nil, fmt.Errorf("product with SKU '%s' already exists", req.SKU)
	}

	// Validate unit of measure
	if req.UnitOfMeasure == "" {
		req.UnitOfMeasure = "each"
	}

	// Create product model
	product := &models.Product{
		SKU:             req.SKU,
		Name:            req.Name,
		Description:     req.Description,
		CategoryID:      req.CategoryID,
		SupplierID:      req.SupplierID,
		UnitPrice:       req.UnitPrice,
		CostPrice:       req.CostPrice,
		UnitOfMeasure:   req.UnitOfMeasure,
		ReorderLevel:    req.ReorderLevel,
		ReorderQuantity: req.ReorderQuantity,
		IsActive:        true,
		Barcode:         req.Barcode,
		Weight:          req.Weight,
		Dimensions:      req.Dimensions,
	}

	// Validate business rules
	if err := s.validateProduct(product); err != nil {
		return nil, err
	}

	// Save to database
	if err := s.productRepo.Create(ctx, product); err != nil {
		return nil, fmt.Errorf("failed to create product: %w", err)
	}

	// Fetch the created product with joined data
	return s.productRepo.GetByID(ctx, product.ID)
}

func (s *productService) GetProduct(ctx context.Context, id uuid.UUID) (*models.Product, error) {
	product, err := s.productRepo.GetByID(ctx, id)
	if err != nil {
		return nil, fmt.Errorf("failed to get product: %w", err)
	}
	return product, nil
}

func (s *productService) GetProductBySKU(ctx context.Context, sku string) (*models.Product, error) {
	product, err := s.productRepo.GetBySKU(ctx, sku)
	if err != nil {
		return nil, fmt.Errorf("failed to get product by SKU: %w", err)
	}
	return product, nil
}

func (s *productService) GetAllProducts(ctx context.Context, pagination models.PaginationRequest) ([]models.Product, int64, error) {
	// Validate pagination
	if err := s.validatePagination(&pagination); err != nil {
		return nil, 0, err
	}

	products, total, err := s.productRepo.GetAll(ctx, pagination)
	if err != nil {
		return nil, 0, fmt.Errorf("failed to get products: %w", err)
	}

	return products, total, nil
}

func (s *productService) UpdateProduct(ctx context.Context, id uuid.UUID, req models.CreateProductRequest) (*models.Product, error) {
	// Get existing product
	existingProduct, err := s.productRepo.GetByID(ctx, id)
	if err != nil {
		return nil, fmt.Errorf("failed to get product: %w", err)
	}

	// Check if SKU is being changed and if it conflicts with another product
	if existingProduct.SKU != req.SKU {
		conflictProduct, err := s.productRepo.GetBySKU(ctx, req.SKU)
		if err == nil && conflictProduct != nil && conflictProduct.ID != id {
			return nil, fmt.Errorf("product with SKU '%s' already exists", req.SKU)
		}
	}

	// Update product fields
	existingProduct.SKU = req.SKU
	existingProduct.Name = req.Name
	existingProduct.Description = req.Description
	existingProduct.CategoryID = req.CategoryID
	existingProduct.SupplierID = req.SupplierID
	existingProduct.UnitPrice = req.UnitPrice
	existingProduct.CostPrice = req.CostPrice
	existingProduct.UnitOfMeasure = req.UnitOfMeasure
	if existingProduct.UnitOfMeasure == "" {
		existingProduct.UnitOfMeasure = "each"
	}
	existingProduct.ReorderLevel = req.ReorderLevel
	existingProduct.ReorderQuantity = req.ReorderQuantity
	existingProduct.Barcode = req.Barcode
	existingProduct.Weight = req.Weight
	existingProduct.Dimensions = req.Dimensions

	// Validate business rules
	if err := s.validateProduct(existingProduct); err != nil {
		return nil, err
	}

	// Save to database
	if err := s.productRepo.Update(ctx, existingProduct); err != nil {
		return nil, fmt.Errorf("failed to update product: %w", err)
	}

	// Fetch updated product with joined data
	return s.productRepo.GetByID(ctx, id)
}

func (s *productService) DeleteProduct(ctx context.Context, id uuid.UUID) error {
	// Check if product exists
	_, err := s.productRepo.GetByID(ctx, id)
	if err != nil {
		return fmt.Errorf("product not found")
	}

	// Soft delete the product
	if err := s.productRepo.Delete(ctx, id); err != nil {
		return fmt.Errorf("failed to delete product: %w", err)
	}

	return nil
}

func (s *productService) SearchProducts(ctx context.Context, req models.SearchRequest) ([]models.Product, int64, error) {
	// Validate pagination
	if err := s.validatePagination(&req.PaginationRequest); err != nil {
		return nil, 0, err
	}

	products, total, err := s.productRepo.Search(ctx, req)
	if err != nil {
		return nil, 0, fmt.Errorf("failed to search products: %w", err)
	}

	return products, total, nil
}

func (s *productService) GetLowStockProducts(ctx context.Context, pagination models.PaginationRequest) ([]models.LowStockAlert, error) {
	// Validate pagination
	if err := s.validatePagination(&pagination); err != nil {
		return nil, err
	}

	alerts, err := s.productRepo.GetLowStock(ctx, pagination)
	if err != nil {
		return nil, fmt.Errorf("failed to get low stock alerts: %w", err)
	}

	return alerts, nil
}

// validateProduct performs business rule validation on a product
func (s *productService) validateProduct(product *models.Product) error {
	if product.SKU == "" {
		return fmt.Errorf("SKU is required")
	}

	if product.Name == "" {
		return fmt.Errorf("product name is required")
	}

	if product.UnitPrice < 0 {
		return fmt.Errorf("unit price cannot be negative")
	}

	if product.CostPrice < 0 {
		return fmt.Errorf("cost price cannot be negative")
	}

	if product.UnitPrice < product.CostPrice {
		return fmt.Errorf("unit price should not be less than cost price")
	}

	if product.ReorderLevel < 0 {
		return fmt.Errorf("reorder level cannot be negative")
	}

	if product.ReorderQuantity <= 0 {
		return fmt.Errorf("reorder quantity must be greater than zero")
	}

	// Validate weight if provided
	if product.Weight != nil && *product.Weight < 0 {
		return fmt.Errorf("weight cannot be negative")
	}

	// Validate unit of measure
	validUnits := map[string]bool{
		"each":   true,
		"kg":     true,
		"lb":     true,
		"g":      true,
		"oz":     true,
		"liter":  true,
		"ml":     true,
		"gallon": true,
		"m":      true,
		"cm":     true,
		"ft":     true,
		"in":     true,
		"box":    true,
		"pack":   true,
		"case":   true,
		"dozen":  true,
	}

	if !validUnits[product.UnitOfMeasure] {
		return fmt.Errorf("invalid unit of measure: %s", product.UnitOfMeasure)
	}

	return nil
}

// validatePagination ensures pagination parameters are valid
func (s *productService) validatePagination(pagination *models.PaginationRequest) error {
	if pagination.Page < 1 {
		pagination.Page = 1
	}

	if pagination.PageSize < 1 {
		pagination.PageSize = 20
	}

	if pagination.PageSize > 100 {
		pagination.PageSize = 100
	}

	return nil
}
