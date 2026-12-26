package com.servicedesk.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AssignmentRequest(
        @NotBlank(message = "Agent email is required")
        @Email(message = "Enter a valid agent email")
        @Size(max = 180, message = "Email cannot exceed 180 characters")
        String assigneeEmail
) {
    public AssignmentRequest {
        if (assigneeEmail != null) assigneeEmail = assigneeEmail.trim();
    }
}
