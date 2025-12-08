package handlers

import (
	"net/http"

	"inventory-system/internal/models"
	"inventory-system/internal/services"

	"github.com/gin-gonic/gin"
	"github.com/google/uuid"
)

type SupplierHandler struct {
	supplierService services.SupplierService
}

func NewSupplierHandler(supplierService services.SupplierService) *SupplierHandler {
	return &SupplierHandler{supplierService: supplierService}
}

// GetSuppliers godoc
// @Summary Get all suppliers
// @Tags suppliers
// @Success 200 {array} models.Supplier
// @Router /suppliers [get]
// @Security Bearer
func (h *SupplierHandler) GetSuppliers(c *gin.Context) {
	suppliers, err := h.supplierService.GetSuppliers(c.Request.Context())
	if err != nil {
		c.JSON(http.StatusInternalServerError, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, suppliers)
}

// CreateSupplier godoc
// @Summary Create supplier
// @Tags suppliers
// @Param supplier body models.CreateSupplierRequest true "Supplier"
// @Success 201 {object} models.Supplier
// @Router /suppliers [post]
// @Security Bearer
func (h *SupplierHandler) CreateSupplier(c *gin.Context) {
	var req models.CreateSupplierRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: err.Error()})
		return
	}
	supplier, err := h.supplierService.CreateSupplier(c.Request.Context(), req)
	if err != nil {
		c.JSON(http.StatusInternalServerError, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusCreated, supplier)
}

// GetSupplier godoc
// @Summary Get supplier by ID
// @Tags suppliers
// @Param id path string true "ID"
// @Success 200 {object} models.Supplier
// @Router /suppliers/{id} [get]
// @Security Bearer
func (h *SupplierHandler) GetSupplier(c *gin.Context) {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: "Invalid UUID"})
		return
	}
	supplier, err := h.supplierService.GetSupplier(c.Request.Context(), id)
	if err != nil {
		c.JSON(http.StatusNotFound, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, supplier)
}

// UpdateSupplier godoc
// @Summary Update supplier
// @Tags suppliers
// @Param id path string true "ID"
// @Param supplier body models.CreateSupplierRequest true "Supplier"
// @Success 200 {object} models.Supplier
// @Router /suppliers/{id} [put]
// @Security Bearer
func (h *SupplierHandler) UpdateSupplier(c *gin.Context) {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: "Invalid UUID"})
		return
	}
	var req models.CreateSupplierRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: err.Error()})
		return
	}
	supplier, err := h.supplierService.UpdateSupplier(c.Request.Context(), id, req)
	if err != nil {
		c.JSON(http.StatusInternalServerError, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, supplier)
}

// DeleteSupplier godoc
// @Summary Delete supplier
// @Tags suppliers
// @Param id path string true "ID"
// @Success 200 {object} models.SuccessResponse
// @Router /suppliers/{id} [delete]
// @Security Bearer
func (h *SupplierHandler) DeleteSupplier(c *gin.Context) {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: "Invalid UUID"})
		return
	}
	if err := h.supplierService.DeleteSupplier(c.Request.Context(), id); err != nil {
		c.JSON(http.StatusInternalServerError, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, models.SuccessResponse{Success: true, Message: "Supplier deleted"})
}
