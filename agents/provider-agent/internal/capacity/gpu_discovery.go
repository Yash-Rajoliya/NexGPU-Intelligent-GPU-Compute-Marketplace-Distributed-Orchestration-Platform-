
package capacity

import (
	"bufio"
	"context"
	"fmt"
	"os/exec"
	"strconv"
	"strings"
	"time"
)

type GPUDiscovery struct {
	command string
	nodeID  string
}

func NewGPUDiscovery(cfg interface{ /* configuration adapter */ }, _ interface{}) *GPUDiscovery {
	_ = cfg
	return &GPUDiscovery{
		command: "nvidia-smi",
		nodeID:  "local-node",
	}
}

func (d *GPUDiscovery) Discover(ctx context.Context) ([]GPU, error) {
	// This command only discovers NVIDIA GPUs. Non-NVIDIA hardware requires
	// a separate provider-specific discovery implementation.
	cmd := exec.CommandContext(
		ctx,
		d.command,
		"--query-gpu=uuid,name,memory.total,utilization.gpu,temperature.gpu",
		"--format=csv,noheader,nounits",
	)
	output, err := cmd.Output()
	if err != nil {
		return nil, fmt.Errorf("execute nvidia-smi: %w", err)
	}

	result := make([]GPU, 0)
	scanner := bufio.NewScanner(strings.NewReader(string(output)))
	for scanner.Scan() {
		fields := strings.Split(scanner.Text(), ",")
		if len(fields) != 5 {
			return nil, fmt.Errorf("unexpected nvidia-smi row %q", scanner.Text())
		}
		for i := range fields {
			fields[i] = strings.TrimSpace(fields[i])
		}

		memoryMiB, err := strconv.ParseInt(fields[2], 10, 64)
		if err != nil {
			return nil, fmt.Errorf("parse GPU memory: %w", err)
		}
		utilization, err := strconv.ParseFloat(fields[3], 64)
		if err != nil {
			return nil, fmt.Errorf("parse GPU utilization: %w", err)
		}
		temperature, err := strconv.ParseFloat(fields[4], 64)
		if err != nil {
			return nil, fmt.Errorf("parse GPU temperature: %w", err)
		}

		result = append(result, GPU{
			ID:             fields[0],
			NodeID:         d.nodeID,
			Model:          fields[1],
			Vendor:         "NVIDIA",
			MemoryMiB:      memoryMiB,
			Utilization:    utilization / 100,
			TemperatureC:   temperature,
			Healthy:        true,
			Ready:          utilization < 98,
			LastObservedAt: time.Now().UTC(),
			Labels:         map[string]string{"discovery": "nvidia-smi"},
		})
	}
	if err := scanner.Err(); err != nil {
		return nil, err
	}
	return result, nil
}
