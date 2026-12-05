package security

import (
	"crypto/rand"
	"encoding/hex"
	"errors"
	"strings"
)

type NodeIdentity struct {
	NodeID      string `json:"node_id"`
	ClusterID   string `json:"cluster_id"`
	InstanceKey string `json:"instance_key"`
}

func NewNodeIdentity(nodeID, clusterID string) (NodeIdentity, error) {
	cleanNode := strings.TrimSpace(nodeID)
	if cleanNode == "" {
		return NodeIdentity{}, errors.New("nodeID cannot be empty")
	}
	cleanCluster := strings.TrimSpace(clusterID)
	if cleanCluster == "" {
		cleanCluster = "default-cluster"
	}
	raw := make([]byte, 16)
	if _, err := rand.Read(raw); err != nil {
		return NodeIdentity{}, err
	}
	return NodeIdentity{
		NodeID:      cleanNode,
		ClusterID:   cleanCluster,
		InstanceKey: hex.EncodeToString(raw),
	}, nil
}