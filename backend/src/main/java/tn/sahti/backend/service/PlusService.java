package tn.sahti.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.sahti.backend.dto.PlusDtos.*;
import tn.sahti.backend.dto.AiDtos.ConfirmSuggestionRequest;
import tn.sahti.backend.dto.ProfileDto;
import tn.sahti.backend.entity.*;
import tn.sahti.backend.repository.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class PlusService {
    private final UserRepository users;
    private final ProfessionalApplicationRepository applications;
    private final SubscriptionRepository subscriptions;
    private final DemoPaymentRepository demoPayments;
    private final AppointmentRepository appointments;
    private final DirectMessageRepository messages;
    private final WellnessPlanRepository plans;
    private final AppNotificationRepository notifications;
    private final CoachingRequestRepository coachingRequests;
    private final ReportRepository reports;
    private final ProfessionalAvailabilityRepository availabilityRepository;
    private final RecipeRepository recipes;
    private final ClientProfileRepository clientProfiles;

    private User current(Authentication auth) {
        return users.findByEmail(auth.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable"));
    }
    private User user(Long id) { return users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable")); }
    private void requireClient(User u) { if (u.getRole()!=Role.CLIENT) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Fonction rÃƒÂ©servÃƒÂ©e au client"); }
    private void requirePro(User u) {
        if (u.getRole()!=Role.COACH && u.getRole()!=Role.NUTRITIONNISTE) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Fonction rÃƒÂ©servÃƒÂ©e au professionnel");
        var application=applications.findByUser(u);
        if(u.getStatus()!=UserStatus.ACTIF || application.isEmpty() || application.get().getStatus()!=ApplicationStatus.APPROUVE)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Votre profil professionnel doit ÃƒÂªtre validÃƒÂ© et actif");
    }
    private boolean premium(User u) { return subscriptions.findFirstByUserAndStatusAndEndDateGreaterThanEqualOrderByEndDateDesc(u,"ACTIF",LocalDate.now()).isPresent(); }
    private void requirePremium(User u) { if (!premium(u)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Un abonnement Premium actif est requis"); }
    @Transactional(readOnly=true)
    public void requirePremiumAccess(Authentication auth) {
        User user=current(auth);
        requireClient(user);
        requirePremium(user);
    }
    private boolean accepted(User client, User pro) {
        Role type=pro.getRole();
        return coachingRequests.findAllByProfessionalTypeOrderByCreatedAtDesc(type).stream()
                .anyMatch(r -> r.getClient().getId().equals(client.getId()) && r.getProfessional() != null
                        && r.getProfessional().getId().equals(pro.getId()) && r.isConsentGiven()
                        && r.getStatus()==CoachingRequestStatus.ACCEPTEE);
    }
    private void requireLinkedPremium(User client, User pro) {
        requirePremium(client);
        requirePro(pro);
        boolean productAllowsProfessional=subscriptions.findAllByUserAndStatusAndEndDateGreaterThanEqual(client,"ACTIF",LocalDate.now())
                .stream().anyMatch(s -> s.getService().equals("DUO") || s.getService().equals(pro.getRole().name()));
        if(!productAllowsProfessional) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Votre formule Premium ne comprend pas ce type de professionnel");
        var app=applications.findByUser(pro);
        if (pro.getStatus()!=UserStatus.ACTIF || app.isEmpty() || app.get().getStatus()!=ApplicationStatus.APPROUVE)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Professionnel non validÃƒÂ©");
        if (!accepted(client,pro)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"La demande dÃ¢â‚¬â„¢accompagnement doit ÃƒÂªtre acceptÃƒÂ©e avant ce parcours");
    }
    private void requirePremiumAppointmentAccess(User client,User pro) {
        requirePremium(client);
        requirePro(pro);
        if(!accepted(client,pro)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"A request accepted with this professional is required for an appointment");
    }

    @Transactional(readOnly=true)
    public void authorizeClientProgress(Authentication auth,Long clientId) {
        User pro=current(auth); User client=user(clientId); requireLinkedPremium(client,pro);
    }
    @Transactional(readOnly=true)
    public ProfileDto authorizedClientProfile(Authentication auth,Long clientId) {
        User pro=current(auth); User client=user(clientId); requireLinkedPremium(client,pro);
        return ProfileDto.from(client,clientProfiles.findByUserId(clientId).orElse(null));
    }
    private void notify(User user,String title,String body) {
        notifications.save(AppNotification.builder().user(user).title(title).body(body).read(false).createdAt(LocalDateTime.now()).build());
    }

    @Transactional(readOnly=true)
    public ProfessionalProfileDto professionalProfile(Authentication auth) {
        User pro=current(auth); requirePro(pro);
        ProfessionalApplication app=applications.findByUser(pro).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Profil professionnel introuvable"));
        return new ProfessionalProfileDto(app.getType().name(),app.getSpecialite(),app.getBio(),app.getStatus().name());
    }

    @Transactional
    public ProfessionalProfileDto updateProfessionalProfile(Authentication auth,ProfessionalProfileRequest request) {
        User pro=current(auth); requirePro(pro);
        if(request==null || request.specialty()==null || request.specialty().isBlank() || request.specialty().length()>120 || (request.bio()!=null && request.bio().length()>1000))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"SpÃƒÆ’Ã‚Â©cialitÃƒÆ’Ã‚Â© requise et biographie limitÃƒÆ’Ã‚Â©e ÃƒÆ’Ã‚Â  1000 caractÃƒÆ’Ã‚Â¨res");
        ProfessionalApplication app=applications.findByUser(pro).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Profil professionnel introuvable"));
        app.setSpecialite(request.specialty().trim()); app.setBio(request.bio()==null?null:request.bio().trim());
        return new ProfessionalProfileDto(app.getType().name(),app.getSpecialite(),app.getBio(),app.getStatus().name());
    }

    @Transactional(readOnly=true)
    public List<AvailabilitySlotDto> availability(Authentication auth) {
        User pro=current(auth); requirePro(pro);
        return availabilityRepository.findAllByProfessionalOrderByWeekdayAscStartsAtAsc(pro).stream()
                .map(s -> new AvailabilitySlotDto(s.getId(),s.getWeekday(),s.getStartsAt(),s.getEndsAt())).toList();
    }

    @Transactional(readOnly=true)
    public List<AvailabilitySlotDto> clientAvailability(Authentication auth,Long professionalId) {
        User client=current(auth); requireClient(client); User pro=user(professionalId); requirePremiumAppointmentAccess(client,pro);
        return availabilityRepository.findAllByProfessionalOrderByWeekdayAscStartsAtAsc(pro).stream()
                .map(s -> new AvailabilitySlotDto(s.getId(),s.getWeekday(),s.getStartsAt(),s.getEndsAt())).toList();
    }

    @Transactional
    public List<AvailabilitySlotDto> saveAvailability(Authentication auth,List<AvailabilitySlotRequest> slots) {
        User pro=current(auth); requirePro(pro);
        if(slots==null || slots.size()>42) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Maximum 42 crÃƒÂ©neaux");
        for(var s:slots) if(s==null || s.weekday()<1 || s.weekday()>7 || s.startsAt()==null || s.endsAt()==null || !s.endsAt().isAfter(s.startsAt()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Chaque crÃƒÂ©neau doit avoir un jour et des heures valides");
        for(int i=0;i<slots.size();i++) for(int j=i+1;j<slots.size();j++) {
            var a=slots.get(i); var b=slots.get(j);
            if(a.weekday()==b.weekday() && a.startsAt().isBefore(b.endsAt()) && b.startsAt().isBefore(a.endsAt()))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Les crÃƒÂ©neaux dÃ¢â‚¬â„¢un mÃƒÂªme jour ne peuvent pas se chevaucher");
        }
        availabilityRepository.deleteAllByProfessional(pro);
        var saved=availabilityRepository.saveAll(slots.stream().map(s->ProfessionalAvailability.builder().professional(pro).weekday(s.weekday()).startsAt(s.startsAt()).endsAt(s.endsAt()).build()).toList());
        return saved.stream().map(s->new AvailabilitySlotDto(s.getId(),s.getWeekday(),s.getStartsAt(),s.getEndsAt())).toList();
    }

    @Transactional(readOnly=true)
    public List<ProfessionalDto> professionals(String type) {
        Role role;
        try { role=Role.valueOf(type.toUpperCase()); } catch(Exception e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Type attendu : COACH ou NUTRITIONNISTE"); }
        if (role!=Role.COACH && role!=Role.NUTRITIONNISTE) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Type attendu : COACH ou NUTRITIONNISTE");
        return applications.findByStatusOrderBySubmittedAtDesc(ApplicationStatus.APPROUVE).stream()
                .filter(a -> a.getType()==role && a.getUser().getStatus()==UserStatus.ACTIF)
                .map(a -> new ProfessionalDto(a.getUser().getId(),a.getUser().getPrenom()+" "+a.getUser().getNom(),role.name(),a.getSpecialite(),a.getBio()))
                .toList();
    }
    @Transactional(readOnly=true)
    public List<PublicRecipeDto> publishedRecipes() {
        return recipes.findAllByOrderByNameAsc().stream().filter(Recipe::isPublished)
                .map(r->new PublicRecipeDto(r.getId(),r.getName(),r.getCategory(),r.getDescription(),r.getIngredients(),r.getInstructions(),r.getPrepMinutes(),r.getPhotoPath()==null?null:"http://localhost:8081/api/recipes/"+r.getId()+"/image")).toList();
    }
    @Transactional
    public CheckoutSessionDto createCheckout(Authentication auth, PurchaseRequest request) {
        User u=current(auth); requireClient(u); validatePurchase(request);
        List<CoachingRequest> acceptedRequests=coachingRequests.findAllByClientOrderByCreatedAtDesc(u).stream()
                .filter(r->r.getStatus()==CoachingRequestStatus.ACCEPTEE && r.isConsentGiven() && r.getProfessional()!=null).toList();
        if("DUO".equals(request.service())) {
            boolean hasCoach=acceptedRequests.stream().anyMatch(r->r.getProfessionalType()==Role.COACH);
            boolean hasNutrition=acceptedRequests.stream().anyMatch(r->r.getProfessionalType()==Role.NUTRITIONNISTE);
            if(!hasCoach||!hasNutrition) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Une demande acceptee pour chaque specialite est requise pour la formule Duo");
        } else {
            if(request.professionalId()==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Choisissez le professionnel ayant accept? votre demande");
            User pro=user(request.professionalId()); requirePro(pro);
            if(!pro.getRole().name().equals(request.service()) || !coachingRequests.existsByClientAndProfessionalAndProfessionalTypeAndStatusAndConsentGivenTrue(u,pro,pro.getRole(),CoachingRequestStatus.ACCEPTEE))
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Une demande acceptee avec ce professionnel est requise avant la souscription");
        }
        boolean alreadyActive=subscriptions.findAllByUserAndStatusAndEndDateGreaterThanEqual(u,"ACTIF",LocalDate.now()).stream()
                .anyMatch(s->"DUO".equals(request.service()) || "DUO".equals(s.getService()) || s.getService().equals(request.service()));
        if(alreadyActive) throw new ResponseStatusException(HttpStatus.CONFLICT,"Un abonnement actif couvre deja cette formule");
        int amount=price(request.service(),request.period());
        String reference="DEMO-"+UUID.randomUUID();
        demoPayments.save(DemoPayment.builder().user(u).reference(reference).service(request.service()).period(request.period()).amountTnd(amount).status("EN_ATTENTE").createdAt(LocalDateTime.now()).build());
        return new CheckoutSessionDto(reference,request.service(),request.period(),amount);
    }

    @Transactional
    public PaymentStatusDto verifyPayment(Authentication auth,String reference) {
        User u=current(auth); requireClient(u);
        DemoPayment payment=demoPayments.findByReference(reference).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Paiement introuvable"));
        if(!payment.getUser().getId().equals(u.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Paiement non associe a  ce compte");
        if(payment.getUsedAt()!=null) {
            Subscription existing=subscriptions.findByPaymentReference(reference).orElse(null);
            return new PaymentStatusDto("ACTIF",existing==null?null:new SubscriptionDto(existing.getId(),existing.getService(),existing.getPeriod(),existing.getStatus(),existing.getStartDate(),existing.getEndDate()));
        }
        if(!reference.startsWith("DEMO-")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Reference de simulation invalide");
        LocalDate start=LocalDate.now(); LocalDate end=start.plusMonths(payment.getPeriod().equals("ANNUEL")?12:1);
        Subscription saved=subscriptions.save(Subscription.builder().user(u).service(payment.getService()).period(payment.getPeriod()).status("ACTIF").startDate(start).endDate(end).paymentReference(reference).build());
        payment.setStatus("SIMULATION"); payment.setUsedAt(LocalDateTime.now());
        notify(u,"Simulation abonnement activee","Aucun paiement reel n a ete effectue. Votre formule "+payment.getService()+" est active jusqu au "+end+".");
        return new PaymentStatusDto("ACTIF",new SubscriptionDto(saved.getId(),saved.getService(),saved.getPeriod(),saved.getStatus(),start,end));
    }
    private void validatePurchase(PurchaseRequest r) {
        if (r==null || !List.of("NUTRITIONNISTE","COACH","DUO").contains(r.service()) || !List.of("MENSUEL","ANNUEL").contains(r.period()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Formule ou pÃƒÂ©riode invalide");
        if(!r.acceptedTerms()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"LÃ¢â‚¬â„¢acceptation des conditions est requise");
    }
    private int price(String service,String period) { return period.equals("ANNUEL") ? (service.equals("DUO")?400:200) : (service.equals("DUO")?35:20); }
    @Transactional(readOnly=true)
    public List<SubscriptionDto> mySubscriptions(Authentication auth) {
        return subscriptions.findAllByUserOrderByStartDateDesc(current(auth)).stream().map(s -> new SubscriptionDto(s.getId(),s.getService(),s.getPeriod(),s.getEndDate().isBefore(LocalDate.now())?"EXPIRE":s.getStatus(),s.getStartDate(),s.getEndDate())).toList();
    }
    @Transactional
    public MessageDto sendMessage(Authentication auth, MessageRequest r) {
        User sender=current(auth); User receiver=user(r.receiverId());
        User client=sender.getRole()==Role.CLIENT?sender:receiver; User pro=sender.getRole()==Role.CLIENT?receiver:sender;
        requireLinkedPremium(client,pro);
        if(r.content()==null || r.content().isBlank() || r.content().length()>2000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Message requis (2000 caractÃƒÂ¨res maximum)");
        var saved=messages.save(DirectMessage.builder().sender(sender).receiver(receiver).content(r.content().trim()).sentAt(LocalDateTime.now()).build());
        notify(receiver,"Nouveau message",sender.getPrenom()+" vous a envoyÃƒÂ© un message.");
        return new MessageDto(saved.getId(),sender.getId(),receiver.getId(),saved.getContent(),saved.getSentAt());
    }
    @Transactional
    public List<MessageDto> conversation(Authentication auth,Long otherId) {
        User me=current(auth), other=user(otherId); User client=me.getRole()==Role.CLIENT?me:other; User pro=me.getRole()==Role.CLIENT?other:me;
        requireLinkedPremium(client,pro);
        var conversation=messages.findAllBySenderAndReceiverOrSenderAndReceiverOrderBySentAtAsc(me,other,other,me);
        conversation.stream().filter(m->m.getReceiver().getId().equals(me.getId())&&m.getReadAt()==null).forEach(m->m.setReadAt(LocalDateTime.now()));
        return conversation.stream().map(m->new MessageDto(m.getId(),m.getSender().getId(),m.getReceiver().getId(),m.getContent(),m.getSentAt())).toList();
    }
    @Transactional(readOnly=true)
    public UnreadMessageCountDto unreadMessageCount(Authentication auth) {
        User me=current(auth);
        if(me.getRole()==Role.CLIENT) requireClient(me); else requirePro(me);
        long count=messages.findAllByReceiverAndReadAtIsNull(me).stream().filter(message -> {
            User client=me.getRole()==Role.CLIENT?me:message.getSender();
            User pro=me.getRole()==Role.CLIENT?message.getSender():me;
            try { requireLinkedPremium(client,pro); return true; }
            catch (ResponseStatusException denied) { return false; }
        }).count();
        return new UnreadMessageCountDto(count);
    }
    @Transactional
    public AppointmentDto book(Authentication auth,AppointmentRequest r) {
        User client=current(auth); requireClient(client); User pro=user(r.professionalId()); requirePremiumAppointmentAccess(client,pro);
        if(r.startsAt()==null || !r.startsAt().isAfter(LocalDateTime.now()) || !List.of("EN_LIGNE","PRESENTIEL").contains(r.mode())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Date future et mode de rendez-vous valides requis");
        if(r.startsAt().getSecond()!=0 || r.startsAt().getNano()!=0 || r.startsAt().getMinute()%30!=0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Les rendez-vous commencent par crÃƒÂ©neaux de 30 minutes");
        var slot=availabilityRepository.findAllByProfessionalOrderByWeekdayAscStartsAtAsc(pro).stream()
                .filter(s->s.getWeekday()==r.startsAt().getDayOfWeek().getValue())
                .filter(s->!r.startsAt().toLocalTime().isBefore(s.getStartsAt()) && r.startsAt().toLocalTime().plusMinutes(30).compareTo(s.getEndsAt())<=0)
                .findFirst();
        if(slot.isEmpty()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Ce professionnel nÃ¢â‚¬â„¢est pas disponible ÃƒÂ  cette heure");
        if(appointments.countOverlappingAppointments(pro,r.startsAt().plusMinutes(30),r.startsAt().minusMinutes(30)) > 0)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Ce crÃƒÂ©neau vient dÃ¢â‚¬â„¢ÃƒÂªtre rÃƒÂ©servÃƒÂ©");
        var saved=appointments.save(Appointment.builder().client(client).professional(pro).startsAt(r.startsAt()).mode(r.mode()).status("DEMANDE").note(r.note()).build());
        notify(pro,"Demande de rendez-vous",client.getPrenom()+" demande un rendez-vous.");
        return appointmentDto(saved);
    }
    @Transactional(readOnly=true)
    public List<AppointmentDto> appointments(Authentication auth) {
        User me=current(auth);
        if(me.getRole()==Role.CLIENT) {
            return appointments.findAllByClientOrProfessionalOrderByStartsAtDesc(me,me).stream()
                    .filter(a -> a.getClient().getId().equals(me.getId()))
                    .filter(a -> {
                        try { requirePremiumAppointmentAccess(me,a.getProfessional()); return true; }
                        catch (ResponseStatusException denied) { return false; }
                    }).map(this::appointmentDto).toList();
        }
        requirePro(me);
        return appointments.findAllByClientOrProfessionalOrderByStartsAtDesc(me,me).stream()
                .filter(a -> {
                    try { requirePremiumAppointmentAccess(a.getClient(),me); return true; }
                    catch (ResponseStatusException denied) { return false; }
                })
                .map(this::appointmentDto).toList();
    }
    private AppointmentDto appointmentDto(Appointment a) { return new AppointmentDto(a.getId(),a.getProfessional().getId(),a.getProfessional().getPrenom()+" "+a.getProfessional().getNom(),a.getClient().getId(),a.getClient().getPrenom()+" "+a.getClient().getNom(),a.getStartsAt(),a.getStatus(),a.getMode(),a.getNote()); }
    @Transactional
    public PlanDto createPlan(Authentication auth,PlanRequest r) {
        User pro=current(auth); requirePro(pro); User client=user(r.clientId()); requireLinkedPremium(client,pro);
        String type=r.type()==null?"":r.type().toUpperCase();
        if(!((pro.getRole()==Role.NUTRITIONNISTE && type.equals("NUTRITION")) || (pro.getRole()==Role.COACH && type.equals("SPORT")))) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Type de plan incompatible avec votre rÃƒÂ´le");
        if(r.title()==null || r.title().isBlank() || r.details()==null || r.details().isBlank() || r.startsOn()==null || r.endsOn()==null || r.endsOn().isBefore(r.startsOn())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Plan incomplet ou dates invalides");
        var p=plans.save(WellnessPlan.builder().client(client).professional(pro).type(type).title(r.title().trim()).details(r.details()).startsOn(r.startsOn()).endsOn(r.endsOn()).createdAt(LocalDateTime.now()).build());
        notify(client,"Nouveau plan personnalisé","Votre professionnel a publié un plan "+type.toLowerCase()+".");
        return planDto(p);
    }
    @Transactional(readOnly=true)
    public List<PlanDto> myPlans(Authentication auth) {
        User me=current(auth);
        List<WellnessPlan> items;
        if(me.getRole()==Role.CLIENT) {
            // A plan already assigned to this client remains readable after publication,
            // even if the subscription or sharing consent later changes.
            items=plans.findAllByClientOrderByCreatedAtDesc(me);
        } else {
            requirePro(me);
            items=plans.findAllByProfessionalOrderByCreatedAtDesc(me).stream()
                    .filter(p -> {
                        try { requireLinkedPremium(p.getClient(),me); return true; }
                        catch (ResponseStatusException denied) { return false; }
                    }).toList();
        }
        return items.stream().map(this::planDto).toList();
    }
    private PlanDto planDto(WellnessPlan p) { return new PlanDto(p.getId(),p.getType(),p.getTitle(),p.getDetails(),p.getStartsOn(),p.getEndsOn(),p.getProfessional()==null?null:p.getProfessional().getId()); }
    @Transactional(readOnly=true)
    public List<NotificationDto> myNotifications(Authentication auth) { return notifications.findAllByUserOrderByCreatedAtDesc(current(auth)).stream().map(n->new NotificationDto(n.getId(),n.getTitle(),n.getBody(),n.isRead(),n.getCreatedAt())).toList(); }
    @Transactional
    public void readNotification(Authentication auth,Long id) { User me=current(auth); AppNotification n=notifications.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Notification introuvable")); if(!n.getUser().getId().equals(me.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN); n.setRead(true); }

    @Transactional
    public AppointmentDto reviewAppointment(Authentication auth,Long id,String status) {
        User pro=current(auth); requirePro(pro);
        Appointment ap=appointments.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Rendez-vous introuvable"));
        if(!ap.getProfessional().getId().equals(pro.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Rendez-vous destinÃƒÂ© ÃƒÂ  un autre professionnel");
        requireLinkedPremium(ap.getClient(),pro);
        if(!List.of("CONFIRME","REFUSE","ANNULE").contains(status)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Statut invalide");
        ap.setStatus(status);
        notify(ap.getClient(),"Mise ÃƒÂ  jour du rendez-vous","Votre rendez-vous est maintenant : "+status+".");
        return appointmentDto(ap);
    }
    @Transactional
    public ReportDto submitReport(Authentication auth,ReportRequest request) {
        User reporter=current(auth);
        if(request==null || request.category()==null || request.category().isBlank() || request.details()==null || request.details().isBlank() || request.details().length()>1000)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"CatÃƒÂ©gorie et description requises (1000 caractÃƒÂ¨res maximum)");
        String category=request.category().trim().toUpperCase(java.util.Locale.ROOT);
        if(!List.of("RENDEZ_VOUS","PLAN","COMPORTEMENT","PAIEMENT","AUTRE").contains(category))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Catégorie de réclamation invalide");
        User reported=request.reportedUserId()==null?null:user(request.reportedUserId());
        if(reporter.getRole()==Role.CLIENT && reported!=null) {
            if(reported.getRole()!=Role.COACH && reported.getRole()!=Role.NUTRITIONNISTE)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Choisissez un coach ou un nutritionniste");
            boolean linked=coachingRequests.findAllByClientOrderByCreatedAtDesc(reporter).stream()
                .anyMatch(r->r.getProfessional()!=null && r.getProfessional().getId().equals(reported.getId()));
            if(!linked) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Vous pouvez signaler uniquement un professionnel lié à une de vos demandes");
        }
        Report saved=reports.save(Report.builder().reporter(reporter).reportedUser(reported).category(category).details(request.details().trim()).status("OUVERT").createdAt(LocalDateTime.now()).build());
        return reportDto(saved);
    }
    @Transactional(readOnly=true)
    public List<ReportDto> myReports(Authentication auth) {
        User reporter=current(auth); requireClient(reporter);
        return reports.findAllByReporterOrderByCreatedAtDesc(reporter).stream().map(this::reportDto).toList();
    }
    public List<ReportDto> allReports() { return reports.findAllByOrderByCreatedAtDesc().stream().map(this::reportDto).toList(); }
    @Transactional
    public ReportDto closeReport(Long id) {
        Report report=reports.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Signalement introuvable"));
        report.setStatus("TRAITE"); return reportDto(report);
    }
    private ReportDto reportDto(Report r) { return new ReportDto(r.getId(),r.getReporter().getId(),r.getReportedUser()==null?null:r.getReportedUser().getId(),r.getCategory(),r.getDetails(),r.getStatus(),r.getCreatedAt()); }
    @Transactional
    public PlanDto acceptAiPlan(Authentication auth,ConfirmSuggestionRequest request) {
        User client=current(auth); requireClient(client);
        if(request==null || request.title()==null || request.title().isBlank() || request.details()==null || request.details().isBlank() || request.durationDays()<1 || request.durationDays()>7)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Proposition de plan invalide");
        LocalDate start=LocalDate.now();
        WellnessPlan plan=plans.save(WellnessPlan.builder().client(client).professional(null).type("NUTRITION_IA").title(request.title().trim()).details(request.details()).startsOn(start).endsOn(start.plusDays(request.durationDays()-1)).createdAt(LocalDateTime.now()).build());
        notify(client,"Proposition IA enregistrÃƒÂ©e","Votre proposition indicative a ÃƒÂ©tÃƒÂ© ajoutÃƒÂ©e ÃƒÂ  vos plans.");
        return planDto(plan);
    }
}
