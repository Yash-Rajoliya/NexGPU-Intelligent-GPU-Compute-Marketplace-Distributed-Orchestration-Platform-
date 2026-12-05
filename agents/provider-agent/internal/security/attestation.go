
package security

import (
	"context"
	"crypto/sha256"
	"encoding/hex"
	"errors"
	"os"
	"strings"
)

type AttestationEvidence struct {
	AgentID     string `json:"agentId"`
	HostID      string `json:"hostId"`
	Challenge   string `json:"challenge"`
	EvidenceHash string `json:"evidenceHash"`
}

type AttestationProvider interface {
	Collect(context.Context, string) (AttestationEvidence, error)
}

type LocalEvidenceProvider struct {
	agentID string
}

func NewLocalEvidenceProvider(agentID string) *LocalEvidenceProvider {
	return &LocalEvidenceProvider{agentID: agentID}
}

func (p *LocalEvidenceProvider) Collect(
	ctx context.Context,
	challenge string,
) (AttestationEvidence, error) {
	if err := ctx.Err(); err != nil {
		return AttestationEvidence{}, err
	}
	if strings.TrimSpace(challenge) == "" {
		return AttestationEvidence{}, errors.New("attestation challenge is required")
	}
	host, err := os.Hostname()
	if err != nil {
		return AttestationEvidence{}, err
	}
	if p.agentID == "" || host == "" {
		return AttestationEvidence{}, errors.New("agent and host identity are required")
	}

	// Hashing these fields gives a stable evidence identifier, but is not
	// cryptographic proof that the machine is trustworthy.
	sum := sha256.Sum256([]byte(p.agentID + "\x00" + host + "\x00" + challenge))
	return AttestationEvidence{
		AgentID:      p.agentID,
		HostID:       host,
		Challenge:    challenge,
		EvidenceHash: hex.EncodeToString(sum[:]),
	}, nil
}
