package tn.sahti.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class PlusDtos {
    private PlusDtos() {}
    public record ProfessionalDto(Long id, String name, String type, String specialty, String bio) {}
    public record ProfessionalProfileDto(String type, String specialty, String bio, String applicationStatus) {}
    public record ProfessionalProfileRequest(@NotBlank @Size(max=120) String specialty, @Size(max=1000) String bio) {}
    public record PurchaseRequest(String service, String period, boolean acceptedTerms, Long professionalId) {}
    public record CheckoutSessionDto(String paymentReference, String service, String period, int amountTnd) {}
    public record PaymentStatusDto(String status, SubscriptionDto subscription) {}
    public record SubscriptionDto(Long id, String service, String period, String status, LocalDate startDate, LocalDate endDate) {}
    public record MessageRequest(Long receiverId, String content) {}
    public record MessageDto(Long id, Long senderId, Long receiverId, String content, LocalDateTime sentAt) {}
    public record UnreadMessageCountDto(long count) {}
    public record AppointmentRequest(Long professionalId, @NotNull @Future LocalDateTime startsAt, String mode, String note) {}
    public record AppointmentDto(Long id, Long professionalId, String professionalName, Long clientId, String clientName, LocalDateTime startsAt, String status, String mode, String note) {}
    public record PlanRequest(Long clientId, String type, String title, String details, LocalDate startsOn, LocalDate endsOn) {}
    public record PlanDto(Long id, String type, String title, String details, LocalDate startsOn, LocalDate endsOn, Long professionalId) {}
    public record NotificationDto(Long id, String title, String body, boolean read, LocalDateTime createdAt) {}
    public record ReportRequest(Long reportedUserId, String category, String details) {}
    public record ReportDto(Long id, Long reporterId, Long reportedUserId, String category, String details, String status, LocalDateTime createdAt) {}
    public record AvailabilitySlotRequest(int weekday, LocalTime startsAt, LocalTime endsAt) {}
    public record AvailabilitySlotDto(Long id, int weekday, LocalTime startsAt, LocalTime endsAt) {}
    public record PublicRecipeDto(Long id,String name,String category,String description,String ingredients,String instructions,int prepMinutes,String imageUrl) {}
}
