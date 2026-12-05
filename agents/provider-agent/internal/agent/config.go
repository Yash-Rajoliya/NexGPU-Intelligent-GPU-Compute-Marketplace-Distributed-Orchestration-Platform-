
package agent

import (
	"fmt"
	"os"
	"strconv"
	"strings"
	"time"
)

type Config struct {
	AgentID             string
	ProviderID          string
	ClusterID           string
	Region              string
	APIBaseURL          string
	IdentityBaseURL     string
	CapacityBaseURL     string
	WorkloadBaseURL     string
	CheckpointBaseURL   string
	AgentToken          string
	RegistrationToken   string
	HeartbeatInterval   time.Duration
	DiscoveryInterval   time.Duration
	HealthInterval      time.Duration
	HTTPTimeout         time.Duration
	ShutdownTimeout     time.Duration
	MaxConcurrentTasks  int
	MaxCheckpointBytes  int64
	MetricsAddress      string
	NodeName            string
	WorkloadRoot        string
	CheckpointRoot      string
	RequireTLS           bool
	AllowPrivilegedTasks bool
}

func LoadConfig() (Config, error) {
	cfg := Config{
		AgentID:              os.Getenv("DGCM_AGENT_ID"),
		ProviderID:           os.Getenv("DGCM_PROVIDER_ID"),
		ClusterID:            os.Getenv("DGCM_CLUSTER_ID"),
		Region:               os.Getenv("DGCM_REGION"),
		APIBaseURL:           strings.TrimRight(os.Getenv("DGCM_API_BASE_URL"), "/"),
		IdentityBaseURL:      strings.TrimRight(os.Getenv("DGCM_IDENTITY_URL"), "/"),
		CapacityBaseURL:      strings.TrimRight(os.Getenv("DGCM_CAPACITY_URL"), "/"),
		WorkloadBaseURL:      strings.TrimRight(os.Getenv("DGCM_WORKLOAD_URL"), "/"),
		CheckpointBaseURL:    strings.TrimRight(os.Getenv("DGCM_CHECKPOINT_URL"), "/"),
		AgentToken:           os.Getenv("DGCM_AGENT_TOKEN"),
		RegistrationToken:    os.Getenv("DGCM_REGISTRATION_TOKEN"),
		MetricsAddress:       envOr("DGCM_METRICS_ADDRESS", "127.0.0.1:9090"),
		NodeName:             envOr("DGCM_NODE_NAME", hostname()),
		WorkloadRoot:         envOr("DGCM_WORKLOAD_ROOT", "/var/lib/dgcm/workloads"),
		CheckpointRoot:       envOr("DGCM_CHECKPOINT_ROOT", "/var/lib/dgcm/checkpoints"),
		RequireTLS:            envOr("DGCM_REQUIRE_TLS", "true") == "true",
		AllowPrivilegedTasks: envOr("DGCM_ALLOW_PRIVILEGED_TASKS", "false") == "true",
		MaxConcurrentTasks:   4,
		MaxCheckpointBytes:   20 << 30,
	}

	var err error
	if cfg.HeartbeatInterval, err = durationEnv("DGCM_HEARTBEAT_INTERVAL", 15*time.Second); err != nil {
		return Config{}, err
	}
	if cfg.DiscoveryInterval, err = durationEnv("DGCM_DISCOVERY_INTERVAL", time.Minute); err != nil {
		return Config{}, err
	}
	if cfg.HealthInterval, err = durationEnv("DGCM_HEALTH_INTERVAL", 30*time.Second); err != nil {
		return Config{}, err
	}
	if cfg.HTTPTimeout, err = durationEnv("DGCM_HTTP_TIMEOUT", 10*time.Second); err != nil {
		return Config{}, err
	}
	if cfg.ShutdownTimeout, err = durationEnv("DGCM_SHUTDOWN_TIMEOUT", 15*time.Second); err != nil {
		return Config{}, err
	}
	if cfg.MaxConcurrentTasks, err = intEnv("DGCM_MAX_CONCURRENT_TASKS", cfg.MaxConcurrentTasks); err != nil {
		return Config{}, err
	}
	if cfg.MaxCheckpointBytes, err = int64Env("DGCM_MAX_CHECKPOINT_BYTES", cfg.MaxCheckpointBytes); err != nil {
		return Config{}, err
	}

	if cfg.AgentID == "" || cfg.ProviderID == "" || cfg.ClusterID == "" {
		return Config{}, fmt.Errorf("DGCM_AGENT_ID, DGCM_PROVIDER_ID and DGCM_CLUSTER_ID are required")
	}
	if cfg.IdentityBaseURL == "" || cfg.CapacityBaseURL == "" || cfg.WorkloadBaseURL == "" {
		return Config{}, fmt.Errorf("identity, capacity and workload service URLs are required")
	}
	if cfg.AgentToken == "" {
		return Config{}, fmt.Errorf("DGCM_AGENT_TOKEN is required")
	}
	if cfg.HeartbeatInterval <= 0 || cfg.DiscoveryInterval <= 0 || cfg.HealthInterval <= 0 {
		return Config{}, fmt.Errorf("intervals must be positive")
	}
	if cfg.HTTPTimeout <= 0 || cfg.ShutdownTimeout <= 0 {
		return Config{}, fmt.Errorf("timeouts must be positive")
	}
	if cfg.MaxConcurrentTasks < 1 || cfg.MaxCheckpointBytes < 1 {
		return Config{}, fmt.Errorf("task and checkpoint limits must be positive")
	}
	if cfg.RequireTLS {
		for name, url := range map[string]string{
			"identity": cfg.IdentityBaseURL,
			"capacity": cfg.CapacityBaseURL,
			"workload": cfg.WorkloadBaseURL,
		} {
			if !strings.HasPrefix(url, "https://") {
				return Config{}, fmt.Errorf("%s URL must use HTTPS", name)
			}
		}
	}

	return cfg, nil
}

func envOr(key, fallback string) string {
	if value := os.Getenv(key); value != "" {
		return value
	}
	return fallback
}

func durationEnv(key string, fallback time.Duration) (time.Duration, error) {
	value := os.Getenv(key)
	if value == "" {
		return fallback, nil
	}
	d, err := time.ParseDuration(value)
	if err != nil {
		return 0, fmt.Errorf("%s: %w", key, err)
	}
	return d, nil
}

func intEnv(key string, fallback int) (int, error) {
	value := os.Getenv(key)
	if value == "" {
		return fallback, nil
	}
	result, err := strconv.Atoi(value)
	if err != nil {
		return 0, fmt.Errorf("%s must be an integer: %w", key, err)
	}
	return result, nil
}

func int64Env(key string, fallback int64) (int64, error) {
	value := os.Getenv(key)
	if value == "" {
		return fallback, nil
	}
	result, err := strconv.ParseInt(value, 10, 64)
	if err != nil {
		return 0, fmt.Errorf("%s must be an integer: %w", key, err)
	}
	return result, nil
}

func hostname() string {
	name, err := os.Hostname()
	if err != nil || name == "" {
		return "unknown-node"
	}
	return name
}
