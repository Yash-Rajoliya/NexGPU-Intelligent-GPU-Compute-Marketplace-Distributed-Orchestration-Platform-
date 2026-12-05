package config

import (
	"os"
	"strconv"
	"strings"
	"time"
)

type Config struct {
	NodeID                 string
	ClusterID              string
	ControlPlaneURL        string
	SchedulerURL           string
	CapacityURL            string
	CheckpointURL          string
	LogLevel               string
	HeartbeatInterval      time.Duration
	HeartbeatBaseBackoff   time.Duration
	HeartbeatMaxBackoff    time.Duration
	RegisterMaxRetries     int
	RegisterBaseBackoff    time.Duration
	RegisterMaxBackoff     time.Duration
	StaleHealthThreshold   time.Duration
	RequestTimeout         time.Duration
}

func DefaultConfig() Config {
	return Config{
		NodeID:                 envOrDefault("DGCM_NODE_ID", "provider-node-01"),
		ClusterID:              envOrDefault("DGCM_CLUSTER_ID", "dgcm-cluster-01"),
		ControlPlaneURL:        strings.TrimRight(envOrDefault("DGCM_CONTROL_PLANE_URL", ""), "/"),
		SchedulerURL:           strings.TrimRight(envOrDefault("DGCM_SCHEDULER_URL", ""), "/"),
		CapacityURL:            strings.TrimRight(envOrDefault("DGCM_CAPACITY_URL", ""), "/"),
		CheckpointURL:          strings.TrimRight(envOrDefault("DGCM_CHECKPOINT_URL", ""), "/"),
		LogLevel:               envOrDefault("DGCM_LOG_LEVEL", "INFO"),
		HeartbeatInterval:      envDuration("DGCM_HEARTBEAT_INTERVAL", 5*time.Second),
		HeartbeatBaseBackoff:   envDuration("DGCM_HEARTBEAT_BASE_BACKOFF", 100*time.Millisecond),
		HeartbeatMaxBackoff:    envDuration("DGCM_HEARTBEAT_MAX_BACKOFF", 5*time.Second),
		RegisterMaxRetries:     envInt("DGCM_REGISTER_MAX_RETRIES", 5),
		RegisterBaseBackoff:    envDuration("DGCM_REGISTER_BASE_BACKOFF", 100*time.Millisecond),
		RegisterMaxBackoff:     envDuration("DGCM_REGISTER_MAX_BACKOFF", 3*time.Second),
		StaleHealthThreshold:   envDuration("DGCM_STALE_HEALTH_THRESHOLD", 15*time.Second),
		RequestTimeout:         envDuration("DGCM_REQUEST_TIMEOUT", 5*time.Second),
	}
}

func envOrDefault(key, fallback string) string {
	val := strings.TrimSpace(os.Getenv(key))
	if val == "" {
		return fallback
	}
	return val
}

func envInt(key string, fallback int) int {
	val := strings.TrimSpace(os.Getenv(key))
	if val == "" {
		return fallback
	}
	parsed, err := strconv.Atoi(val)
	if err != nil {
		return fallback
	}
	return parsed
}

func envDuration(key string, fallback time.Duration) time.Duration {
	val := strings.TrimSpace(os.Getenv(key))
	if val == "" {
		return fallback
	}
	if d, err := time.ParseDuration(val); err == nil {
		return d
	}
	if ms, err := strconv.Atoi(val); err == nil && ms > 0 {
		return time.Duration(ms) * time.Millisecond
	}
	return fallback
}