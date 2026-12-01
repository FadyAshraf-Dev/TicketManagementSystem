package org.example.ticketmanagementsystem.datastructures;

import org.example.ticketmanagementsystem.model.Ticket;

/**
 * Custom array-based circular Queue (FIFO) for normal-priority tickets.
 * Resizes automatically when full. No java.util.Queue used.
 */
public class TicketQueue {

    private Ticket[] elements;
    private int front;
    private int rear;
    private int size;
    private int capacity;

    public TicketQueue() {
        this(16);
    }

    public TicketQueue(int initialCapacity) {
        this.capacity = initialCapacity;
        this.elements = new Ticket[capacity];
        this.front = 0;
        this.rear = -1;
        this.size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public void enqueue(Ticket ticket) {
        if (size == capacity) {
            resize(capacity * 2);
        }
        rear = (rear + 1) % capacity;
        elements[rear] = ticket;
        size++;
    }

    public Ticket dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("Cannot dequeue from an empty queue");
        }
        Ticket result = elements[front];
        elements[front] = null;
        front = (front + 1) % capacity;
        size--;
        return result;
    }

    public Ticket peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Queue is empty");
        }
        return elements[front];
    }

    public Ticket[] toArray() {
        Ticket[] result = new Ticket[size];
        for (int i = 0; i < size; i++) {
            result[i] = elements[(front + i) % capacity];
        }
        return result;
    }

    /**
     * Updates a ticket's priority in place without changing its position in
     * the FIFO order. Valid for any new priority — FIFO order is by arrival
     * time, not priority, so this never needs to reorder the queue itself.
     * Returns false if no ticket with that id is present.
     */
    public boolean updatePriorityInPlace(String ticketId, int newPriority) {
        for (int i = 0; i < size; i++) {
            int idx = (front + i) % capacity;
            if (elements[idx].getId().equals(ticketId)) {
                elements[idx].setPriority(newPriority);
                return true;
            }
        }
        return false;
    }

    /**
     * Removes and returns the ticket with the given id, preserving the
     * relative FIFO order of everything else. O(n) — used only for the rare
     * manual action of pulling a ticket out to move it into the urgent queue.
     * Returns null if no ticket with that id is present.
     */
    public Ticket removeById(String ticketId) {
        if (isEmpty()) {
            return null;
        }
        Ticket found = null;
        int count = size;
        TicketQueue rebuilt = new TicketQueue(capacity);
        for (int i = 0; i < count; i++) {
            Ticket t = dequeue();
            if (found == null && t.getId().equals(ticketId)) {
                found = t;
            } else {
                rebuilt.enqueue(t);
            }
        }
        int restoredCount = rebuilt.size();
        for (int i = 0; i < restoredCount; i++) {
            enqueue(rebuilt.dequeue());
        }
        return found;
    }

    private void resize(int newCapacity) {
        Ticket[] newElements = new Ticket[newCapacity];
        for (int i = 0; i < size; i++) {
            newElements[i] = elements[(front + i) % capacity];
        }
        elements = newElements;
        front = 0;
        rear = size - 1;
        capacity = newCapacity;
    }
}
