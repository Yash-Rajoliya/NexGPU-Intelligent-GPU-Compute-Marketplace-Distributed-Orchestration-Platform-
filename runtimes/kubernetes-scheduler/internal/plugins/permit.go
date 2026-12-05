package plugins

import (
	"context"
	"errors"
	"time"
)

type PermitDecision string

const (
	PermitAllow  PermitDecision = "ALLOW"
	PermitWait   PermitDecision = "WAIT"
	PermitReject PermitDecision = "REJECT"
)

type PermitResult struct {
	Decision PermitDecision
	Reason   string
}

type PermitPlugin struct {
	MaxWait time.Duration
}

func (p PermitPlugin) Evaluate(ctx context.Context, gangSize, gangReady int) (PermitResult, error) {
	if err := ctx.Err(); err != nil {
		return PermitResult{}, err
	}
	if gangSize < 1 || gangReady < 0 || gangReady > gangSize {
		return PermitResult{}, errors.New("invalid gang readiness counts")
	}
	if gangReady == gangSize {
		return PermitResult{Decision: PermitAllow, Reason: "all gang members are ready"}, nil
	}
	if p.MaxWait <= 0 {
		return PermitResult{Decision: PermitReject, Reason: "gang is incomplete and wait is disabled"}, nil
	}
	return PermitResult{Decision: PermitWait, Reason: "waiting for gang members"}, nil
}