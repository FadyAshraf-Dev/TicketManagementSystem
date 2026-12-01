package org.example.ticketmanagementsystem.model;

import java.time.LocalDateTime;

public class Ticket {
    private String id;
    private String customerName;
    private String description;
    private int priority;        // 1 = low ... 5 = critical
    private String status;       // "OPEN", "IN_PROGRESS", "RESOLVED"
    private LocalDateTime createdAt;

    public Ticket() {} // required by Gson for deserialization

    public Ticket(String id, String customerName, String description, int priority) {
        this.id = id;
        this.customerName = customerName;
        this.description = description;
        this.priority = priority;
        this.status = "OPEN";
        this.createdAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return String.format("[%s] %s (priority=%d, status=%s)", id, description, priority, status);
    }
}
