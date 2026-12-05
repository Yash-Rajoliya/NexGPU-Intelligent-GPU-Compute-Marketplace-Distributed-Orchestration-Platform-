package scheduler

import (
	"container/heap"
	"sync"
)

type priorityQueue []*WorkloadSpec

func (pq priorityQueue) Len() int { return len(pq) }

func (pq priorityQueue) Less(i, j int) bool {
	if pq[i].Priority != pq[j].Priority {
		return pq[i].Priority > pq[j].Priority
	}
	return pq[i].SubmittedAt.Before(pq[j].SubmittedAt)
}

func (pq priorityQueue) Swap(i, j int) { pq[i], pq[j] = pq[j], pq[i] }

func (pq *priorityQueue) Push(x any) {
	*pq = append(*pq, x.(*WorkloadSpec))
}

func (pq *priorityQueue) Pop() any {
	old := *pq
	n := len(old)
	item := old[n-1]
	*pq = old[0 : n-1]
	return item
}

type SchedulingQueue struct {
	mu    sync.Mutex
	items priorityQueue
}

func NewSchedulingQueue() *SchedulingQueue {
	q := &SchedulingQueue{
		items: make(priorityQueue, 0),
	}
	heap.Init(&q.items)
	return q
}

func (q *SchedulingQueue) Enqueue(wl WorkloadSpec) {
	q.mu.Lock()
	defer q.mu.Unlock()
	if wl.SubmittedAt.IsZero() {
		wl.SubmittedAt = nowUTC()
	}
	copyWL := wl
	heap.Push(&q.items, &copyWL)
}

func (q *SchedulingQueue) Dequeue() (WorkloadSpec, bool) {
	q.mu.Lock()
	defer q.mu.Unlock()
	if q.items.Len() == 0 {
		return WorkloadSpec{}, false
	}
	item := heap.Pop(&q.items).(*WorkloadSpec)
	return *item, true
}

func (q *SchedulingQueue) Len() int {
	q.mu.Lock()
	defer q.mu.Unlock()
	return q.items.Len()
}