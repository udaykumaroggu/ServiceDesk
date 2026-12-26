package com.servicedesk.exception;

public class TicketNotFoundException extends RuntimeException {
    public TicketNotFoundException(long id) {
        super("Ticket with ID " + id + " was not found.");
    }
}
