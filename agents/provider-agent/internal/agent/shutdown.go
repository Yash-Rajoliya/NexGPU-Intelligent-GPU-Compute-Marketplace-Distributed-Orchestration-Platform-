
package agent

import (
	"context"
	"errors"
	"sync"
)

type ShutdownHook func(context.Context) error

type ShutdownManager struct {
	mu     sync.Mutex
	hooks  []ShutdownHook
	closed bool
}

func (s *ShutdownManager) Add(hook ShutdownHook) error {
	if hook == nil {
		return errors.New("shutdown hook cannot be nil")
	}
	s.mu.Lock()
	defer s.mu.Unlock()

	if s.closed {
		return errors.New("shutdown manager is closed")
	}
	s.hooks = append(s.hooks, hook)
	return nil
}

func (s *ShutdownManager) Run(ctx context.Context) error {
	s.mu.Lock()
	if s.closed {
		s.mu.Unlock()
		return nil
	}
	s.closed = true
	hooks := append([]ShutdownHook(nil), s.hooks...)
	s.mu.Unlock()

	var failures []error
	for i := len(hooks) - 1; i >= 0; i-- {
		if err := ctx.Err(); err != nil {
			failures = append(failures, err)
			break
		}
		if err := hooks[i](ctx); err != nil {
			failures = append(failures, err)
		}
	}
	return errors.Join(failures...)
}
