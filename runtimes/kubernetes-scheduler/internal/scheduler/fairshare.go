package scheduler

import (
	"errors"
	"math"
	"sync"
)

type TenantShare struct {
	TenantID       string
	Weight         float64
	RunningGPU     float64
	ReservedGPU    float64
}

type FairShare struct {
	mu     sync.RWMutex
	shares map[string]TenantShare
}

func NewFairShare() *FairShare {
	return &FairShare{shares: make(map[string]TenantShare)}
}

func (f *FairShare) Set(share TenantShare) error {
	if share.TenantID == "" || share.Weight <= 0 || math.IsNaN(share.Weight) || math.IsInf(share.Weight, 0) {
		return errors.New("tenant ID and positive finite weight are required")
	}
	if share.RunningGPU < 0 || share.ReservedGPU < 0 {
		return errors.New("GPU usage cannot be negative")
	}
	f.mu.Lock()
	defer f.mu.Unlock()
	f.shares[share.TenantID] = share
	return nil
}

func (f *FairShare) Score(tenantID string) float64 {
	f.mu.RLock()
	defer f.mu.RUnlock()
	s, ok := f.shares[tenantID]
	if !ok {
		return 1
	}
	return s.Weight / (1 + s.RunningGPU + s.ReservedGPU)
}