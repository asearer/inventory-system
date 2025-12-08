package services

import (
	"context"
	"errors"
	"time"

	"inventory-system/internal/models"
	"inventory-system/internal/repositories"

	"github.com/google/uuid"
)

type InventoryService interface {
	GetInventory(ctx context.Context, productID, locationID uuid.UUID) (*models.Inventory, error)
	AdjustStock(ctx context.Context, req models.StockAdjustmentRequest, createdBy string) (*models.Inventory, error)
	TransferStock(ctx context.Context, req models.StockTransferRequest, createdBy string) error
	GetStockMovements(ctx context.Context) ([]models.StockMovement, error)
	GetInventorySummary(ctx context.Context) ([]models.InventorySummary, error)
	GetLowStockAlerts(ctx context.Context, pagination models.PaginationRequest) ([]models.LowStockAlert, error)
}

type inventoryService struct {
	inventoryRepo     repositories.InventoryRepository
	stockMovementRepo repositories.StockMovementRepository
}

func NewInventoryService(inventoryRepo repositories.InventoryRepository, stockMovementRepo repositories.StockMovementRepository) InventoryService {
	return &inventoryService{
		inventoryRepo:     inventoryRepo,
		stockMovementRepo: stockMovementRepo,
	}
}

func (s *inventoryService) GetInventory(ctx context.Context, productID, locationID uuid.UUID) (*models.Inventory, error) {
	inventory, err := s.inventoryRepo.GetByProductAndLocation(ctx, productID, locationID)
	if err != nil {
		// If not found, return an empty inventory structure or handle as appropriate
		// Here we might return nil if strict, or a zeroed struct if lenient. 
		// For the API, 404 is usually handled by the handler checking the error.
		return nil, err
	}
	return inventory, nil
}

func (s *inventoryService) AdjustStock(ctx context.Context, req models.StockAdjustmentRequest, createdBy string) (*models.Inventory, error) {
	inventory, err := s.inventoryRepo.GetByProductAndLocation(ctx, req.ProductID, req.LocationID)
	if err != nil {
		// Create new inventory record if it doesn't exist
		inventory = &models.Inventory{
			ProductID:         req.ProductID,
			LocationID:        req.LocationID,
			QuantityOnHand:    0,
			QuantityReserved:  0,
			QuantityAvailable: 0,
			LastCountedAt:     nil,
		}
		if err := s.inventoryRepo.Create(ctx, inventory); err != nil {
			return nil, err
		}
	}

	// Calculate new quantity
	// Note: This logic depends on MovementType. Assuming "ADJUSTMENT" adds/subtracts directly.
	// You might want to switch based on type (e.g., "IN", "OUT", "SET").
	// For simplicity, let's assume 'quantity' is the delta.
	
	newQuantity := inventory.QuantityOnHand + req.Quantity
	if newQuantity < 0 {
		return nil, errors.New("insufficient stock")
	}

	inventory.QuantityOnHand = newQuantity
	inventory.QuantityAvailable = inventory.QuantityOnHand - inventory.QuantityReserved
	now := time.Now()
	inventory.LastCountedAt = &now

	if err := s.inventoryRepo.Update(ctx, inventory); err != nil {
		return nil, err
	}

	// Record movement
	movement := &models.StockMovement{
		ProductID:       req.ProductID,
		LocationID:      req.LocationID,
		MovementType:    req.MovementType,
		Quantity:        req.Quantity,
		ReferenceNumber: req.ReferenceNumber,
		Notes:           req.Notes,
		CreatedBy:       &createdBy,
	}
	if err := s.stockMovementRepo.Create(ctx, movement); err != nil {
		// Ideally should be in a transaction
		return nil, err
	}

	return inventory, nil
}

func (s *inventoryService) TransferStock(ctx context.Context, req models.StockTransferRequest, createdBy string) error {
	// 1. Deduct from source
	sourceInv, err := s.inventoryRepo.GetByProductAndLocation(ctx, req.ProductID, req.FromLocationID)
	if err != nil {
		return errors.New("source inventory not found")
	}

	if sourceInv.QuantityAvailable < req.Quantity {
		return errors.New("insufficient stock at source location")
	}

	sourceInv.QuantityOnHand -= req.Quantity
	sourceInv.QuantityAvailable -= req.Quantity
	
	if err := s.inventoryRepo.Update(ctx, sourceInv); err != nil {
		return err
	}

	// 2. Add to destination
	destInv, err := s.inventoryRepo.GetByProductAndLocation(ctx, req.ProductID, req.ToLocationID)
	if err != nil {
		// Create if not exists
		destInv = &models.Inventory{
			ProductID:         req.ProductID,
			LocationID:        req.ToLocationID,
			QuantityOnHand:    0,
			QuantityReserved:  0,
			QuantityAvailable: 0,
		}
		if err := s.inventoryRepo.Create(ctx, destInv); err != nil {
			return err
		}
	}

	destInv.QuantityOnHand += req.Quantity
	destInv.QuantityAvailable += req.Quantity

	if err := s.inventoryRepo.Update(ctx, destInv); err != nil {
		return err
	}

	// 3. Record movements
	// Out from source
	outMovement := &models.StockMovement{
		ProductID:       req.ProductID,
		LocationID:      req.FromLocationID,
		MovementType:    "TRANSFER_OUT",
		Quantity:        -req.Quantity,
		ReferenceNumber: req.ReferenceNumber,
		Notes:           req.Notes,
		CreatedBy:       &createdBy,
	}
	if err := s.stockMovementRepo.Create(ctx, outMovement); err != nil {
		return err
	}

	// In to dest
	inMovement := &models.StockMovement{
		ProductID:       req.ProductID,
		LocationID:      req.ToLocationID,
		MovementType:    "TRANSFER_IN",
		Quantity:        req.Quantity,
		ReferenceNumber: req.ReferenceNumber,
		Notes:           req.Notes,
		CreatedBy:       &createdBy,
	}
	if err := s.stockMovementRepo.Create(ctx, inMovement); err != nil {
		return err
	}

	return nil
}

func (s *inventoryService) GetStockMovements(ctx context.Context) ([]models.StockMovement, error) {
	// Assuming GetAll returns recent movements
	return s.stockMovementRepo.GetAll(ctx)
}

func (s *inventoryService) GetInventorySummary(ctx context.Context) ([]models.InventorySummary, error) {
	return s.inventoryRepo.GetInventorySummary(ctx)
}

func (s *inventoryService) GetLowStockAlerts(ctx context.Context, pagination models.PaginationRequest) ([]models.LowStockAlert, error) {
	return s.inventoryRepo.GetLowStockAlerts(ctx, pagination.Page, pagination.PageSize)
}
