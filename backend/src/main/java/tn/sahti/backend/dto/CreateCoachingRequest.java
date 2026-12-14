package tn.sahti.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.sahti.backend.entity.Role;

public record CreateCoachingRequest(
        @NotNull Role type,
        @NotBlank @Size(min = 10, max = 500) String message,
        Long professionalId,
        boolean consentGiven
) {
    public CreateCoachingRequest(Role type, String message) { this(type, message, null, false); }
}
