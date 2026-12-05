package plugins

import (
	"errors"
	"fmt"
	"math"
	"strings"

	"dgcm/kubernetes-scheduler/internal/scheduler"
)

type FilterPlugin struct {
	cfg scheduler.Config
}

func NewFilter(cfg scheduler.Config) *FilterPlugin {
	return &FilterPlugin{cfg: cfg}
}

func (f *FilterPlugin) Check(w scheduler.Workload, c scheduler.Candidate) error {
	if c.Health != "HEALTHY" {
		return errors.New("candidate is not healthy")
	}
	if c.ProviderID == "" || c.ClusterID == "" || c.NodeID == "" {
		return errors.New("candidate identity is incomplete")
	}
	if c.GPUFree < w.GPUCount ||
		c.GPUMemoryFreeMiB < w.GPUMemoryMiB ||
		c.CPUFreeMilli < w.CPURequestMilli ||
		c.MemoryFreeMiB < w.MemoryRequestMiB {
		return errors.New("candidate lacks requested resources")
	}
	if w.Region != "" && !strings.EqualFold(w.Region, c.Region) {
		return errors.New("candidate is outside requested region")
	}
	if w.MaxHourlyCost > 0 && c.HourlyCost > w.MaxHourlyCost {
		return errors.New("candidate exceeds maximum hourly cost")
	}
	if c.Spot && (!f.cfg.EnableSpot || !w.SpotAllowed) {
		return errors.New("spot capacity is not permitted")
	}
	for key, expected := range w.RequiredLabels {
		if c.Labels[key] != expected {
			return fmt.Errorf("required label %q does not match", key)
		}
	}
	if math.IsNaN(c.HourlyCost) || math.IsInf(c.HourlyCost, 0) || c.HourlyCost < 0 {
		return errors.New("candidate has invalid hourly cost")
	}
	return nil
}