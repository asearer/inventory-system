package models

import (
	"time"

	"github.com/google/uuid"
)

// User represents a system user
type User struct {
	ID           uuid.UUID  `json:"id" db:"id"`
	Username     string     `json:"username" db:"username"`
	Email        string     `json:"email" db:"email"`
	PasswordHash string     `json:"-" db:"password_hash"`
	FirstName    *string    `json:"first_name" db:"first_name"`
	LastName     *string    `json:"last_name" db:"last_name"`
	Role         string     `json:"role" db:"role"`
	IsActive     bool       `json:"is_active" db:"is_active"`
	LastLogin    *time.Time `json:"last_login" db:"last_login"`
	CreatedAt    time.Time  `json:"created_at" db:"created_at"`
	UpdatedAt    time.Time  `json:"updated_at" db:"updated_at"`
}

// Category represents a product category
type Category struct {
	ID          uuid.UUID `json:"id" db:"id"`
	Name        string    `json:"name" db:"name"`
	Description *string   `json:"description" db:"description"`
	CreatedAt   time.Time `json:"created_at" db:"created_at"`
	UpdatedAt   time.Time `json:"updated_at" db:"updated_at"`
}

// Supplier represents a product supplier
type Supplier struct {
	ID            uuid.UUID `json:"id" db:"id"`
	Name          string    `json:"name" db:"name"`
	ContactPerson *string   `json:"contact_person" db:"contact_person"`
	Email         *string   `json:"email" db:"email"`
	Phone         *string   `json:"phone" db:"phone"`
	Address       *string   `json:"address" db:"address"`
	City          *string   `json:"city" db:"city"`
	State         *string   `json:"state" db:"state"`
	ZipCode       *string   `json:"zip_code" db:"zip_code"`
	Country       string    `json:"country" db:"country"`
	CreatedAt     time.Time `json:"created_at" db:"created_at"`
	UpdatedAt     time.Time `json:"updated_at" db:"updated_at"`
}

// Location represents a warehouse, store, or distribution center
type Location struct {
	ID        uuid.UUID `json:"id" db:"id"`
	Name      string    `json:"name" db:"name"`
	Address   *string   `json:"address" db:"address"`
	City      *string   `json:"city" db:"city"`
	State     *string   `json:"state" db:"state"`
	ZipCode   *string   `json:"zip_code" db:"zip_code"`
	Type      string    `json:"type" db:"type"`
	IsActive  bool      `json:"is_active" db:"is_active"`
	CreatedAt time.Time `json:"created_at" db:"created_at"`
	UpdatedAt time.Time `json:"updated_at" db:"updated_at"`
}

// Product represents a product in the inventory
type Product struct {
	ID              uuid.UUID  `json:"id" db:"id"`
	SKU             string     `json:"sku" db:"sku"`
	Name            string     `json:"name" db:"name"`
	Description     *string    `json:"description" db:"description"`
	CategoryID      *uuid.UUID `json:"category_id" db:"category_id"`
	SupplierID      *uuid.UUID `json:"supplier_id" db:"supplier_id"`
	UnitPrice       float64    `json:"unit_price" db:"unit_price"`
	CostPrice       float64    `json:"cost_price" db:"cost_price"`
	UnitOfMeasure   string     `json:"unit_of_measure" db:"unit_of_measure"`
	ReorderLevel    int        `json:"reorder_level" db:"reorder_level"`
	ReorderQuantity int        `json:"reorder_quantity" db:"reorder_quantity"`
	IsActive        bool       `json:"is_active" db:"is_active"`
	Barcode         *string    `json:"barcode" db:"barcode"`
	Weight          *float64   `json:"weight" db:"weight"`
	Dimensions      *string    `json:"dimensions" db:"dimensions"`
	CreatedAt       time.Time  `json:"created_at" db:"created_at"`
	UpdatedAt       time.Time  `json:"updated_at" db:"updated_at"`

	// Joined fields
	CategoryName *string `json:"category_name,omitempty" db:"category_name"`
	SupplierName *string `json:"supplier_name,omitempty" db:"supplier_name"`
}

