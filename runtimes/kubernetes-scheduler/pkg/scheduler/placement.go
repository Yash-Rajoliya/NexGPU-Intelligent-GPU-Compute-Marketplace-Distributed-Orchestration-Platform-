package scheduler

import "time"

type GPUCandidate struct {
	Index           int       `json:"index"`
	UUID            string    `json:"uuid"`
	Model           string    `json:"model"`
	VRAMTotalMB     int64     `json:"vram_total_mb"`
	VRAMFreeMB      int64     `json:"vram_free_mb"`
	UtilizationPct  float64   `json:"utilization_pct"`
	TemperatureC    float64   `json:"temperature_c"`
	ECCErrors       int64     `json:"ecc_errors"`
	HealthScore     float64   `json:"health_score"`
	NVLinkGroup     string    `json:"nvlink_group"`
	HourlyCostUSD   float64   `json:"hourly_cost_usd"`
	Allocated       bool      `json:"allocated"`
}

type NodeCandidate struct {
	Name            string         `json:"name"`
	Zone            string         `json:"zone"`
	TenantID        string         `json:"tenant_id"`
	DedicatedTenant bool           `json:"dedicated_tenant"`
	Taints          []string       `json:"taints"`
	CPUAllocatable  int64          `json:"cpu_allocatable"`
	CPUUsed         int64          `json:"cpu_used"`
	MemAllocatable  int64          `json:"mem_allocatable_mb"`
	MemUsed         int64          `json:"mem_used_mb"`
	GPUs            []GPUCandidate `json:"gpus"`
}

type WorkloadSpec struct {
	WorkloadID         string            `json:"workload_id"`
	Namespace          string            `json:"namespace"`
	TenantID           string            `json:"tenant_id"`
	Priority           int               `json:"priority"`
	SubmittedAt        time.Time         `json:"submitted_at"`
	GPUCount           int               `json:"gpu_count"`
	MinVRAMPerGPUMB    int64             `json:"min_vram_per_gpu_mb"`
	GPUModelPreference string            `json:"gpu_model_preference"`
	RequireNVLink      bool              `json:"require_nvlink"`
	MaxHourlyCostUSD   float64           `json:"max_hourly_cost_usd"`
	RequireIsolation   bool              `json:"require_isolation"`
	Labels             map[string]string `json:"labels"`
}

type PlacementDecision struct {
	WorkloadID      string    `json:"workload_id"`
	NodeName        string    `json:"node_name"`
	SelectedGPUIdx  []int     `json:"selected_gpu_indices"`
	SelectedGPUUUID []string  `json:"selected_gpu_uuids"`
	Score           float64   `json:"score"`
	EstimatedCostHr float64   `json:"estimated_cost_per_hour"`
	Reason          string    `json:"reason"`
	BoundAt         time.Time `json:"bound_at"`
}