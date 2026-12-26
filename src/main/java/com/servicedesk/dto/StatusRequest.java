package com.servicedesk.dto;

import com.servicedesk.model.TicketStatus;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull(message = "Status is required") TicketStatus status) {}
