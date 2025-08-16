package tests

import (
	"context"
	"fmt"
	"os"
	"testing"
	"time"

	"inventory-system/internal/config"
	"inventory-system/internal/database"
)

// getTestDBConfig returns a config.DatabaseConfig for testing.
// It uses environment variables if set, otherwise defaults to local test DB.
func getTestDBConfig() config.DatabaseConfig {
	return config.DatabaseConfig{
		Host:     getenv("DB_HOST", "localhost"),
		Port:     getenvInt("DB_PORT", 5432),
		Database: getenv("DB_NAME", "inventory_db"),
		Username: getenv("DB_USER", "inventory_user"),
		Password: getenv("DB_PASSWORD", "inventory_pass"),
		SSLMode:  getenv("DB_SSLMODE", "disable"),
	}
}

func getenv(key, fallback string) string {
	if v := os.Getenv(key); v != "" {
		return v
	}
	return fallback
}

func getenvInt(key string, fallback int) int {
	if v := os.Getenv(key); v != "" {
		var i int
		_, err := fmt.Sscanf(v, "%d", &i)
		if err == nil {
			return i
		}
	}
	return fallback
}

func TestDatabase_Connection_Success(t *testing.T) {
	cfg := getTestDBConfig()
	db, err := database.Initialize(cfg)
	if err != nil {
		t.Fatalf("Expected successful DB connection, got error: %v", err)
	}
	defer db.Close()
}

func TestDatabase_Connection_Failure(t *testing.T) {
	// Use invalid credentials
	cfg := config.DatabaseConfig{
		Host:     "localhost",
		Port:     5432,
		Database: "invalid_db",
		Username: "invalid_user",
		Password: "invalid_pass",
		SSLMode:  "disable",
	}
	_, err := database.Initialize(cfg)
	if err == nil {
		t.Fatal("Expected error for invalid DB connection, got nil")
	}
}

func TestDatabase_Health_Success(t *testing.T) {
	cfg := getTestDBConfig()
	db, err := database.Initialize(cfg)
	if err != nil {
		t.Fatalf("DB connection failed: %v", err)
	}
	defer db.Close()

	if err := db.Health(); err != nil {
		t.Errorf("Expected healthy DB, got error: %v", err)
	}
}

func TestDatabase_Health_Timeout(t *testing.T) {
	cfg := getTestDBConfig()
	db, err := database.Initialize(cfg)
	if err != nil {
		t.Fatalf("DB connection failed: %v", err)
	}
	defer db.Close()

	// Simulate context timeout by using a canceled context
	ctx, cancel := context.WithCancel(context.Background())
	cancel()
	ch := make(chan error, 1)
	go func() {
		ch <- db.PingContext(ctx)
	}()
	select {
	case err := <-ch:
		if err == nil {
			t.Error("Expected error due to canceled context, got nil")
		}
	case <-time.After(2 * time.Second):
		t.Error("Health check did not return in time")
	}
}

func TestDatabase_Close_Idempotent(t *testing.T) {
	cfg := getTestDBConfig()
	db, err := database.Initialize(cfg)
	if err != nil {
		t.Fatalf("DB connection failed: %v", err)
	}
	// Close twice, should not panic or error
	if err := db.Close(); err != nil {
		t.Errorf("First close failed: %v", err)
	}
	if err := db.Close(); err != nil {
		t.Errorf("Second close failed: %v", err)
	}
}
