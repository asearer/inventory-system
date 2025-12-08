package handlers

import (
	"net/http"

	"inventory-system/internal/models"
	"inventory-system/internal/services"

	"github.com/gin-gonic/gin"
	"github.com/google/uuid"
)

type PurchaseOrderHandler struct {
	poService services.PurchaseOrderService
}

func NewPurchaseOrderHandler(poService services.PurchaseOrderService) *PurchaseOrderHandler {
	return &PurchaseOrderHandler{poService: poService}
}

// GetPurchaseOrders godoc
// @Summary Get all purchase orders
// @Tags purchase-orders
// @Success 200 {array} models.PurchaseOrder
// @Router /purchase-orders [get]
// @Security Bearer
func (h *PurchaseOrderHandler) GetPurchaseOrders(c *gin.Context) {
	orders, err := h.poService.GetPurchaseOrders(c.Request.Context())
	if err != nil {
		c.JSON(http.StatusInternalServerError, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, orders)
}

// CreatePurchaseOrder godoc
// @Summary Create purchase order
// @Tags purchase-orders
// @Param order body models.CreatePurchaseOrderRequest true "Order"
// @Success 201 {object} models.PurchaseOrder
// @Router /purchase-orders [post]
// @Security Bearer
func (h *PurchaseOrderHandler) CreatePurchaseOrder(c *gin.Context) {
	var req models.CreatePurchaseOrderRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: err.Error()})
		return
	}

	username, _ := c.Get("username")
	order, err := h.poService.CreatePurchaseOrder(c.Request.Context(), req, username.(string))
	if err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusCreated, order)
}

// GetPurchaseOrder godoc
// @Summary Get purchase order by ID
// @Tags purchase-orders
// @Param id path string true "ID"
// @Success 200 {object} models.PurchaseOrder
// @Router /purchase-orders/{id} [get]
// @Security Bearer
func (h *PurchaseOrderHandler) GetPurchaseOrder(c *gin.Context) {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: "Invalid UUID"})
		return
	}

	order, err := h.poService.GetPurchaseOrder(c.Request.Context(), id)
	if err != nil {
		c.JSON(http.StatusNotFound, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, order)
}

// UpdatePurchaseOrder godoc
// @Summary Update purchase order
// @Tags purchase-orders
// @Param id path string true "ID"
// @Param order body models.CreatePurchaseOrderRequest true "Order"
// @Success 200 {object} models.PurchaseOrder
// @Router /purchase-orders/{id} [put]
// @Security Bearer
func (h *PurchaseOrderHandler) UpdatePurchaseOrder(c *gin.Context) {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: "Invalid UUID"})
		return
	}

	var req models.CreatePurchaseOrderRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: err.Error()})
		return
	}

	order, err := h.poService.UpdatePurchaseOrder(c.Request.Context(), id, req)
	if err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, order)
}

// DeletePurchaseOrder godoc
// @Summary Delete purchase order
// @Tags purchase-orders
// @Param id path string true "ID"
// @Success 200 {object} models.SuccessResponse
// @Router /purchase-orders/{id} [delete]
// @Security Bearer
func (h *PurchaseOrderHandler) DeletePurchaseOrder(c *gin.Context) {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: "Invalid UUID"})
		return
	}

	if err := h.poService.DeletePurchaseOrder(c.Request.Context(), id); err != nil {
		c.JSON(http.StatusInternalServerError, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, models.SuccessResponse{Success: true, Message: "Order deleted"})
}

// ReceivePurchaseOrder godoc
// @Summary Receive purchase order items
// @Tags purchase-orders
// @Param id path string true "ID"
// @Param receive body models.ReceivePurchaseOrderRequest true "Receive Data"
// @Success 200 {object} models.PurchaseOrder
// @Router /purchase-orders/{id} [post]
// @Security Bearer
func (h *PurchaseOrderHandler) ReceivePurchaseOrder(c *gin.Context) {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: "Invalid UUID"})
		return
	}

	var req models.ReceivePurchaseOrderRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: err.Error()})
		return
	}

	order, err := h.poService.ReceivePurchaseOrder(c.Request.Context(), id, req)
	if err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, order)
}
