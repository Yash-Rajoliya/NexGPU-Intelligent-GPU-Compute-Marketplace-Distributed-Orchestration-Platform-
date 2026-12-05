package scheduler

import (
	"container/heap"
	"errors"
	"sync"
	"time"
)

var ErrDuplicateWorkload = errors.New("workload already queued")

type QueueItem struct {
	Workload Workload
	Enqueued time.Time
	index    int
}

type priorityQueue []*QueueItem

func (q priorityQueue) Len() int { return len(q) }

func (q priorityQueue) Less(i, j int) bool {
	a, b := q[i], q[j]
	if a.Workload.Priority != b.Workload.Priority {
		return a.Workload.Priority > b.Workload.Priority
	}
	return a.Enqueued.Before(b.Enqueued)
}

func (q priorityQueue) Swap(i, j int) {
	q[i], q[j] = q[j], q[i]
	q[i].index, q[j].index = i, j
}

func (q *priorityQueue) Push(x any) {
	item := x.(*QueueItem)
	item.index = len(*q)
	*q = append(*q, item)
}

func (q *priorityQueue) Pop() any {
	old := *q
	n := len(old)
	item := old[n-1]
	old[n-1] = nil
	item.index = -1
	*q = old[:n-1]
	return item
}

type Queue struct {
	mu      sync.Mutex
	items   priorityQueue
	queued  map[string]struct{}
}

func NewQueue() *Queue {
	q := &Queue{queued: make(map[string]struct{})}
	heap.Init(&q.items)
	return q
}

func (q *Queue) Enqueue(w Workload) error {
	if w.ID == "" {
		return errors.New("workload ID is required")
	}

	q.mu.Lock()
	defer q.mu.Unlock()

	if _, exists := q.queued[w.ID]; exists {
		return ErrDuplicateWorkload
	}
	q.queued[w.ID] = struct{}{}
	heap.Push(&q.items, &QueueItem{Workload: w, Enqueued: time.Now().UTC()})
	return nil
}

func (q *Queue) Dequeue() (Workload, bool) {
	q.mu.Lock()
	defer q.mu.Unlock()

	if len(q.items) == 0 {
		return Workload{}, false
	}
	item := heap.Pop(&q.items).(*QueueItem)
	delete(q.queued, item.Workload.ID)
	return item.Workload, true
}

func (q *Queue) Len() int {
	q.mu.Lock()
	defer q.mu.Unlock()
	return len(q.items)
}