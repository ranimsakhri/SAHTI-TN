package tn.sahti.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.sahti.backend.dto.CoachingRequestDto;
import tn.sahti.backend.dto.CreateCoachingRequest;
import tn.sahti.backend.entity.CoachingRequest;
import tn.sahti.backend.entity.CoachingRequestStatus;
import tn.sahti.backend.entity.Role;
import tn.sahti.backend.entity.User;
import tn.sahti.backend.repository.CoachingRequestRepository;
import tn.sahti.backend.repository.UserRepository;
import tn.sahti.backend.repository.ProfessionalApplicationRepository;
import tn.sahti.backend.repository.ProfessionalAvailabilityRepository;
import tn.sahti.backend.entity.AppNotification;
import tn.sahti.backend.entity.ApplicationStatus;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CoachingRequestService {

    private final CoachingRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final ProfessionalApplicationRepository applicationRepository;
    private final tn.sahti.backend.repository.AppNotificationRepository notificationRepository;
    private final ProfessionalAvailabilityRepository availabilityRepository;

    @Transactional
    public List<CoachingRequestDto> createBatch(Authentication authentication, List<CreateCoachingRequest> requests) {
        if (requests == null || requests.isEmpty() || requests.size() > 2
                || requests.stream().map(CreateCoachingRequest::type).distinct().count() != requests.size())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choisissez un ou deux types d’accompagnement différents");
        return requests.stream().map(request -> create(authentication, request)).toList();
    }

    @Transactional
    public CoachingRequestDto create(Authentication authentication, CreateCoachingRequest request) {
        if (request.type() != Role.NUTRITIONNISTE && request.type() != Role.COACH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type de professionnel invalide");
        }
        if (request.message() == null || request.message().trim().length() < 10)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Décrivez votre besoin en au moins 10 caractères");

        var client = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte client introuvable"));
        if (!request.consentGiven()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le consentement du client est requis pour transmettre sa demande au professionnel");
        }
        User professional = null;
        List<User> recipients;
        if (request.professionalId() != null) {
            professional = userRepository.findById(request.professionalId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Professionnel introuvable"));
            var application = applicationRepository.findByUser(professional)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Professionnel non validé"));
            if (professional.getRole() != request.type() || professional.getStatus() != tn.sahti.backend.entity.UserStatus.ACTIF
                    || application.getStatus() != tn.sahti.backend.entity.ApplicationStatus.APPROUVE) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Professionnel non disponible");
            }
            recipients = List.of(professional);
        } else {
            recipients = applicationRepository.findByStatusOrderBySubmittedAtDesc(ApplicationStatus.APPROUVE).stream()
                    .filter(app -> app.getType() == request.type() && app.getUser().getStatus() == tn.sahti.backend.entity.UserStatus.ACTIF)
                    .map(tn.sahti.backend.entity.ProfessionalApplication::getUser)
                    .toList();
            if (recipients.isEmpty())
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Aucun professionnel actif et validé de cette spécialité n'est disponible");
        }
        var coachingRequest = CoachingRequest.builder()
                .client(client)
                .professional(professional)
                .consentGiven(true)
                .professionalType(request.type())
                .message(request.message() == null ? null : request.message().trim())
                .status(CoachingRequestStatus.EN_ATTENTE)
                .build();
        CoachingRequest saved = requestRepository.save(coachingRequest);
        recipients.forEach(pro -> notificationRepository.save(AppNotification.builder().user(pro)
                .title("Nouvelle demande d’accompagnement")
                .body("Une demande de " + (request.type() == Role.COACH ? "coaching sportif" : "suivi nutritionnel") + " attend votre réponse.")
                .read(false).createdAt(java.time.LocalDateTime.now()).build()));
        return CoachingRequestDto.from(saved);
    }

    @Transactional(readOnly = true)
    public List<CoachingRequestDto> inbox(Authentication authentication) {
        Role professionalType = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .filter(authority -> authority.equals("ROLE_COACH") || authority.equals("ROLE_NUTRITIONNISTE"))
                .map(authority -> Role.valueOf(authority.substring("ROLE_".length())))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Accès réservé aux professionnels"));

        User professional = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte professionnel introuvable"));
        var clientsAlreadyAccepted = requestRepository.findClientIdsWithAcceptedRequest(
                CoachingRequestStatus.ACCEPTEE);
        return requestRepository.findAllByProfessionalTypeOrderByCreatedAtDesc(professionalType).stream()
                .filter(request -> request.isConsentGiven())
                .filter(request -> request.getStatus() != CoachingRequestStatus.EN_ATTENTE
                        || !clientsAlreadyAccepted.contains(request.getClient().getId()))
                .filter(request -> {
                    if (request.getProfessional() != null) {
                        return request.getProfessional().getId().equals(professional.getId());
                    }
                    return request.getStatus() == CoachingRequestStatus.EN_ATTENTE
                            && !clientsAlreadyAccepted.contains(request.getClient().getId());
                })
                .map(CoachingRequestDto::from)
                .toList();
    }

    @Transactional
    public CoachingRequestDto review(Authentication authentication, Long id, String status) {
        if (!"ACCEPTEE".equals(status) && !"REFUSEE".equals(status))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Statut de demande invalide");
        Role role = authentication.getAuthorities().stream().map(a -> a.getAuthority())
                .filter(a -> a.equals("ROLE_COACH") || a.equals("ROLE_NUTRITIONNISTE"))
                .map(a -> Role.valueOf(a.substring(5))).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès réservé aux professionnels"));
        CoachingRequest request = requestRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable"));
        if (request.getProfessionalType() != role) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Demande destinée à un autre type de professionnel");
        if (!request.isConsentGiven()) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Le client n’a pas autorisé le partage de ses informations");
        if (request.getStatus() != CoachingRequestStatus.EN_ATTENTE) throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette demande a déjà été traitée");
        if (status.equals("ACCEPTEE") && request.getProfessional()!=null && !request.getProfessional().getEmail().equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cette demande est attribuée à un autre professionnel");
        }
        if (request.getProfessional()!=null && !request.getProfessional().getEmail().equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cette demande est attribuée à un autre professionnel");
        }
        User actingProfessional = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte professionnel introuvable"));
        // Serialize decisions for the same client, even when two professionals act on
        // two separate pending requests at the same time.
        User client = userRepository.findByIdForUpdate(request.getClient().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte client introuvable"));
        if (status.equals("ACCEPTEE")
                && requestRepository.existsByClientAndStatus(
                        client, CoachingRequestStatus.ACCEPTEE)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ce client est déjà accepté pour un suivi. Aucune autre demande ne peut être acceptée.");
        }
        if (status.equals("ACCEPTEE") && availabilityRepository.findAllByProfessionalOrderByWeekdayAscStartsAtAsc(actingProfessional).isEmpty())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Enregistrez au moins un créneau hebdomadaire avant d’accepter une demande");
        if (request.getProfessional()==null) request.setProfessional(actingProfessional);
        request.setStatus(CoachingRequestStatus.valueOf(status));
        notificationRepository.save(tn.sahti.backend.entity.AppNotification.builder().user(request.getClient())
                .title("Réponse à votre demande d’accompagnement")
                .body("Votre demande a été "+(status.equals("ACCEPTEE")?"acceptée":"refusée")+".")
                .read(false).createdAt(java.time.LocalDateTime.now()).build());
        return CoachingRequestDto.from(request);
    }

    @Transactional(readOnly = true)
    public List<CoachingRequestDto> mine(Authentication authentication) {
        User client=userRepository.findByEmail(authentication.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Compte client introuvable"));
        return requestRepository.findAllByClientOrderByCreatedAtDesc(client).stream().map(CoachingRequestDto::from).toList();
    }

    @Transactional
    public CoachingRequestDto setConsent(Authentication authentication,Long id,boolean consentGiven) {
        User client=userRepository.findByEmail(authentication.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Compte client introuvable"));
        CoachingRequest request=requestRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Demande introuvable"));
        if(!request.getClient().getId().equals(client.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Cette demande ne vous appartient pas");
        request.setConsentGiven(consentGiven);
        return CoachingRequestDto.from(request);
    }
}
