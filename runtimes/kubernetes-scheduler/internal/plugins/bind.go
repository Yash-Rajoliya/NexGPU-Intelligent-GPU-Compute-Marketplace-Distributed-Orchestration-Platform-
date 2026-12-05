package plugins

import (
	"context"
	"errors"

	"dgcm/kubernetes-scheduler/internal/scheduler"
)

type BindingAPI interface {
	BindWorkload(context.Context, scheduler.Placement) error
}

type Binder struct {
	api BindingAPI
}

func NewBinder(api BindingAPI) (*Binder, error) {
	if api == nil {
		return nil, errors.New("binding API is required")
	}
	return &Binder{api: api}, nil
}

func (b *Binder) Bind(ctx context.Context, placement scheduler.Placement) error {
	if placement.WorkloadID == "" || placement.NodeID == "" || placement.ClusterID == "" {
		return errors.New("workload, node, and cluster IDs are required")
	}
	if err := ctx.Err(); err != nil {
		return err
	}
	return b.api.BindWorkload(ctx, placement)
}