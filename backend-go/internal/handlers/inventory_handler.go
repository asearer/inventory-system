package handlers

import (
	"net/http"

	"inventory-system/internal/models"
	"inventory-system/internal/services"

	"github.com/gin-gonic/gin"
	"github.com/google/uuid"
)

type InventoryHandler struct {
	inventoryService services.InventoryService
}

func NewInventoryHandler(inventoryService services.InventoryService) *InventoryHandler {
	return &InventoryHandler{inventoryService: inventoryService}
}

// GetInventory godoc
// @Summary Get inventory for a product at a location
// @Tags inventory
// @Param product_id query string true "Product ID"
// @Param location_id query string true "Location ID"
// @Success 200 {object} models.Inventory
// @Router /inventory [get]
// @Security Bearer
func (h *InventoryHandler) GetInventory(c *gin.Context) {
	productID, err := uuid.Parse(c.Query("product_id"))
	if err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: "Invalid Product UUID"})
		return
	}
	locationID, err := uuid.Parse(c.Query("location_id"))
	if err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: "Invalid Location UUID"})
		return
	}

	inventory, err := h.inventoryService.GetInventory(c.Request.Context(), productID, locationID)
	if err != nil {
		c.JSON(http.StatusNotFound, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, inventory)
}

// AdjustStock godoc
// @Summary Adjust stock
// @Tags inventory
// @Param request body models.StockAdjustmentRequest true "Request"
// @Success 200 {object} models.Inventory
// @Router /inventory/adjust [post]
// @Security Bearer
func (h *InventoryHandler) AdjustStock(c *gin.Context) {
	var req models.StockAdjustmentRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: err.Error()})
		return
	}

	username, _ := c.Get("username")
	inventory, err := h.inventoryService.AdjustStock(c.Request.Context(), req, username.(string))
	if err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, inventory)
}

// TransferStock godoc
// @Summary Transfer stock
// @Tags inventory
// @Param request body models.StockTransferRequest true "Request"
// @Success 200 {object} models.SuccessResponse
// @Router /inventory/transfer [post]
// @Security Bearer
func (h *InventoryHandler) TransferStock(c *gin.Context) {
	var req models.StockTransferRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: err.Error()})
		return
	}

	username, _ := c.Get("username")
	err := h.inventoryService.TransferStock(c.Request.Context(), req, username.(string))
	if err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, models.SuccessResponse{Success: true, Message: "Stock transferred successfully"})
}

// GetStockMovements godoc
// @Summary Get stock movements
// @Tags inventory
// @Success 200 {array} models.StockMovement
// @Router /inventory/movements [get]
// @Security Bearer
func (h *InventoryHandler) GetStockMovements(c *gin.Context) {
	movements, err := h.inventoryService.GetStockMovements(c.Request.Context())
	if err != nil {
		c.JSON(http.StatusInternalServerError, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, movements)
}

// GetInventorySummary godoc
// @Summary Get inventory summary
// @Tags inventory
// @Success 200 {array} models.InventorySummary
// @Router /inventory/summary [get]
// @Security Bearer
func (h *InventoryHandler) GetInventorySummary(c *gin.Context) {
	summary, err := h.inventoryService.GetInventorySummary(c.Request.Context())
	if err != nil {
		c.JSON(http.StatusInternalServerError, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, summary)
}

// GetLowStockAlerts godoc
// @Summary Get low stock alerts
// @Tags inventory
// @Success 200 {array} models.LowStockAlert
// @Router /inventory/alerts [get]
// @Security Bearer
func (h *InventoryHandler) GetLowStockAlerts(c *gin.Context) {
	var req models.PaginationRequest
	if err := c.ShouldBindQuery(&req); err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: err.Error()})
		return
	}

	alerts, err := h.inventoryService.GetLowStockAlerts(c.Request.Context(), req)
	if err != nil {
		c.JSON(http.StatusInternalServerError, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, alerts)
}