// Inventory represents stock levels at different locations
type Inventory struct {
	ID                uuid.UUID  `json:"id" db:"id"`
	ProductID         uuid.UUID  `json:"product_id" db:"product_id"`
	LocationID        uuid.UUID  `json:"location_id" db:"location_id"`
	QuantityOnHand    int        `json:"quantity_on_hand" db:"quantity_on_hand"`
	QuantityReserved  int        `json:"quantity_reserved" db:"quantity_reserved"`
	QuantityAvailable int        `json:"quantity_available" db:"quantity_available"`
	LastCountedAt     *time.Time `json:"last_counted_at" db:"last_counted_at"`
	CreatedAt         time.Time  `json:"created_at" db:"created_at"`
	UpdatedAt         time.Time  `json:"updated_at" db:"updated_at"`

	// Joined fields
	ProductName  *string `json:"product_name,omitempty" db:"product_name"`
	ProductSKU   *string `json:"product_sku,omitempty" db:"product_sku"`
	LocationName *string `json:"location_name,omitempty" db:"location_name"`
}

// StockMovement represents inventory movements for audit trail
type StockMovement struct {
	ID              uuid.UUID `json:"id" db:"id"`
	ProductID       uuid.UUID `json:"product_id" db:"product_id"`
	LocationID      uuid.UUID `json:"location_id" db:"location_id"`
	MovementType    string    `json:"movement_type" db:"movement_type"`
	Quantity        int       `json:"quantity" db:"quantity"`
	ReferenceNumber *string   `json:"reference_number" db:"reference_number"`
	Notes           *string   `json:"notes" db:"notes"`
	CreatedBy       *string   `json:"created_by" db:"created_by"`
	CreatedAt       time.Time `json:"created_at" db:"created_at"`

	// Joined fields
	ProductName  *string `json:"product_name,omitempty" db:"product_name"`
	ProductSKU   *string `json:"product_sku,omitempty" db:"product_sku"`
	LocationName *string `json:"location_name,omitempty" db:"location_name"`
}

// PurchaseOrder represents a purchase order
type PurchaseOrder struct {
	ID           uuid.UUID  `json:"id" db:"id"`
	PONumber     string     `json:"po_number" db:"po_number"`
	SupplierID   uuid.UUID  `json:"supplier_id" db:"supplier_id"`
	LocationID   uuid.UUID  `json:"location_id" db:"location_id"`
	Status       string     `json:"status" db:"status"`
	OrderDate    time.Time  `json:"order_date" db:"order_date"`
	ExpectedDate *time.Time `json:"expected_date" db:"expected_date"`
	ReceivedDate *time.Time `json:"received_date" db:"received_date"`
	TotalAmount  float64    `json:"total_amount" db:"total_amount"`
	Notes        *string    `json:"notes" db:"notes"`
	CreatedBy    *string    `json:"created_by" db:"created_by"`
	CreatedAt    time.Time  `json:"created_at" db:"created_at"`
	UpdatedAt    time.Time  `json:"updated_at" db:"updated_at"`

	// Joined fields
	SupplierName *string `json:"supplier_name,omitempty" db:"supplier_name"`
	LocationName *string `json:"location_name,omitempty" db:"location_name"`

	// Related data
	Items []PurchaseOrderItem `json:"items,omitempty"`
}

// PurchaseOrderItem represents an item in a purchase order
type PurchaseOrderItem struct {
	ID               uuid.UUID `json:"id" db:"id"`
	PurchaseOrderID  uuid.UUID `json:"purchase_order_id" db:"purchase_order_id"`
	ProductID        uuid.UUID `json:"product_id" db:"product_id"`
	QuantityOrdered  int       `json:"quantity_ordered" db:"quantity_ordered"`
	QuantityReceived int       `json:"quantity_received" db:"quantity_received"`
	UnitPrice        float64   `json:"unit_price" db:"unit_price"`
	TotalPrice       float64   `json:"total_price" db:"total_price"`
	CreatedAt        time.Time `json:"created_at" db:"created_at"`

	// Joined fields
	ProductName *string `json:"product_name,omitempty" db:"product_name"`
	ProductSKU  *string `json:"product_sku,omitempty" db:"product_sku"`
}

