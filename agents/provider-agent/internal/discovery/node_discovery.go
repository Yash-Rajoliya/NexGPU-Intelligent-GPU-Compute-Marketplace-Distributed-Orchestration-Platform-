package discovery

import (
	"context"
	"net"
	"os"
	"runtime"
	"strings"
	"time"
)

type NodeProfile struct {
	Hostname       string            `json:"hostname"`
	OS             string            `json:"os"`
	Architecture   string            `json:"architecture"`
	CPUCores       int               `json:"cpu_cores"`
	MemoryTotalMB  int64             `json:"memory_total_mb"`
	PrimaryIP      string            `json:"primary_ip"`
	Labels         map[string]string `json:"labels"`
	DiscoveredAt   time.Time         `json:"discovered_at"`
}

type NodeDiscoverer struct {
	HostnameFunc  func() (string, error)
	MemoryTotalMB func() int64
	InterfacesFunc func() ([]net.Interface, error)
}

func NewNodeDiscoverer() *NodeDiscoverer {
	return &NodeDiscoverer{
		HostnameFunc:  os.Hostname,
		MemoryTotalMB: detectSystemMemoryMB,
		InterfacesFunc: net.Interfaces,
	}
}

func (d *NodeDiscoverer) Discover(ctx context.Context) (*NodeProfile, error) {
	_ = ctx

	hostnameFunc := d.HostnameFunc
	if hostnameFunc == nil {
		hostnameFunc = os.Hostname
	}
	memFunc := d.MemoryTotalMB
	if memFunc == nil {
		memFunc = detectSystemMemoryMB
	}
	ifaceFunc := d.InterfacesFunc
	if ifaceFunc == nil {
		ifaceFunc = net.Interfaces
	}

	hostname, err := hostnameFunc()
	if err != nil || strings.TrimSpace(hostname) == "" {
		hostname = "unknown-gpu-node"
	}

	ip := detectPrimaryIP(ifaceFunc)
	memMB := memFunc()

	labels := map[string]string{
		"dgcm.io/arch":     runtime.GOARCH,
		"dgcm.io/os":       runtime.GOOS,
		"dgcm.io/hostname": hostname,
	}

	return &NodeProfile{
		Hostname:      hostname,
		OS:            runtime.GOOS,
		Architecture:  runtime.GOARCH,
		CPUCores:      runtime.NumCPU(),
		MemoryTotalMB: memMB,
		PrimaryIP:     ip,
		Labels:        labels,
		DiscoveredAt:  time.Now().UTC(),
	}, nil
}

func detectPrimaryIP(ifaceFunc func() ([]net.Interface, error)) string {
	ifaces, err := ifaceFunc()
	if err != nil {
		return "127.0.0.1"
	}
	for _, iface := range ifaces {
		if iface.Flags&net.FlagUp == 0 || iface.Flags&net.FlagLoopback != 0 {
			continue
		}
		addrs, err := iface.Addrs()
		if err != nil {
			continue
		}
		for _, addr := range addrs {
			var ip net.IP
			switch v := addr.(type) {
			case *net.IPNet:
				ip = v.IP
			case *net.IPAddr:
				ip = v.IP
			}
			if ip == nil || ip.IsLoopback() {
				continue
			}
			if v4 := ip.To4(); v4 != nil {
				return v4.String()
			}
		}
	}
	return "127.0.0.1"
}

func detectSystemMemoryMB() int64 {
	data, err := os.ReadFile("/proc/meminfo")
	if err != nil {
		return 0
	}
	for _, line := range strings.Split(string(data), "\n") {
		if strings.HasPrefix(line, "MemTotal:") {
			fields := strings.Fields(line)
			if len(fields) >= 2 {
				var kb int64
				for _, ch := range fields[1] {
					if ch >= '0' && ch <= '9' {
						kb = kb*10 + int64(ch-'0')
					}
				}
				return kb / 1024
			}
		}
	}
	return 0
}