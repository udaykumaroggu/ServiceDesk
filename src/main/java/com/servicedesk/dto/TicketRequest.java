package com.servicedesk.dto;

import com.servicedesk.model.TicketCategory;
import com.servicedesk.model.TicketPriority;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TicketRequest(
        @NotBlank(message = "Title is required")
        @Size(min = 3, max = 120, message = "Title must contain 3 to 120 characters")
        String title,

        @NotBlank(message = "Description is required")
        @Size(min = 10, max = 2000, message = "Description must contain 10 to 2000 characters")
        String description,

        @NotBlank(message = "Requester email is required")
        @Email(message = "Enter a valid requester email")
        @Size(max = 180, message = "Email cannot exceed 180 characters")
        String requesterEmail,

        @NotNull(message = "Category is required")
        TicketCategory category,

        @NotNull(message = "Priority is required")
        TicketPriority priority
) {
    // Trim before validation so whitespace does not satisfy length checks.
    public TicketRequest {
        if (title != null) title = title.trim();
        if (description != null) description = description.trim();
        if (requesterEmail != null) requesterEmail = requesterEmail.trim();
    }
}