// DTOs (Data Transfer Objects) for API requests and responses

// LoginRequest represents a login request
type LoginRequest struct {
	Username string `json:"username" binding:"required"`
	Password string `json:"password" binding:"required"`
}

// RegisterRequest represents a user registration request
type RegisterRequest struct {
	Username  string  `json:"username" binding:"required,min=3,max=50"`
	Email     string  `json:"email" binding:"required,email"`
	Password  string  `json:"password" binding:"required,min=6"`
	FirstName *string `json:"first_name"`
	LastName  *string `json:"last_name"`
	Role      string  `json:"role"`
}

// AuthResponse represents an authentication response
type AuthResponse struct {
	User         User   `json:"user"`
	AccessToken  string `json:"access_token"`
	RefreshToken string `json:"refresh_token"`
	ExpiresAt    int64  `json:"expires_at"`
}

// CreateCategoryRequest represents a request to create a category
type CreateCategoryRequest struct {
	Name        string  `json:"name" binding:"required,max=100"`
	Description *string `json:"description"`
}

// CreateSupplierRequest represents a request to create a supplier
type CreateSupplierRequest struct {
	Name          string  `json:"name" binding:"required,max=200"`
	ContactPerson *string `json:"contact_person"`
	Email         *string `json:"email" binding:"omitempty,email"`
	Phone         *string `json:"phone"`
	Address       *string `json:"address"`
	City          *string `json:"city"`
	State         *string `json:"state"`
	ZipCode       *string `json:"zip_code"`
	Country       string  `json:"country"`
}

// CreateLocationRequest represents a request to create a location
type CreateLocationRequest struct {
	Name     string  `json:"name" binding:"required,max=200"`
	Address  *string `json:"address"`
	City     *string `json:"city"`
	State    *string `json:"state"`
	ZipCode  *string `json:"zip_code"`
	Type     string  `json:"type" binding:"required"`
	IsActive bool    `json:"is_active"`
}

// CreateProductRequest represents a request to create a product
type CreateProductRequest struct {
	SKU             string     `json:"sku" binding:"required,max=100"`
	Name            string     `json:"name" binding:"required,max=200"`
	Description     *string    `json:"description"`
	CategoryID      *uuid.UUID `json:"category_id"`
	SupplierID      *uuid.UUID `json:"supplier_id"`
	UnitPrice       float64    `json:"unit_price" binding:"min=0"`
	CostPrice       float64    `json:"cost_price" binding:"min=0"`
	UnitOfMeasure   string     `json:"unit_of_measure"`
	ReorderLevel    int        `json:"reorder_level" binding:"min=0"`
	ReorderQuantity int        `json:"reorder_quantity" binding:"min=0"`
	Barcode         *string    `json:"barcode"`
	Weight          *float64   `json:"weight"`
	Dimensions      *string    `json:"dimensions"`
}

// StockAdjustmentRequest represents a request to adjust stock
type StockAdjustmentRequest struct {
	ProductID       uuid.UUID `json:"product_id" binding:"required"`
	LocationID      uuid.UUID `json:"location_id" binding:"required"`
	Quantity        int       `json:"quantity" binding:"required"`
	MovementType    string    `json:"movement_type" binding:"required"`
	ReferenceNumber *string   `json:"reference_number"`
	Notes           *string   `json:"notes"`
}

// StockTransferRequest represents a request to transfer stock between locations
type StockTransferRequest struct {
	ProductID       uuid.UUID `json:"product_id" binding:"required"`
	FromLocationID  uuid.UUID `json:"from_location_id" binding:"required"`
	ToLocationID    uuid.UUID `json:"to_location_id" binding:"required"`
	Quantity        int       `json:"quantity" binding:"required,min=1"`
	ReferenceNumber *string   `json:"reference_number"`
	Notes           *string   `json:"notes"`
}

// CreatePurchaseOrderRequest represents a request to create a purchase order
type CreatePurchaseOrderRequest struct {
	SupplierID   uuid.UUID                        `json:"supplier_id" binding:"required"`
	LocationID   uuid.UUID                        `json:"location_id" binding:"required"`
	OrderDate    time.Time                        `json:"order_date"`
	ExpectedDate *time.Time                       `json:"expected_date"`
	Notes        *string                          `json:"notes"`
	Items        []CreatePurchaseOrderItemRequest `json:"items" binding:"required,min=1"`
}

