package com.servicedesk;

import com.servicedesk.exception.InvalidTicketStateException;
import com.servicedesk.model.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TicketDomainTest {
    private Ticket ticket() {
        return new Ticket("VPN access request", "The VPN client is unable to connect.",
                "USER@Example.com", TicketCategory.NETWORK, TicketPriority.HIGH);
    }

    @Test
    void newTicketStartsOpenAndNormalizesEmail() {
        Ticket ticket = ticket();
        assertEquals(TicketStatus.OPEN, ticket.getStatus());
        assertEquals("user@example.com", ticket.getRequesterEmail());
        assertNull(ticket.getAssigneeEmail());
        assertDoesNotThrow(ticket::ensureDeletable);
    }

    @Test
    void cannotStartWorkWithoutAssignmentOrSkipSteps() {
        Ticket ticket = ticket();
        assertThrows(InvalidTicketStateException.class, () -> ticket.changeStatus(TicketStatus.IN_PROGRESS));
        assertThrows(InvalidTicketStateException.class, () -> ticket.changeStatus(TicketStatus.CLOSED));
        assertEquals(TicketStatus.OPEN, ticket.getStatus());
    }

    @Test
    void assignedTicketCanResolveReopenAndClose() {
        Ticket ticket = ticket();
        ticket.assign("Agent@Example.com");
        assertEquals("agent@example.com", ticket.getAssigneeEmail());
        ticket.changeStatus(TicketStatus.IN_PROGRESS);
        assertThrows(InvalidTicketStateException.class, ticket::ensureDeletable);
        ticket.changeStatus(TicketStatus.RESOLVED);
        ticket.changeStatus(TicketStatus.IN_PROGRESS);
        ticket.changeStatus(TicketStatus.RESOLVED);
        ticket.changeStatus(TicketStatus.CLOSED);
        assertEquals(TicketStatus.CLOSED, ticket.getStatus());
        assertThrows(InvalidTicketStateException.class, () -> ticket.changeStatus(TicketStatus.OPEN));
        assertThrows(InvalidTicketStateException.class, () -> ticket.assign("other@example.com"));
        assertThrows(InvalidTicketStateException.class, () -> ticket.edit("Updated", "A new description",
                "user@example.com", TicketCategory.OTHER, TicketPriority.LOW));
    }
}
