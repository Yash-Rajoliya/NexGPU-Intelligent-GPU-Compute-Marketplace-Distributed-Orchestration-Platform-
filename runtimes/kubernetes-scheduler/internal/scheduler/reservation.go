package scheduler

import (
	"context"
	"errors"
	"sync"
	"time"
)

type Reservation struct {
	ID         string
	WorkloadID string
	TenantID   string
	Placement  Placement
	ExpiresAt  time.Time
}

type ReservationStore struct {
	mu    sync.Mutex
	items map[string]Reservation
}

func NewReservationStore() *ReservationStore {
	return &ReservationStore{items: make(map[string]Reservation)}
}

func (s *ReservationStore) Reserve(ctx context.Context, r Reservation) error {
	if err := ctx.Err(); err != nil {
		return err
	}
	if r.ID == "" || r.WorkloadID == "" || r.TenantID == "" {
		return errors.New("reservation ID, workload ID, and tenant ID are required")
	}
	if !r.ExpiresAt.After(time.Now()) {
		return errors.New("reservation expiration must be in the future")
	}
	s.mu.Lock()
	defer s.mu.Unlock()
	if _, exists := s.items[r.ID]; exists {
		return errors.New("reservation already exists")
	}
	s.items[r.ID] = r
	return nil
}

func (s *ReservationStore) Get(id string) (Reservation, bool) {
	s.mu.Lock()
	defer s.mu.Unlock()
	r, ok := s.items[id]
	if ok && !r.ExpiresAt.After(time.Now()) {
		delete(s.items, id)
		return Reservation{}, false
	}
	return r, ok
}

func (s *ReservationStore) Release(id string) {
	s.mu.Lock()
	defer s.mu.Unlock()
	delete(s.items, id)
}