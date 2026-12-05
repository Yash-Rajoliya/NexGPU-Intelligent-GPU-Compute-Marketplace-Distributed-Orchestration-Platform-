package security

import (
	"errors"
	"strings"
)

type WorkloadPolicy struct {
	AllowPrivileged bool     `json:"allow_privileged"`
	AllowHostNetwork bool    `json:"allow_host_network"`
	MaxGPUsPerJob   int      `json:"max_gpus_per_job"`
	AllowedRuntimes []string `json:"allowed_runtimes"`
}

func DefaultWorkloadPolicy() WorkloadPolicy {
	return WorkloadPolicy{
		AllowPrivileged:  false,
		AllowHostNetwork: false,
		MaxGPUsPerJob:    8,
		AllowedRuntimes:  []string{"containerd", "docker"},
	}
}

func (p WorkloadPolicy) Validate(runtimeName string, requestedGPUs int, privileged, hostNetwork bool) error {
	if requestedGPUs <= 0 {
		return errors.New("requestedGPUs must be positive")
	}
	if p.MaxGPUsPerJob > 0 && requestedGPUs > p.MaxGPUsPerJob {
		return errors.New("requestedGPUs exceeds policy maximum")
	}
	if privileged && !p.AllowPrivileged {
		return errors.New("privileged containers are prohibited by policy")
	}
	if hostNetwork && !p.AllowHostNetwork {
		return errors.New("host network is prohibited by policy")
	}
	if len(p.AllowedRuntimes) > 0 && runtimeName != "" {
		norm := strings.ToLower(strings.TrimSpace(runtimeName))
		allowed := false
		for _, r := range p.AllowedRuntimes {
			if strings.ToLower(r) == norm {
				allowed = true
				break
			}
		}
		if !allowed {
			return errors.New("container runtime is not allowed by policy")
		}
	}
	return nil
}