
package security

import (
	"errors"
	"fmt"
	"path/filepath"
	"strings"
)

type IsolationPolicy struct {
	AllowPrivileged bool
	ReadOnlyRootFS  bool
	DropCapabilities []string
	AllowedDevices  []string
	AllowedMounts   []string
}

func DefaultIsolationPolicy() IsolationPolicy {
	return IsolationPolicy{
		AllowPrivileged: false,
		ReadOnlyRootFS:  true,
		DropCapabilities: []string{"ALL"},
		AllowedDevices:  []string{"/dev/nvidiactl", "/dev/nvidia-uvm"},
		AllowedMounts:   []string{"/workspace", "/tmp"},
	}
}

func (p IsolationPolicy) Validate() error {
	if p.AllowPrivileged {
		return errors.New("privileged workloads are prohibited by default policy")
	}
	for _, mount := range p.AllowedMounts {
		if !filepath.IsAbs(mount) || strings.Contains(mount, "..") {
			return fmt.Errorf("invalid allowed mount path %q", mount)
		}
	}
	for _, device := range p.AllowedDevices {
		if !filepath.IsAbs(device) || strings.Contains(device, "..") {
			return fmt.Errorf("invalid allowed device path %q", device)
		}
	}
	return nil
}
