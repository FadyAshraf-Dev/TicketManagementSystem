package org.example.ticketmanagementsystem.service;

import org.example.ticketmanagementsystem.model.Ticket;
import org.example.ticketmanagementsystem.repository.TicketRepository;

import java.io.IOException;
import java.util.UUID;

/**
 * Business logic layer. The UI (JavaFX controllers) should only ever talk to
 * this class — never touch TicketRepository, TicketQueue, or TicketPriorityQueue
 * directly.
 */
public class TicketService {

    private static final int URGENT_THRESHOLD = 4; // priority >= 4 goes to the priority queue

    private final TicketRepository repository;

    public TicketService(TicketRepository repository) {
        this.repository = repository;
    }

    public void initialize() throws IOException {
        repository.loadAll();
    }

    public Ticket submitTicket(String customerName, String description, int priority) throws IOException {
        String id = UUID.randomUUID().toString().substring(0, 8); // short id, easier to read in a TableView
        Ticket ticket = new Ticket(id, customerName, description, priority);

        if (isUrgent(priority)) {
            repository.getUrgentQueue().insert(ticket);
        } else {
            repository.getNormalQueue().enqueue(ticket);
        }

        repository.saveAll();
        return ticket;
    }

    public Ticket resolveNext() throws IOException {
        Ticket next;
        if (!repository.getUrgentQueue().isEmpty()) {
            next = repository.getUrgentQueue().extractMax();
        } else if (!repository.getNormalQueue().isEmpty()) {
            next = repository.getNormalQueue().dequeue();
        } else {
            throw new IllegalStateException("No tickets to resolve — both queues are empty");
        }
        next.setStatus("RESOLVED");
        repository.saveAll();
        return next;
    }

    /**
     * Single entry point for changing a ticket's priority, regardless of
     * which queue it currently sits in. Handles four cases:
     *   1. Ticket is in the urgent heap, new priority still urgent  -> heap reorder in place
     *   2. Ticket is in the urgent heap, new priority drops below threshold -> moves to normal FIFO queue
     *   3. Ticket is in the normal queue, new priority still below threshold -> updated in place, FIFO position unchanged
     *   4. Ticket is in the normal queue, new priority crosses into urgent -> moves into the urgent heap
     * Returns false if the ticket isn't found in either queue.
     */
    public boolean reprioritize(String ticketId, int newPriority) throws IOException {
        boolean nowUrgent = isUrgent(newPriority);
        boolean updated;

        if (repository.getUrgentQueue().contains(ticketId)) {
            if (nowUrgent) {
                updated = repository.getUrgentQueue().updatePriority(ticketId, newPriority);
            } else {
                Ticket moved = repository.getUrgentQueue().removeById(ticketId);
                if (moved != null) {
                    moved.setPriority(newPriority);
                    repository.getNormalQueue().enqueue(moved);
                    updated = true;
                } else {
                    updated = false;
                }
            }
        } else if (nowUrgent) {
            Ticket moved = repository.getNormalQueue().removeById(ticketId);
            if (moved != null) {
                moved.setPriority(newPriority);
                repository.getUrgentQueue().insert(moved);
                updated = true;
            } else {
                updated = false;
            }
        } else {
            updated = repository.getNormalQueue().updatePriorityInPlace(ticketId, newPriority);
        }

        if (updated) {
            repository.saveAll();
        }
        return updated;
    }

    private boolean isUrgent(int priority) {
        return priority >= URGENT_THRESHOLD;
    }

    public Ticket[] viewNormalQueue() {
        return repository.getNormalQueue().toArray();
    }

    public Ticket[] viewUrgentQueueSorted() {
        return repository.getUrgentQueue().toSortedArray();
    }

    public int normalQueueSize() {
        return repository.getNormalQueue().size();
    }

    public int urgentQueueSize() {
        return repository.getUrgentQueue().size();
    }
}
