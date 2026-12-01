package org.example.ticketmanagementsystem.repository;

import org.example.ticketmanagementsystem.datastructures.TicketPriorityQueue;
import org.example.ticketmanagementsystem.datastructures.TicketQueue;
import org.example.ticketmanagementsystem.model.Ticket;
import org.example.ticketmanagementsystem.util.JsonFileHelper;

import java.io.IOException;
import java.util.List;

/**
 * Owns the two JSON files and the two in-memory data structures that mirror them.
 * Responsible ONLY for load/save — no business rules here (that's TicketService).
 */
public class TicketRepository {

    private final JsonFileHelper normalFile;
    private final JsonFileHelper urgentFile;

    private final TicketQueue normalQueue;
    private final TicketPriorityQueue urgentQueue;

    public TicketRepository(String normalFilePath, String urgentFilePath) {
        this.normalFile = new JsonFileHelper(normalFilePath);
        this.urgentFile = new JsonFileHelper(urgentFilePath);
        this.normalQueue = new TicketQueue();
        this.urgentQueue = new TicketPriorityQueue();
    }

    public void loadAll() throws IOException {
        normalFile.ensureFileExists();
        urgentFile.ensureFileExists();

        List<Ticket> normalTickets = normalFile.readTickets();
        for (Ticket t : normalTickets) {
            normalQueue.enqueue(t);
        }

        List<Ticket> urgentTickets = urgentFile.readTickets();
        for (Ticket t : urgentTickets) {
            urgentQueue.insert(t);
        }
    }

    public void saveAll() throws IOException {
        normalFile.writeTickets(List.of(normalQueue.toArray()));
        urgentFile.writeTickets(List.of(urgentQueue.toSortedArray()));
    }

    public TicketQueue getNormalQueue() {
        return normalQueue;
    }

    public TicketPriorityQueue getUrgentQueue() {
        return urgentQueue;
    }
}
