package tests

import (
	"os"
	"testing"

	"inventory-system/internal/config"
)

func TestConfigLoad_Defaults(t *testing.T) {
	// Clear environment variables to test defaults
	os.Clearenv()

	cfg, err := config.Load()
	if err != nil {
		t.Fatalf("Expected no error, got %v", err)
	}

	if cfg.Environment != "development" {
		t.Errorf("Expected default environment 'development', got '%s'", cfg.Environment)
	}
	if cfg.Server.Host != "0.0.0.0" {
		t.Errorf("Expected default server host '0.0.0.0', got '%s'", cfg.Server.Host)
	}
	if cfg.Server.Port != "8000" {
		t.Errorf("Expected default server port '8000', got '%s'", cfg.Server.Port)
	}
	if cfg.Database.Host != "localhost" {
		t.Errorf("Expected default DB host 'localhost', got '%s'", cfg.Database.Host)
	}
	if cfg.Database.Port != 5432 {
		t.Errorf("Expected default DB port 5432, got %d", cfg.Database.Port)
	}
	if cfg.Database.Database != "inventory_db" {
		t.Errorf("Expected default DB name 'inventory_db', got '%s'", cfg.Database.Database)
	}
	if cfg.Database.Username != "inventory_user" {
		t.Errorf("Expected default DB user 'inventory_user', got '%s'", cfg.Database.Username)
	}
	if cfg.Database.Password != "inventory_pass" {
		t.Errorf("Expected default DB password 'inventory_pass', got '%s'", cfg.Database.Password)
	}
	if cfg.Database.SSLMode != "disable" {
		t.Errorf("Expected default DB SSLMode 'disable', got '%s'", cfg.Database.SSLMode)
	}
	if cfg.JWT.AccessTokenDuration != 24 {
		t.Errorf("Expected default JWT access duration 24, got %d", cfg.JWT.AccessTokenDuration)
	}
	if cfg.JWT.RefreshTokenDuration != 168 {
		t.Errorf("Expected default JWT refresh duration 168, got %d", cfg.JWT.RefreshTokenDuration)
	}
}

func TestConfigLoad_FromEnv(t *testing.T) {
	os.Setenv("ENVIRONMENT", "production")
	os.Setenv("SERVER_HOST", "127.0.0.1")
	os.Setenv("SERVER_PORT", "9000")
	os.Setenv("DB_HOST", "dbhost")
	os.Setenv("DB_PORT", "6543")
	os.Setenv("DB_NAME", "test_db")
	os.Setenv("DB_USER", "test_user")
	os.Setenv("DB_PASSWORD", "test_pass")
	os.Setenv("DB_SSLMODE", "require")
	os.Setenv("JWT_SECRET", "supersecretkey")
	os.Setenv("JWT_ACCESS_DURATION", "12")
	os.Setenv("JWT_REFRESH_DURATION", "48")

	cfg, err := config.Load()
	if err != nil {
		t.Fatalf("Expected no error, got %v", err)
	}

	if cfg.Environment != "production" {
		t.Errorf("Expected environment 'production', got '%s'", cfg.Environment)
	}
	if cfg.Server.Host != "127.0.0.1" {
		t.Errorf("Expected server host '127.0.0.1', got '%s'", cfg.Server.Host)
	}
	if cfg.Server.Port != "9000" {
		t.Errorf("Expected server port '9000', got '%s'", cfg.Server.Port)
	}
	if cfg.Database.Host != "dbhost" {
		t.Errorf("Expected DB host 'dbhost', got '%s'", cfg.Database.Host)
	}
	if cfg.Database.Port != 6543 {
		t.Errorf("Expected DB port 6543, got %d", cfg.Database.Port)
	}
	if cfg.Database.Database != "test_db" {
		t.Errorf("Expected DB name 'test_db', got '%s'", cfg.Database.Database)
	}
	if cfg.Database.Username != "test_user" {
		t.Errorf("Expected DB user 'test_user', got '%s'", cfg.Database.Username)
	}
	if cfg.Database.Password != "test_pass" {
		t.Errorf("Expected DB password 'test_pass', got '%s'", cfg.Database.Password)
	}
	if cfg.Database.SSLMode != "require" {
		t.Errorf("Expected DB SSLMode 'require', got '%s'", cfg.Database.SSLMode)
	}
	if cfg.JWT.Secret != "supersecretkey" {
		t.Errorf("Expected JWT secret 'supersecretkey', got '%s'", cfg.JWT.Secret)
	}
	if cfg.JWT.AccessTokenDuration != 12 {
		t.Errorf("Expected JWT access duration 12, got %d", cfg.JWT.AccessTokenDuration)
	}
	if cfg.JWT.RefreshTokenDuration != 48 {
		t.Errorf("Expected JWT refresh duration 48, got %d", cfg.JWT.RefreshTokenDuration)
	}
}

func TestConfigLoad_MissingRequired(t *testing.T) {
	os.Clearenv()
	os.Setenv("DB_HOST", "")
	os.Setenv("DB_NAME", "")
	os.Setenv("DB_USER", "")
	os.Setenv("DB_PASSWORD", "")

	// Should still load defaults, so no error expected
	_, err := config.Load()
	if err != nil {
		t.Errorf("Expected no error with defaults, got %v", err)
	}
}

func TestConfigLoad_JWTSecretRequiredInProduction(t *testing.T) {
	os.Clearenv()
	os.Setenv("ENVIRONMENT", "production")
	os.Setenv("JWT_SECRET", "your-secret-key-change-in-production")

	_, err := config.Load()
	if err == nil {
		t.Errorf("Expected error when JWT secret is default in production, got nil")
	}
}

func TestConfig_ValidateDatabaseDSN(t *testing.T) {
	os.Clearenv()
	cfg, err := config.Load()
	if err != nil {
		t.Fatalf("Expected no error, got %v", err)
	}
	dsn := cfg.GetDatabaseDSN()
	expected := "host=localhost port=5432 user=inventory_user password=inventory_pass dbname=inventory_db sslmode=disable"
	if dsn != expected {
		t.Errorf("Expected DSN '%s', got '%s'", expected, dsn)
	}
}
