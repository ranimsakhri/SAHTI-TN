package tn.sahti.backend.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;
import tn.sahti.backend.dto.FoodDto;
import tn.sahti.backend.dto.ProfessionalApplicationDto;
import tn.sahti.backend.dto.CoachingRequestDto;
import tn.sahti.backend.entity.*;
import tn.sahti.backend.repository.*;
import tn.sahti.backend.service.AdminService;
import tn.sahti.backend.service.FileStorageService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.List;

@RestController @RequestMapping("/api/admin") @RequiredArgsConstructor @PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService admin;
    private final UserRepository users;
    private final ProfessionalApplicationRepository applications;
    private final SubscriptionRepository subscriptions;
    private final ReportRepository reports;
    private final FoodRepository foods;
    private final RecipeRepository recipes;
    private final DemoPaymentRepository payments;
    private final CoachingRequestRepository coachingRequests;
    private final ProfessionalAvailabilityRepository availability;
    private final AppNotificationRepository notifications;
    private final FileStorageService files;

    @GetMapping("/coaching-requests") @Transactional(readOnly=true)
    public List<CoachingRequestDto> coachingRequests() {
        return coachingRequests.findAllByOrderByCreatedAtDesc().stream().map(CoachingRequestDto::from).toList();
    }

    @GetMapping("/coaching-requests/professionals") @Transactional(readOnly=true)
    public List<AssignableProfessional> assignableProfessionals() {
        return applications.findByStatusOrderBySubmittedAtDesc(ApplicationStatus.APPROUVE).stream()
            .filter(app -> app.getUser().getStatus() == UserStatus.ACTIF)
            .filter(app -> app.getType() == Role.COACH || app.getType() == Role.NUTRITIONNISTE)
            .filter(app -> !availability.findAllByProfessionalOrderByWeekdayAscStartsAtAsc(app.getUser()).isEmpty())
            .map(app -> new AssignableProfessional(app.getUser().getId(), app.getUser().getPrenom(), app.getUser().getNom(), app.getUser().getEmail(), app.getType().name(), app.getSpecialite()))
            .toList();
    }

    @PostMapping("/coaching-requests/{id}/assign") @Transactional
    public CoachingRequestDto assignCoachingRequest(@PathVariable Long id, @Valid @RequestBody AssignCoachingRequest input) {
        CoachingRequest request = coachingRequests.findByIdForUpdate(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable"));
        boolean retryAfterRefusal = request.getStatus() == CoachingRequestStatus.REFUSEE;
        if (request.getStatus() != CoachingRequestStatus.EN_ATTENTE && !retryAfterRefusal)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette demande a déjà été traitée");
        if (request.getProfessional() != null && !retryAfterRefusal)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette demande est déjà attribuée");
        User professional = users.findById(input.professionalId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Professionnel introuvable"));
        if (retryAfterRefusal && request.getProfessional() != null
                && request.getProfessional().getId().equals(professional.getId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Attribuez la demande à un autre professionnel");
        ProfessionalApplication application = applications.findByUser(professional)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Profil professionnel non validé"));
        if (professional.getRole() != request.getProfessionalType() || professional.getStatus() != UserStatus.ACTIF
                || application.getStatus() != ApplicationStatus.APPROUVE)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choisissez un professionnel actif du type demandé");
        if (availability.findAllByProfessionalOrderByWeekdayAscStartsAtAsc(professional).isEmpty())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce professionnel doit d’abord enregistrer ses disponibilités");
        request.setProfessional(professional);
        if (retryAfterRefusal) request.setStatus(CoachingRequestStatus.EN_ATTENTE);
        String clientName = request.getClient().getPrenom() + " " + request.getClient().getNom();
        notifications.save(AppNotification.builder().user(professional).title(retryAfterRefusal ? "Demande de suivi réattribuée" : "Nouvelle demande attribuée")
            .body("Une demande de suivi de " + clientName + " vous a été " + (retryAfterRefusal ? "réattribuée" : "attribuée") + ". Consultez votre espace professionnel pour répondre.")
            .read(false).createdAt(LocalDateTime.now()).build());
        notifications.save(AppNotification.builder().user(request.getClient()).title("Demande transmise à un professionnel")
            .body("Votre demande a été transmise à " + professional.getPrenom() + " " + professional.getNom() + ". Vous serez informé de sa réponse.")
            .read(false).createdAt(LocalDateTime.now()).build());
        return CoachingRequestDto.from(request);
    }

    @GetMapping("/overview") @Transactional(readOnly=true)
    public Overview overview() {
        var us=users.findAll(); var ss=subscriptions.findAll();
        return new Overview(us.size(),us.stream().filter(u->u.getRole()==Role.CLIENT).count(),
            us.stream().filter(u->(u.getRole()==Role.COACH||u.getRole()==Role.NUTRITIONNISTE)&&u.getStatus()==UserStatus.ACTIF).count(),
            applications.countByStatus(ApplicationStatus.EN_ATTENTE), coachingRequests.countByStatusAndProfessionalIsNull(CoachingRequestStatus.EN_ATTENTE),
            ss.stream().filter(s->"ACTIF".equals(s.getStatus())&&!s.getEndDate().isBefore(LocalDate.now())).count(),
            reports.countByStatus("OUVERT"),foods.count(),recipes.count());
    }

    @GetMapping("/statistics") @Transactional(readOnly=true)
    public Statistics statistics() {
        LocalDate today = LocalDate.now();
        LocalDateTime since = today.minusDays(13).atStartOfDay();
        var days = new LinkedHashMap<LocalDate, long[]>();
        for (int i=13;i>=0;i--) days.put(today.minusDays(i), new long[3]);
        users.findAll().stream().filter(u -> u.getCreatedAt()!=null && !u.getCreatedAt().isBefore(since)).forEach(u -> increment(days, u.getCreatedAt().toLocalDate(), 0, 1));
        subscriptions.findAll().stream().filter(s -> s.getStartDate()!=null && !s.getStartDate().isBefore(today.minusDays(13))).forEach(s -> increment(days, s.getStartDate(), 1, 1));
        payments.findAll().stream().filter(p -> "ACCEPTE".equalsIgnoreCase(p.getStatus()) && p.getCreatedAt()!=null && !p.getCreatedAt().isBefore(since)).forEach(p -> increment(days, p.getCreatedAt().toLocalDate(), 2, p.getAmountTnd()));
        var rows = days.entrySet().stream().map(e -> new StatisticDay(e.getKey().format(DateTimeFormatter.ISO_LOCAL_DATE),e.getValue()[0],e.getValue()[1],e.getValue()[2])).toList();
        return new Statistics(rows);
    }
    private void increment(LinkedHashMap<LocalDate,long[]> days, LocalDate date, int index, long value) { var row=days.get(date); if(row!=null) row[index]+=value; }

    @GetMapping("/professionals") public List<ProfessionalApplicationDto> professionals(@RequestParam(required=false) String status) {
        try { return admin.list(status==null||status.isBlank()?null:ApplicationStatus.valueOf(status.toUpperCase(Locale.ROOT))); }
        catch(IllegalArgumentException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Statut de dossier invalide"); }
    }
    @PostMapping("/professionals/{id}/approve") @ResponseStatus(HttpStatus.NO_CONTENT) public void approve(@PathVariable Long id){admin.approve(id);}
    @PostMapping("/professionals/{id}/reject") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reject(@PathVariable Long id,@Valid @RequestBody RejectInput input){admin.reject(id,input.motif().trim());}
    @GetMapping("/professionals/{id}/documents/{doc}")
    public ResponseEntity<Resource> document(@PathVariable Long id,@PathVariable String doc){
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\"dossier-"+doc+"-"+id+".pdf\"")
            .body(admin.document(id,doc.toLowerCase(Locale.ROOT)));
    }

    @GetMapping("/users") @Transactional(readOnly=true)
    public List<UserRow> users(@RequestParam(required=false) String query,@RequestParam(required=false) String role,@RequestParam(required=false) String status){
        String q=query==null?"":query.trim().toLowerCase(Locale.ROOT);
        Role r=parse(role,Role.class); UserStatus s=parse(status,UserStatus.class);
        return users.findAll().stream().filter(u->r==null||u.getRole()==r).filter(u->s==null||u.getStatus()==s)
            .filter(u->q.isBlank()||(u.getPrenom()+" "+u.getNom()+" "+u.getEmail()).toLowerCase(Locale.ROOT).contains(q))
            .sorted((a,b)->b.getCreatedAt().compareTo(a.getCreatedAt()))
            .map(u->new UserRow(u.getId(),u.getNom(),u.getPrenom(),u.getEmail(),u.getRole().name(),u.getStatus().name(),u.getCreatedAt())).toList();
    }
    @PatchMapping("/users/{id}/status") @Transactional
    public UserRow setUserStatus(@PathVariable Long id,@Valid @RequestBody StatusInput input){
        User u=users.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Utilisateur introuvable"));
        if(u.getRole()==Role.ADMIN) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Le compte administrateur ne peut pas être suspendu ici");
        UserStatus s=parse(input.status(),UserStatus.class);
        if(s!=UserStatus.ACTIF&&s!=UserStatus.SUSPENDU) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Statut autorisé : ACTIF ou SUSPENDU");
        u.setStatus(s); return new UserRow(u.getId(),u.getNom(),u.getPrenom(),u.getEmail(),u.getRole().name(),s.name(),u.getCreatedAt());
    }
    @GetMapping("/subscriptions") @Transactional(readOnly=true)
    public List<SubscriptionRow> subscriptions(@RequestParam(required=false) String status){
        return subscriptions.findAll().stream().filter(s->status==null||status.isBlank()||subStatus(s).equalsIgnoreCase(status))
            .sorted((a,b)->b.getStartDate().compareTo(a.getStartDate()))
            .map(s->new SubscriptionRow(s.getId(),s.getUser().getId(),s.getUser().getPrenom(),s.getUser().getNom(),s.getUser().getEmail(),s.getService(),s.getPeriod(),subStatus(s),s.getStartDate(),s.getEndDate())).toList();
    }
    @PatchMapping("/subscriptions/{id}/cancel") @Transactional
    public SubscriptionRow cancelSubscription(@PathVariable Long id){
        Subscription s=subscriptions.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Abonnement introuvable"));
        if(!"ACTIF".equals(s.getStatus())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Seul un abonnement actif peut être arrêté");
        s.setStatus("ANNULE");
        return new SubscriptionRow(s.getId(),s.getUser().getId(),s.getUser().getPrenom(),s.getUser().getNom(),s.getUser().getEmail(),s.getService(),s.getPeriod(),s.getStatus(),s.getStartDate(),s.getEndDate());
    }
    @GetMapping("/payments") @Transactional(readOnly=true)
    public List<PaymentRow> payments(){return payments.findAll().stream().sorted((a,b)->b.getCreatedAt().compareTo(a.getCreatedAt()))
            .map(p->new PaymentRow(p.getId(),p.getUser().getPrenom(),p.getUser().getNom(),p.getUser().getEmail(),p.getReference(),p.getService(),p.getPeriod(),p.getAmountTnd(),p.getStatus(),p.getCreatedAt())).toList();}
    @GetMapping("/foods") public List<FoodDto> foods(@RequestParam(required=false) String query){return foods.search(query,null).stream().map(FoodDto::from).toList();}
    @PostMapping(value="/foods/{id}/image", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public FoodDto uploadFoodImage(@PathVariable Long id, @RequestPart("file") MultipartFile file) {
        Food food=foods.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Aliment introuvable"));
        String previous=food.getPhotoPath(); food.setPhotoPath(files.storeFoodImage(file)); Food saved=foods.save(food); if(previous!=null) files.delete(previous); return FoodDto.from(saved);
    }
    @PostMapping("/foods") @ResponseStatus(HttpStatus.CREATED) public FoodDto addFood(@Valid @RequestBody FoodInput in){
        if(foods.existsByNameIgnoreCase(in.name().trim())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Cet aliment existe déjà");
        return FoodDto.from(foods.save(map(in,new Food())));
    }
    @PutMapping("/foods/{id}") public FoodDto editFood(@PathVariable Long id,@Valid @RequestBody FoodInput in){
        Food f=foods.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Aliment introuvable"));
        if(foods.existsByNameIgnoreCaseAndIdNot(in.name().trim(),id)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Un autre aliment porte déjà ce nom");
        return FoodDto.from(foods.save(map(in,f)));
    }
    @DeleteMapping("/foods/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void removeFood(@PathVariable Long id){
        if(!foods.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Aliment introuvable");
        try{foods.deleteById(id);}catch(org.springframework.dao.DataIntegrityViolationException e){throw new ResponseStatusException(HttpStatus.CONFLICT,"Aliment déjà utilisé dans des journaux, suppression impossible");}
    }
    @GetMapping("/recipes") public List<RecipeRow> recipes(){return recipes.findAllByOrderByNameAsc().stream().map(this::recipeRow).toList();}
    @PostMapping("/recipes") @ResponseStatus(HttpStatus.CREATED) public RecipeRow addRecipe(@Valid @RequestBody RecipeInput in){
        if(recipes.existsByNameIgnoreCase(in.name().trim())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Cette recette existe déjà");
        return recipeRow(recipes.save(mapRecipe(in,new Recipe())));
    }
    @PutMapping("/recipes/{id}") public RecipeRow editRecipe(@PathVariable Long id,@Valid @RequestBody RecipeInput in){
        Recipe r=recipes.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Recette introuvable"));
        if(recipes.existsByNameIgnoreCaseAndIdNot(in.name().trim(),id)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Une recette porte déjà ce nom");
        return recipeRow(recipes.save(mapRecipe(in,r)));
    }
    @PostMapping(value="/recipes/{id}/image",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) @Transactional
    public RecipeRow uploadRecipeImage(@PathVariable Long id,@RequestPart("file") MultipartFile file){
        Recipe recipe=recipes.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Recette introuvable"));
        String previous=recipe.getPhotoPath();
        recipe.setPhotoPath(files.storeFoodImage(file));
        Recipe saved=recipes.save(recipe);
        if(previous!=null) files.delete(previous);
        return recipeRow(saved);
    }
    @DeleteMapping("/recipes/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteRecipe(@PathVariable Long id){
        Recipe recipe=recipes.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Recette introuvable"));
        recipes.delete(recipe);
        files.delete(recipe.getPhotoPath());
    }
    private Recipe mapRecipe(RecipeInput i,Recipe r){r.setName(i.name().trim());r.setCategory(i.category().trim());r.setDescription(i.description().trim());r.setIngredients(i.ingredients().trim());r.setInstructions(i.instructions().trim());r.setPrepMinutes(i.prepMinutes());r.setPublished(i.published());return r;}
    private RecipeRow recipeRow(Recipe r){return new RecipeRow(r.getId(),r.getName(),r.getCategory(),r.getDescription(),r.getIngredients(),r.getInstructions(),r.getPrepMinutes(),r.isPublished(),r.getPhotoPath()==null?null:"http://localhost:8081/api/recipes/"+r.getId()+"/image");}
    private Food map(FoodInput i,Food f){f.setName(i.name().trim());f.setCategory(i.category().trim());f.setOrigin(i.origin().trim());f.setServing(i.serving().trim());f.setCaloriesPer100g(i.caloriesPer100g());f.setProteinPer100g(i.proteinPer100g());f.setCarbohydratesPer100g(i.carbohydratesPer100g());f.setFatPer100g(i.fatPer100g());return f;}
    private String subStatus(Subscription s){return s.getEndDate().isBefore(LocalDate.now())?"EXPIRE":s.getStatus();}
    private <E extends Enum<E>> E parse(String value,Class<E> type){if(value==null||value.isBlank())return null;try{return Enum.valueOf(type,value.toUpperCase(Locale.ROOT));}catch(IllegalArgumentException e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Filtre invalide");}}
    public record Overview(long users,long clients,long activeProfessionals,long pendingProfessionals,long pendingClientRequests,long activeSubscriptions,long openReports,long foods,long recipes){}
    public record AssignCoachingRequest(@NotNull Long professionalId){}
    public record AssignableProfessional(Long id,String prenom,String nom,String email,String type,String specialite){}
    public record Statistics(List<StatisticDay> days){}
    public record StatisticDay(String date,long registrations,long subscriptions,long revenueTnd){}
    public record UserRow(Long id,String nom,String prenom,String email,String role,String status,java.time.LocalDateTime createdAt){}
    public record SubscriptionRow(Long id,Long userId,String prenom,String nom,String email,String service,String period,String status,LocalDate startDate,LocalDate endDate){}
    public record PaymentRow(Long id,String prenom,String nom,String email,String reference,String service,String period,int amountTnd,String status,java.time.LocalDateTime createdAt){}
    public record RejectInput(@NotBlank String motif){}
    public record StatusInput(@NotBlank String status){}
    public record FoodInput(@NotBlank String name,@NotBlank String category,@NotBlank String origin,@NotBlank String serving,@NotNull @DecimalMin("0") BigDecimal caloriesPer100g,@DecimalMin("0") BigDecimal proteinPer100g,@DecimalMin("0") BigDecimal carbohydratesPer100g,@DecimalMin("0") BigDecimal fatPer100g){}
    public record RecipeInput(@NotBlank @Size(max=120) String name,@NotBlank @Size(max=60) String category,@NotBlank @Size(max=700) String description,@NotBlank @Size(max=1500) String ingredients,@NotBlank @Size(max=5000) String instructions,@jakarta.validation.constraints.Min(1) @jakarta.validation.constraints.Max(1440) int prepMinutes,boolean published){}
    public record RecipeRow(Long id,String name,String category,String description,String ingredients,String instructions,int prepMinutes,boolean published,String imageUrl){}
}
