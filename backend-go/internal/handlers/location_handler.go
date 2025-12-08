package handlers

import (
	"net/http"

	"inventory-system/internal/models"
	"inventory-system/internal/services"

	"github.com/gin-gonic/gin"
	"github.com/google/uuid"
)

type LocationHandler struct {
	locationService services.LocationService
}

func NewLocationHandler(locationService services.LocationService) *LocationHandler {
	return &LocationHandler{locationService: locationService}
}

// GetLocations godoc
// @Summary Get all locations
// @Tags locations
// @Success 200 {array} models.Location
// @Router /locations [get]
// @Security Bearer
func (h *LocationHandler) GetLocations(c *gin.Context) {
	locations, err := h.locationService.GetLocations(c.Request.Context())
	if err != nil {
		c.JSON(http.StatusInternalServerError, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, locations)
}

// CreateLocation godoc
// @Summary Create location
// @Tags locations
// @Param location body models.CreateLocationRequest true "Location"
// @Success 201 {object} models.Location
// @Router /locations [post]
// @Security Bearer
func (h *LocationHandler) CreateLocation(c *gin.Context) {
	var req models.CreateLocationRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: err.Error()})
		return
	}
	location, err := h.locationService.CreateLocation(c.Request.Context(), req)
	if err != nil {
		c.JSON(http.StatusInternalServerError, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusCreated, location)
}

// GetLocation godoc
// @Summary Get location by ID
// @Tags locations
// @Param id path string true "ID"
// @Success 200 {object} models.Location
// @Router /locations/{id} [get]
// @Security Bearer
func (h *LocationHandler) GetLocation(c *gin.Context) {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: "Invalid UUID"})
		return
	}
	location, err := h.locationService.GetLocation(c.Request.Context(), id)
	if err != nil {
		c.JSON(http.StatusNotFound, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, location)
}

// UpdateLocation godoc
// @Summary Update location
// @Tags locations
// @Param id path string true "ID"
// @Param location body models.CreateLocationRequest true "Location"
// @Success 200 {object} models.Location
// @Router /locations/{id} [put]
// @Security Bearer
func (h *LocationHandler) UpdateLocation(c *gin.Context) {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: "Invalid UUID"})
		return
	}
	var req models.CreateLocationRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: err.Error()})
		return
	}
	location, err := h.locationService.UpdateLocation(c.Request.Context(), id, req)
	if err != nil {
		c.JSON(http.StatusInternalServerError, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, location)
}

// DeleteLocation godoc
// @Summary Delete location
// @Tags locations
// @Param id path string true "ID"
// @Success 200 {object} models.SuccessResponse
// @Router /locations/{id} [delete]
// @Security Bearer
func (h *LocationHandler) DeleteLocation(c *gin.Context) {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		c.JSON(http.StatusBadRequest, models.ErrorResponse{Error: "Invalid UUID"})
		return
	}
	if err := h.locationService.DeleteLocation(c.Request.Context(), id); err != nil {
		c.JSON(http.StatusInternalServerError, models.ErrorResponse{Error: err.Error()})
		return
	}
	c.JSON(http.StatusOK, models.SuccessResponse{Success: true, Message: "Location deleted"})
}
