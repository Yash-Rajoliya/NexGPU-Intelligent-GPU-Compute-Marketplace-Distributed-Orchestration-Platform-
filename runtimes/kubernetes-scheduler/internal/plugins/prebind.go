package plugins

import (
	"context"
	"errors"

	"dgcm/kubernetes-scheduler/internal/scheduler"
)

type PreBindAPI interface {
	ValidatePlacement(context.Context, scheduler.Placement) error
	ReservePlacement(context.Context, scheduler.Placement) error
}

type PreBinder struct {
	api PreBindAPI
}

func NewPreBinder(api PreBindAPI) (*PreBinder, error) {
	if api == nil {
		return nil, errors.New("pre-bind API is required")
	}
	return &PreBinder{api: api}, nil
}

func (p *PreBinder) Run(ctx context.Context, placement scheduler.Placement) error {
	if err := ctx.Err(); err != nil {
		return err
	}
	if err := p.api.ValidatePlacement(ctx, placement); err != nil {
		return err
	}
	if err := p.api.ReservePlacement(ctx, placement); err != nil {
		return err
	}
	return nil
}