package discovery

import (
	"context"
	"fmt"
	"os/exec"
	"strconv"
	"strings"
	"time"
)

type GPUDevice struct {
	Index           int     `json:"index"`
	UUID            string  `json:"uuid"`
	Name            string  `json:"name"`
	MemoryTotalMB   int64   `json:"memory_total_mb"`
	MemoryFreeMB    int64   `json:"memory_free_mb"`
	UtilizationPct  float64 `json:"utilization_pct"`
	TemperatureC    float64 `json:"temperature_c"`
	PowerDrawWatts  float64 `json:"power_draw_watts"`
	ECCErrors       int64   `json:"ecc_errors"`
	MIGEnabled      bool    `json:"mig_enabled"`
}

type GPUInventory struct {
	DiscoveredAt time.Time   `json:"discovered_at"`
	Driver       string      `json:"driver"`
	Source       string      `json:"source"`
	Devices      []GPUDevice `json:"devices"`
}

type GPUDiscoverer struct {
	CommandTimeout time.Duration
	LookPath       func(string) (string, error)
	RunCommand     func(ctx context.Context, name string, args ...string) ([]byte, error)
}

func NewGPUDiscoverer() *GPUDiscoverer {
	return &GPUDiscoverer{
		CommandTimeout: 5 * time.Second,
		LookPath:       exec.LookPath,
		RunCommand: func(ctx context.Context, name string, args ...string) ([]byte, error) {
			return exec.CommandContext(ctx, name, args...).Output()
		},
	}
}

func (d *GPUDiscoverer) Discover(ctx context.Context) (*GPUInventory, error) {
	timeout := d.CommandTimeout
	if timeout <= 0 {
		timeout = 5 * time.Second
	}
	cmdCtx, cancel := context.WithTimeout(ctx, timeout)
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

	if _, err := lookPath("nvidia-smi"); err != nil {
		return &GPUInventory{
			DiscoveredAt: time.Now().UTC(),
			Driver:       "none",
			Source:       "fallback-empty",
			Devices:      []GPUDevice{},
		}, nil
	}

	out, err := runCmd(
		cmdCtx,
		"nvidia-smi",
		"--query-gpu=index,uuid,name,memory.total,memory.free,utilization.gpu,temperature.gpu,power.draw,ecc.errors.uncorrected.volatile.total,mig.mode.current",
		"--format=csv,noheader,nounits",
	)
	if err != nil {
		return nil, fmt.Errorf("gpu discovery failed: %w", err)
	}

	driverOut, _ := runCmd(
		cmdCtx,
		"nvidia-smi",
		"--query-gpu=driver_version",
		"--format=csv,noheader,nounits",
	)
	driverVersion := strings.TrimSpace(strings.Split(string(driverOut), "\n")[0])
	if driverVersion == "" {
		driverVersion = "unknown"
	}

	devices := ParseNvidiaSMIOutput(string(out))
	return &GPUInventory{
		DiscoveredAt: time.Now().UTC(),
		Driver:       driverVersion,
		Source:       "nvidia-smi",
		Devices:      devices,
	}, nil
}

func ParseNvidiaSMIOutput(raw string) []GPUDevice {
	lines := strings.Split(strings.TrimSpace(raw), "\n")
	devices := make([]GPUDevice, 0, len(lines))

	for _, line := range lines {
		trimmed := strings.TrimSpace(line)
		if trimmed == "" {
			continue
		}
		parts := strings.Split(trimmed, ",")
		if len(parts) < 9 {
			continue
		}

		idx, _ := strconv.Atoi(strings.TrimSpace(parts[0]))
		uuid := strings.TrimSpace(parts[1])
		name := strings.TrimSpace(parts[2])
		memTotal, _ := parseInt64Flexible(parts[3])
		memFree, _ := parseInt64Flexible(parts[4])
		utilPct, _ := parseFloat64Flexible(parts[5])
		tempC, _ := parseFloat64Flexible(parts[6])
		powerW, _ := parseFloat64Flexible(parts[7])
		eccErr, _ := parseInt64Flexible(parts[8])

		migEnabled := false
		if len(parts) >= 10 {
			migMode := strings.ToLower(strings.TrimSpace(parts[9]))
			migEnabled = migMode == "enabled"
		}

		devices = append(devices, GPUDevice{
			Index:          idx,
			UUID:           uuid,
			Name:           name,
			MemoryTotalMB:  memTotal,
			MemoryFreeMB:   memFree,
			UtilizationPct: utilPct,
			TemperatureC:   tempC,
			PowerDrawWatts: powerW,
			ECCErrors:      eccErr,
			MIGEnabled:     migEnabled,
		})
	}

	return devices
}

func parseInt64Flexible(raw string) (int64, error) {
	cleaned := strings.TrimSpace(raw)
	if cleaned == "" || strings.EqualFold(cleaned, "n/a") || strings.EqualFold(cleaned, "[not supported]") {
		return 0, nil
	}
	if f, err := strconv.ParseFloat(cleaned, 64); err == nil {
		return int64(f), nil
	}
	return strconv.ParseInt(cleaned, 10, 64)
}

func parseFloat64Flexible(raw string) (float64, error) {
	cleaned := strings.TrimSpace(raw)
	if cleaned == "" || strings.EqualFold(cleaned, "n/a") || strings.EqualFold(cleaned, "[not supported]") {
		return 0, nil
	}
	return strconv.ParseFloat(cleaned, 64)
}