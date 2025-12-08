package services

import (
	"context"

	"inventory-system/internal/models"
	"inventory-system/internal/repositories"

	"github.com/google/uuid"
)

type LocationService interface {
	CreateLocation(ctx context.Context, req models.CreateLocationRequest) (*models.Location, error)
	GetLocation(ctx context.Context, id uuid.UUID) (*models.Location, error)
	GetLocations(ctx context.Context) ([]models.Location, error)
	UpdateLocation(ctx context.Context, id uuid.UUID, req models.CreateLocationRequest) (*models.Location, error)
	DeleteLocation(ctx context.Context, id uuid.UUID) error
}

type locationService struct {
	locationRepo repositories.LocationRepository
}

func NewLocationService(locationRepo repositories.LocationRepository) LocationService {
	return &locationService{locationRepo: locationRepo}
}

func (s *locationService) CreateLocation(ctx context.Context, req models.CreateLocationRequest) (*models.Location, error) {
	location := &models.Location{
		Name:     req.Name,
		Address:  req.Address,
		City:     req.City,
		State:    req.State,
		ZipCode:  req.ZipCode,
		Type:     req.Type,
		IsActive: req.IsActive,
	}

	if err := s.locationRepo.Create(ctx, location); err != nil {
		return nil, err
	}

	return location, nil
}

func (s *locationService) GetLocation(ctx context.Context, id uuid.UUID) (*models.Location, error) {
	return s.locationRepo.GetByID(ctx, id)
}

func (s *locationService) GetLocations(ctx context.Context) ([]models.Location, error) {
	return s.locationRepo.GetAll(ctx)
}

func (s *locationService) UpdateLocation(ctx context.Context, id uuid.UUID, req models.CreateLocationRequest) (*models.Location, error) {
	location, err := s.locationRepo.GetByID(ctx, id)
	if err != nil {
		return nil, err
	}

	location.Name = req.Name
	location.Address = req.Address
	location.City = req.City
	location.State = req.State
	location.ZipCode = req.ZipCode
	location.Type = req.Type
	location.IsActive = req.IsActive

	if err := s.locationRepo.Update(ctx, location); err != nil {
		return nil, err
	}

	return location, nil
}

func (s *locationService) DeleteLocation(ctx context.Context, id uuid.UUID) error {
	return s.locationRepo.Delete(ctx, id)
}
