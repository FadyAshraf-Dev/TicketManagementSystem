package org.example.ticketmanagementsystem.datastructures;

import org.example.ticketmanagementsystem.model.Ticket;

/**
 * Custom binary-heap-based Priority Queue for urgent tickets.
 * Max-heap ordered by: higher priority value first, then earlier createdAt
 * as a tiebreaker. No java.util.PriorityQueue used.
 */
public class TicketPriorityQueue {

    private Ticket[] heap;
    private int size;
    private int capacity;

    public TicketPriorityQueue() {
        this(16);
    }

    public TicketPriorityQueue(int initialCapacity) {
        this.capacity = initialCapacity;
        this.heap = new Ticket[capacity];
        this.size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public void insert(Ticket ticket) {
        if (size == capacity) {
            resize(capacity * 2);
        }
        heap[size] = ticket;
        siftUp(size);
        size++;
    }

    public Ticket extractMax() {
        if (isEmpty()) {
            throw new IllegalStateException("Cannot extract from an empty priority queue");
        }
        Ticket max = heap[0];
        size--;
        heap[0] = heap[size];
        heap[size] = null;
        if (size > 0) {
            siftDown(0);
        }
        return max;
    }

    public Ticket peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Priority queue is empty");
        }
        return heap[0];
    }

    public boolean updatePriority(String ticketId, int newPriority) {
        int index = findIndex(ticketId);
        if (index == -1) {
            return false;
        }
        int oldPriority = heap[index].getPriority();
        heap[index].setPriority(newPriority);

        if (newPriority > oldPriority) {
            siftUp(index);
        } else if (newPriority < oldPriority) {
            siftDown(index);
        }
        return true;
    }

    /** Returns true if a ticket with this id is currently in the heap. */
    public boolean contains(String ticketId) {
        return findIndex(ticketId) != -1;
    }

    /**
     * Removes and returns the ticket with the given id, restoring heap order
     * afterward. O(n) to find + O(log n) to fix the heap. Used when a ticket's
     * priority is lowered below the urgent threshold and it needs to move
     * back into the normal FIFO queue. Returns null if not present.
     */
    public Ticket removeById(String ticketId) {
        int index = findIndex(ticketId);
        if (index == -1) {
            return null;
        }
        Ticket removed = heap[index];
        size--;
        heap[index] = heap[size];
        heap[size] = null;
        if (index < size) {
            // the moved-in element could need to go either direction
            siftDown(index);
            siftUp(index);
        }
        return removed;
    }

    public Ticket[] toArray() {
        Ticket[] result = new Ticket[size];
        System.arraycopy(heap, 0, result, 0, size);
        return result;
    }

    public Ticket[] toSortedArray() {
        Ticket[] copy = toArray();
        for (int i = 1; i < copy.length; i++) {
            Ticket key = copy[i];
            int j = i - 1;
            while (j >= 0 && isHigherPriority(key, copy[j])) {
                copy[j + 1] = copy[j];
                j--;
            }
            copy[j + 1] = key;
        }
        return copy;
    }

    private int findIndex(String ticketId) {
        for (int i = 0; i < size; i++) {
            if (heap[i].getId().equals(ticketId)) {
                return i;
            }
        }
        return -1;
    }

    private void siftUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (isHigherPriority(heap[index], heap[parent])) {
                swap(index, parent);
                index = parent;
            } else {
                break;
            }
        }
    }

    private void siftDown(int index) {
        while (true) {
            int left = 2 * index + 1;
            int right = 2 * index + 2;
            int best = index;

            if (left < size && isHigherPriority(heap[left], heap[best])) {
                best = left;
            }
            if (right < size && isHigherPriority(heap[right], heap[best])) {
                best = right;
            }
            if (best == index) {
                break;
            }
            swap(index, best);
            index = best;
        }
    }

    private boolean isHigherPriority(Ticket a, Ticket b) {
        if (a.getPriority() != b.getPriority()) {
            return a.getPriority() > b.getPriority();
        }
        return a.getCreatedAt().isBefore(b.getCreatedAt());
    }

    private void swap(int i, int j) {
        Ticket temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    private void resize(int newCapacity) {
        Ticket[] newElements = new Ticket[newCapacity];
        System.arraycopy(heap, 0, newElements, 0, size);
        heap = newElements;
        capacity = newCapacity;
    }
}
