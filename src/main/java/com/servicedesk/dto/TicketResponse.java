package com.servicedesk.dto;

import com.servicedesk.model.*;
import java.time.Instant;

public record TicketResponse(
        Long id, Long version, String title, String description,
        String requesterEmail, TicketCategory category, TicketPriority priority,
        TicketStatus status, String assigneeEmail, Instant createdAt, Instant updatedAt
) {
    public static TicketResponse from(Ticket ticket) {
        return new TicketResponse(ticket.getId(), ticket.getVersion(),
                ticket.getTitle(), ticket.getDescription(), ticket.getRequesterEmail(),
                ticket.getCategory(), ticket.getPriority(), ticket.getStatus(),
                ticket.getAssigneeEmail(), ticket.getCreatedAt(), ticket.getUpdatedAt());
    }
}
