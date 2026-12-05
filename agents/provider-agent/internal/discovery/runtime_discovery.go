package discovery

import (
	"context"
	"os/exec"
	"strings"
	"time"
)

type RuntimeInfo struct {
	ContainerRuntime string    `json:"container_runtime"`
	RuntimeVersion   string    `json:"runtime_version"`
	NVIDIACTRuntime  bool      `json:"nvidia_ct_runtime"`
	DockerAvailable  bool      `json:"docker_available"`
	ContainerdAvail  bool      `json:"containerd_available"`
	DiscoveredAt     time.Time `json:"discovered_at"`
}

type RuntimeDiscoverer struct {
	LookPath   func(string) (string, error)
	RunCommand func(ctx context.Context, name string, args ...string) ([]byte, error)
}

func NewRuntimeDiscoverer() *RuntimeDiscoverer {
	return &RuntimeDiscoverer{
		LookPath: exec.LookPath,
		RunCommand: func(ctx context.Context, name string, args ...string) ([]byte, error) {
			return exec.CommandContext(ctx, name, args...).Output()
		},
	}
}

func (d *RuntimeDiscoverer) Discover(ctx context.Context) (*RuntimeInfo, error) {
	cmdCtx, cancel := context.WithTimeout(ctx, 3*time.Second)
	defer cancel()

	lookPath := d.LookPath
	if lookPath == nil {
		lookPath = exec.LookPath
	}
	runCmd := d.RunCommand
	if runCmd == nil {
		runCmd = func(c context.Context, name string, args ...string) ([]byte, error) {
			return exec.CommandContext(c, name, args...).Output()
		}
	}

	_, containerdErr := lookPath("containerd")
	_, ctrErr := lookPath("ctr")
	containerdAvail := containerdErr == nil || ctrErr == nil

	_, dockerErr := lookPath("docker")
	dockerAvail := dockerErr == nil

	_, nvidiaCTKErr := lookPath("nvidia-ctk")
	_, nvidiaRuntimeErr := lookPath("nvidia-container-runtime")
	nvidiaCT := nvidiaCTKErr == nil || nvidiaRuntimeErr == nil

	runtimeName := "none"
	runtimeVersion := "unknown"

	if containerdAvail {
		runtimeName = "containerd"
		if out, err := runCmd(cmdCtx, "containerd", "--version"); err == nil {
			runtimeVersion = parseVersionToken(string(out))
		} else if out, err := runCmd(cmdCtx, "ctr", "--version"); err == nil {
			runtimeVersion = parseVersionToken(string(out))
		}
	} else if dockerAvail {
		runtimeName = "docker"
		if out, err := runCmd(cmdCtx, "docker", "--version"); err == nil {
			runtimeVersion = parseVersionToken(string(out))
		}
	}

	return &RuntimeInfo{
		ContainerRuntime: runtimeName,
		RuntimeVersion:   runtimeVersion,
		NVIDIACTRuntime:  nvidiaCT,
		DockerAvailable:  dockerAvail,
		ContainerdAvail:  containerdAvail,
		DiscoveredAt:     time.Now().UTC(),
	}, nil
}

func parseVersionToken(raw string) string {
	fields := strings.Fields(strings.TrimSpace(raw))
	for _, f := range fields {
		cleaned := strings.Trim(f, ",vV")
		if len(cleaned) > 0 && cleaned[0] >= '0' && cleaned[0] <= '9' {
			return cleaned
		}
	}
	if len(fields) > 0 {
		return fields[len(fields)-1]
	}
	return "unknown"
}