// CreatePurchaseOrderItemRequest represents an item in a purchase order creation request
type CreatePurchaseOrderItemRequest struct {
	ProductID       uuid.UUID `json:"product_id" binding:"required"`
	QuantityOrdered int       `json:"quantity_ordered" binding:"required,min=1"`
	UnitPrice       float64   `json:"unit_price" binding:"required,min=0"`
}

// ReceivePurchaseOrderRequest represents a request to receive a purchase order
type ReceivePurchaseOrderRequest struct {
	ReceivedDate time.Time                         `json:"received_date"`
	Items        []ReceivePurchaseOrderItemRequest `json:"items" binding:"required,min=1"`
	Notes        *string                           `json:"notes"`
}

// ReceivePurchaseOrderItemRequest represents an item being received
type ReceivePurchaseOrderItemRequest struct {
	ID               uuid.UUID `json:"id" binding:"required"`
	QuantityReceived int       `json:"quantity_received" binding:"required,min=0"`
}

// PaginationRequest represents pagination parameters
type PaginationRequest struct {
	Page     int `form:"page,default=1" binding:"min=1"`
	PageSize int `form:"page_size,default=20" binding:"min=1,max=100"`
}

// PaginatedResponse represents a paginated response
type PaginatedResponse struct {
	Data       interface{} `json:"data"`
	Page       int         `json:"page"`
	PageSize   int         `json:"page_size"`
	Total      int64       `json:"total"`
	TotalPages int         `json:"total_pages"`
}

// SearchRequest represents a search request
type SearchRequest struct {
	Query    string `form:"q"`
	Category string `form:"category"`
	Supplier string `form:"supplier"`
	Location string `form:"location"`
	Status   string `form:"status"`
	PaginationRequest
}

// LowStockAlert represents a low stock alert
type LowStockAlert struct {
	ProductID         uuid.UUID `json:"product_id" db:"product_id"`
	SKU               string    `json:"sku" db:"sku"`
	ProductName       string    `json:"product_name" db:"product_name"`
	CategoryName      *string   `json:"category_name" db:"category_name"`
	LocationName      string    `json:"location_name" db:"location_name"`
	QuantityAvailable int       `json:"quantity_available" db:"quantity_available"`
	ReorderLevel      int       `json:"reorder_level" db:"reorder_level"`
	SupplierName      *string   `json:"supplier_name" db:"supplier_name"`
	SupplierEmail     *string   `json:"supplier_email" db:"supplier_email"`
}

// InventorySummary represents inventory summary data
type InventorySummary struct {
	ProductID              uuid.UUID `json:"product_id" db:"product_id"`
	SKU                    string    `json:"sku" db:"sku"`
	ProductName            string    `json:"product_name" db:"product_name"`
	UnitPrice              float64   `json:"unit_price" db:"unit_price"`
	CostPrice              float64   `json:"cost_price" db:"cost_price"`
	CategoryName           *string   `json:"category_name" db:"category_name"`
	SupplierName           *string   `json:"supplier_name" db:"supplier_name"`
	TotalQuantityOnHand    int       `json:"total_quantity_on_hand" db:"total_quantity_on_hand"`
	TotalQuantityReserved  int       `json:"total_quantity_reserved" db:"total_quantity_reserved"`
	TotalQuantityAvailable int       `json:"total_quantity_available" db:"total_quantity_available"`
	TotalInventoryValue    float64   `json:"total_inventory_value" db:"total_inventory_value"`
}

// ErrorResponse represents an error response
type ErrorResponse struct {
	Error   string      `json:"error"`
	Message string      `json:"message,omitempty"`
	Details interface{} `json:"details,omitempty"`
}

// SuccessResponse represents a success response
type SuccessResponse struct {
	Success bool        `json:"success"`
	Message string      `json:"message,omitempty"`
	Data    interface{} `json:"data,omitempty"`
}
