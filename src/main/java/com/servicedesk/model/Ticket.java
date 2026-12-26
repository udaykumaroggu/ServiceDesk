package com.servicedesk.model;

import com.servicedesk.exception.InvalidTicketStateException;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;

@Entity
@Table(name = "tickets", indexes = {
    @Index(name = "idx_ticket_status", columnList = "status"),
    @Index(name = "idx_ticket_priority", columnList = "priority"),
    @Index(name = "idx_ticket_category", columnList = "category"),
    @Index(name = "idx_ticket_created", columnList = "created_at")
})
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(name = "requester_email", nullable = false, length = 180)
    private String requesterEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketStatus status;

    @Column(name = "assignee_email", length = 180)
    private String assigneeEmail;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // JPA requires a no-argument constructor.
    protected Ticket() {}

    public Ticket(String title, String description, String requesterEmail,
                  TicketCategory category, TicketPriority priority) {
        this.status = TicketStatus.OPEN;
        setDetails(title, description, requesterEmail, category, priority);
    }

    public void edit(String title, String description, String requesterEmail,
                     TicketCategory category, TicketPriority priority) {
        if (!status.canEdit()) {
            throw new InvalidTicketStateException("Only OPEN or IN_PROGRESS tickets can be edited.");
        }
        setDetails(title, description, requesterEmail, category, priority);
    }

    private void setDetails(String title, String description, String requesterEmail,
                            TicketCategory category, TicketPriority priority) {
        this.title = Objects.requireNonNull(title).trim();
        this.description = Objects.requireNonNull(description).trim();
        this.requesterEmail = Objects.requireNonNull(requesterEmail).trim().toLowerCase(Locale.ROOT);
        this.category = Objects.requireNonNull(category);
        this.priority = Objects.requireNonNull(priority);
    }

    public void assign(String agentEmail) {
        if (!status.canEdit()) {
            throw new InvalidTicketStateException("Only OPEN or IN_PROGRESS tickets can be assigned.");
        }
        this.assigneeEmail = Objects.requireNonNull(agentEmail).trim().toLowerCase(Locale.ROOT);
    }

    public void changeStatus(TicketStatus next) {
        if (!status.canMoveTo(next)) {
            throw new InvalidTicketStateException("Cannot change status from " + status + " to " + next + ".");
        }
        if (next == TicketStatus.IN_PROGRESS && (assigneeEmail == null || assigneeEmail.isBlank())) {
            throw new InvalidTicketStateException("Assign an agent before moving the ticket to IN_PROGRESS.");
        }
        status = next;
    }

    public void ensureDeletable() {
        if (status != TicketStatus.OPEN) {
            throw new InvalidTicketStateException("Only OPEN tickets can be deleted. Keep other tickets for history.");
        }
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getVersion() { return version; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getRequesterEmail() { return requesterEmail; }
    public TicketCategory getCategory() { return category; }
    public TicketPriority getPriority() { return priority; }
    public TicketStatus getStatus() { return status; }
    public String getAssigneeEmail() { return assigneeEmail; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
