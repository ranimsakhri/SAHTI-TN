package tn.sahti.backend.dto;

import tn.sahti.backend.entity.CoachingRequest;

import java.time.LocalDateTime;

public record CoachingRequestDto(
        Long id,
        Long clientId,
        String clientFirstName,
        String clientLastName,
        String clientEmail,
        String type,
        Long professionalId,
        String professionalName,
        String message,
        String status,
        boolean consentGiven,
        LocalDateTime createdAt
) {
    public static CoachingRequestDto from(CoachingRequest request) {
        return new CoachingRequestDto(
                request.getId(),
                request.getClient().getId(),
                request.getClient().getPrenom(),
                request.getClient().getNom(),
                request.getClient().getEmail(),
                request.getProfessionalType().name(),
                request.getProfessional() == null ? null : request.getProfessional().getId(),
                request.getProfessional() == null ? null : request.getProfessional().getPrenom() + " " + request.getProfessional().getNom(),
                request.getMessage(),
                request.getStatus().name(),
                request.isConsentGiven(),
                request.getCreatedAt()
        );
    }
}
