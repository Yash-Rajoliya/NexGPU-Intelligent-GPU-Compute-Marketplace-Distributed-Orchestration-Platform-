
package capacity

import (
	"context"
	"fmt"
	"os"
	"runtime"
	"strconv"
	"time"
)

type NodeDiscovery struct {
	nodeName string
}

func NewNodeDiscovery(_ interface{}, _ interface{}) *NodeDiscovery {
	name, _ := os.Hostname()
	if name == "" {
		name = "unknown-node"
	}
	return &NodeDiscovery{nodeName: name}
}

func (d *NodeDiscovery) Discover(ctx context.Context) ([]Node, error) {
	if err := ctx.Err(); err != nil {
		return nil, err
	}

	var memoryBytes uint64
	if data, err := os.ReadFile("/proc/meminfo"); err == nil {
		for _, line := range splitLines(string(data)) {
			var key, value, unit string
			fmt.Sscanf(line, "%s %s %s", &key, &value, &unit)
			if key == "MemTotal:" {
				kib, parseErr := strconv.ParseUint(value, 10, 64)
				if parseErr == nil {
					memoryBytes = kib * 1024
				}
				break
			}
		}
	}

	node := Node{
		ID:              d.nodeName,
		Name:            d.nodeName,
		OperatingSystem: runtime.GOOS,
		Architecture:    runtime.GOARCH,
		CPUCores:        runtime.NumCPU(),
		MemoryBytes:     memoryBytes,
		Healthy:         runtime.NumCPU() > 0,
		LastObservedAt:  time.Now().UTC(),
		Labels:          map[string]string{"agent": "dgcm-provider-agent"},
	}
	return []Node{node}, nil
}

func splitLines(value string) []string {
	var lines []string
	start := 0
	for i, char := range value {
		if char == '\n' {
			lines = append(lines, value[start:i])
			start = i + 1
		}
	}
	if start < len(value) {
		lines = append(lines, value[start:])
	}
	return lines
}
