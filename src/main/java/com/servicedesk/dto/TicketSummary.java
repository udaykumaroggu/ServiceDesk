package com.servicedesk.dto;

public record TicketSummary(long total, long open, long inProgress, long resolved, long closed) {}
