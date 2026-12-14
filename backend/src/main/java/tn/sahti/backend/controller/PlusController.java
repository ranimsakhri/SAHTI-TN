package tn.sahti.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.sahti.backend.dto.PlusDtos.*;
import tn.sahti.backend.service.PlusService;
import tn.sahti.backend.service.ProgressService;
import tn.sahti.backend.dto.DailyProgressDto;
import tn.sahti.backend.dto.ProfileDto;
import java.time.LocalDate;
import java.util.List;

@RestController @RequestMapping("/api") @RequiredArgsConstructor
public class PlusController {
    private final PlusService service;
    private final ProgressService progressService;
    @GetMapping("/recipes") @PreAuthorize("hasRole('CLIENT')") public List<PublicRecipeDto> recipes(){return service.publishedRecipes();}
    @GetMapping("/clients/{clientId}/progress") @PreAuthorize("hasAnyRole('COACH','NUTRITIONNISTE')") public List<DailyProgressDto> clientProgress(Authentication a,@PathVariable Long clientId){ service.authorizeClientProgress(a,clientId); LocalDate today=LocalDate.now(); return java.util.stream.IntStream.rangeClosed(0,6).mapToObj(day->progressService.dailyForClient(clientId,today.minusDays(6L-day))).toList(); }
    @GetMapping("/clients/{clientId}/profile") @PreAuthorize("hasAnyRole('COACH','NUTRITIONNISTE')") public ProfileDto clientProfile(Authentication a,@PathVariable Long clientId){ return service.authorizedClientProfile(a,clientId); }
    @GetMapping("/professionals/availability") @PreAuthorize("hasAnyRole('COACH','NUTRITIONNISTE')") public List<AvailabilitySlotDto> availability(Authentication a){ return service.availability(a); }
    @GetMapping("/professionals/profile") @PreAuthorize("hasAnyRole('COACH','NUTRITIONNISTE')") public ProfessionalProfileDto professionalProfile(Authentication a){ return service.professionalProfile(a); }
    @PutMapping("/professionals/profile") @PreAuthorize("hasAnyRole('COACH','NUTRITIONNISTE')") public ProfessionalProfileDto updateProfessionalProfile(Authentication a,@Valid @RequestBody ProfessionalProfileRequest request){ return service.updateProfessionalProfile(a,request); }
    @GetMapping("/professionals/{professionalId}/availability") @PreAuthorize("hasRole('CLIENT')") public List<AvailabilitySlotDto> clientAvailability(Authentication a,@PathVariable Long professionalId){ return service.clientAvailability(a,professionalId); }
    @PutMapping("/professionals/availability") @PreAuthorize("hasAnyRole('COACH','NUTRITIONNISTE')") public List<AvailabilitySlotDto> saveAvailability(Authentication a,@RequestBody List<AvailabilitySlotRequest> slots){ return service.saveAvailability(a,slots); }
    @GetMapping("/professionals") @PreAuthorize("hasRole('CLIENT')") public List<ProfessionalDto> professionals(@RequestParam String type) { return service.professionals(type); }
    @PostMapping("/payments/checkout") @PreAuthorize("hasRole('CLIENT')") public CheckoutSessionDto checkout(Authentication a,@RequestBody PurchaseRequest r){ return service.createCheckout(a,r); }
    @PostMapping("/payments/{reference}/verify") @PreAuthorize("hasRole('CLIENT')") public PaymentStatusDto verifyPayment(Authentication a,@PathVariable String reference){ return service.verifyPayment(a,reference); }
    @GetMapping("/subscriptions/me") public List<SubscriptionDto> subscriptions(Authentication a){ return service.mySubscriptions(a); }
    @PostMapping("/messages") public MessageDto send(Authentication a,@Valid @RequestBody MessageRequest r){ return service.sendMessage(a,r); }
    @GetMapping("/messages/unread-count") public UnreadMessageCountDto unreadMessages(Authentication a){ return service.unreadMessageCount(a); }
    @GetMapping("/messages") public List<MessageDto> messages(Authentication a,@RequestParam Long withUserId){ return service.conversation(a,withUserId); }
    @PostMapping("/appointments") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('CLIENT')") public AppointmentDto book(Authentication a,@Valid @RequestBody AppointmentRequest r){ return service.book(a,r); }
    @GetMapping("/appointments") public List<AppointmentDto> appointments(Authentication a){ return service.appointments(a); }
    @PatchMapping("/appointments/{id}") @PreAuthorize("hasAnyRole('COACH','NUTRITIONNISTE')") public AppointmentDto reviewAppointment(Authentication a,@PathVariable Long id,@RequestParam String status){ return service.reviewAppointment(a,id,status); }
    @PostMapping("/plans") @PreAuthorize("hasAnyRole('COACH','NUTRITIONNISTE')") public PlanDto createPlan(Authentication a,@RequestBody PlanRequest r){ return service.createPlan(a,r); }
    @GetMapping("/plans") public List<PlanDto> plans(Authentication a){ return service.myPlans(a); }
    @GetMapping("/notifications") public List<NotificationDto> notifications(Authentication a){ return service.myNotifications(a); }
    @PatchMapping("/notifications/{id}/read") @ResponseStatus(HttpStatus.NO_CONTENT) public void markRead(Authentication a,@PathVariable Long id){ service.readNotification(a,id); }
    @PostMapping("/reports") @ResponseStatus(HttpStatus.CREATED) public ReportDto report(Authentication a,@RequestBody ReportRequest r){ return service.submitReport(a,r); }
    @GetMapping("/reports/me") @PreAuthorize("hasRole('CLIENT')") public List<ReportDto> myReports(Authentication a){ return service.myReports(a); }
    @GetMapping("/admin/reports") @PreAuthorize("hasRole('ADMIN')") public List<ReportDto> reports(){ return service.allReports(); }
    @PatchMapping("/admin/reports/{id}/close") @PreAuthorize("hasRole('ADMIN')") public ReportDto closeReport(@PathVariable Long id){ return service.closeReport(id); }
}
