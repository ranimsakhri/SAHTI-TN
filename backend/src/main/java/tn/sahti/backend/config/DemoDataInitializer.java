package tn.sahti.backend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import tn.sahti.backend.dto.PlanDto;
import tn.sahti.backend.entity.*;
import tn.sahti.backend.repository.*;
import tn.sahti.backend.service.JournalRules;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Données de démonstration de l'accompagnement Premium (professionnels validés, disponibilités,
 * clients de test, demandes, messages, rendez-vous, plans, historique).
 *
 * Désactivable avec sahti.demo-data.enabled=false. Idempotent : ne recrée jamais ce qui existe déjà,
 * et complète seulement les disponibilités des 14 prochains jours à chaque démarrage.
 */
@Component
@Order(2)
@RequiredArgsConstructor
@ConditionalOnProperty(name = "sahti.demo-data.enabled", havingValue = "true", matchIfMissing = true)
public class DemoDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);

    public static final String MDP_PRO = "Pro12345";
    public static final String MDP_CLIENT = "Client123";
    public static final String EMAIL_CLIENT_PREMIUM = "client.demo@sahti.tn";
    public static final String EMAIL_CLIENT_GRATUIT = "client.gratuit@sahti.tn";

    private static final int JOURS_DE_DISPONIBILITE = 14;

    private final UserRepository userRepository;
    private final ProfessionalApplicationRepository applicationRepository;
    private final ProfessionalProfileRepository profileRepository;
    private final CreneauRepository creneauRepository;
    private final DemandeRepository demandeRepository;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final RendezVousRepository rendezVousRepository;
    private final PlanRepository planRepository;
    private final ProfilRepository profilRepository;
    private final AbonnementRepository abonnementRepository;
    private final PaiementRepository paiementRepository;
    private final FoodRepository foodRepository;
    private final MealLogRepository mealLogRepository;
    private final ActiviteRepository activiteRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${sahti.upload-dir}")
    private String uploadDir;

    private final ObjectMapper mapper = new ObjectMapper();

    // ------------------------------------------------------------------ Professionnels de démonstration

    private record ProSeed(String prenom, String nom, String email, Role type, String specialites, String bio,
                           String ville, double tarif, int annees, double note, boolean valide) {
    }

    private static final List<ProSeed> PROS = List.of(
            new ProSeed("Ines", "Ben Salah", "ines.bensalah@sahti.tn", Role.NUTRITIONNISTE,
                    "Perte de poids, rééquilibrage alimentaire, cuisine tunisienne équilibrée",
                    "Diététicienne-nutritionniste diplômée de l'Institut National de Nutrition de Tunis. "
                            + "J'accompagne mes patients vers une alimentation équilibrée en respectant la cuisine "
                            + "tunisienne : couscous, lablabi, ojja… sans frustration et sans régime miracle.",
                    "Tunis", 45, 8, 4.9, true),
            new ProSeed("Mohamed Amine", "Trabelsi", "amine.trabelsi@sahti.tn", Role.NUTRITIONNISTE,
                    "Nutrition sportive, prise de masse, diabète de type 2",
                    "Nutritionniste du sport, je travaille avec des amateurs et des athlètes pour optimiser "
                            + "performance et récupération grâce à une alimentation adaptée à leur rythme.",
                    "Sousse", 40, 5, 4.6, true),
            new ProSeed("Sonia", "Gharbi", "sonia.gharbi@sahti.tn", Role.NUTRITIONNISTE,
                    "Diabète, hypertension, alimentation de la femme enceinte",
                    "Douze ans d'expérience en milieu hospitalier à Sfax. Mon approche est progressive, "
                            + "bienveillante et centrée sur des habitudes durables.",
                    "Sfax", 50, 12, 4.8, true),
            new ProSeed("Yassine", "Mejri", "yassine.mejri@sahti.tn", Role.NUTRITIONNISTE,
                    "Alimentation végétarienne, troubles digestifs, rééquilibrage alimentaire",
                    "Je vous aide à composer des repas simples, savoureux et adaptés à vos contraintes "
                            + "digestives ou à votre mode de vie végétarien.",
                    "Nabeul", 35, 3, 4.3, true),
            new ProSeed("Karim", "Jlassi", "karim.jlassi@sahti.tn", Role.COACH,
                    "Musculation, perte de poids, préparation physique",
                    "Coach sportif diplômé d'État, spécialisé dans la remise en forme des débutants. "
                            + "Programmes progressifs, exercices expliqués et suivi hebdomadaire.",
                    "La Marsa", 50, 10, 4.9, true),
            new ProSeed("Rim", "Chaouch", "rim.chaouch@sahti.tn", Role.COACH,
                    "Yoga, pilates, remise en forme douce",
                    "Professeure de yoga et de pilates certifiée. Je propose des séances douces pour retrouver "
                            + "souplesse, énergie et sérénité, à tout âge.",
                    "Ariana", 40, 6, 4.7, true),
            new ProSeed("Walid", "Hammami", "walid.hammami@sahti.tn", Role.COACH,
                    "Course à pied, cardio, préparation semi-marathon",
                    "Ancien athlète, je prépare mes élèves à leurs premiers 5 km comme à leur premier "
                            + "semi-marathon avec des plans progressifs et motivants.",
                    "Sousse", 45, 7, 4.5, true),
            new ProSeed("Amel", "Dridi", "amel.dridi@sahti.tn", Role.COACH,
                    "Fitness féminin, danse, coaching post-partum",
                    "Coach spécialisée dans le fitness féminin : séances dynamiques, danse et reprise "
                            + "d'activité en douceur après une grossesse.",
                    "Monastir", 35, 4, 4.4, true),
            // Dossier non encore validé : invisible pour les clients tant que l'admin ne l'approuve pas
            new ProSeed("Hatem", "Zouari", "hatem.zouari@sahti.tn", Role.NUTRITIONNISTE,
                    "Nutrition clinique, obésité",
                    "Dossier en cours de validation par l'administrateur.",
                    "Bizerte", 40, 2, 0, false)
    );

    // ------------------------------------------------------------------------------------------ Démarrage

    @Override
    public void run(String... args) {
        try {
            creerDocumentsFactices();
            String hashPro = passwordEncoder.encode(MDP_PRO);
            for (ProSeed seed : PROS) {
                creerProfessionnel(seed, hashPro);
            }
            entretenirCreneaux();

            String hashClient = passwordEncoder.encode(MDP_CLIENT);
            creerClientGratuit(hashClient);
            creerClientPremium(hashClient);

            log.info("""

                    ============================ DONNÉES DE DÉMONSTRATION SA7TI TN ============================
                     Client Premium   : {} / {}   (abonnement actif, demandes, messages, rendez-vous, plans, historique)
                     Client gratuit   : {} / {}   (pour tester l'offre Premium et le paiement simulé)
                     Professionnels   : <email> / {}   ex. ines.bensalah@sahti.tn (nutritionniste), karim.jlassi@sahti.tn (coach)
                     En attente admin : hatem.zouari@sahti.tn (n'apparaît qu'après validation par l'administrateur)
                    ===========================================================================================
                    """, EMAIL_CLIENT_PREMIUM, MDP_CLIENT, EMAIL_CLIENT_GRATUIT, MDP_CLIENT, MDP_PRO);
        } catch (Exception e) {
            // Les données de démonstration ne doivent jamais empêcher le démarrage de l'application
            log.error("Données de démonstration non créées : {}", e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------------------ Professionnels

    private User creerProfessionnel(ProSeed seed, String hash) {
        Optional<User> existant = userRepository.findByEmail(seed.email());
        if (existant.isPresent()) {
            return existant.get();
        }

        User user = userRepository.save(User.builder()
                .nom(seed.nom())
                .prenom(seed.prenom())
                .email(seed.email())
                .passwordHash(hash)
                .role(seed.type())
                .status(seed.valide() ? UserStatus.ACTIF : UserStatus.EN_ATTENTE)
                .build());

        applicationRepository.save(ProfessionalApplication.builder()
                .user(user)
                .type(seed.type())
                .specialite(seed.specialites())
                .bio(seed.bio())
                .cvPath("demo-cv.pdf")
                .lettrePath("demo-lettre.pdf")
                .diplomePath("demo-diplome.pdf")
                .status(seed.valide() ? ApplicationStatus.APPROUVE : ApplicationStatus.EN_ATTENTE)
                .reviewedAt(seed.valide() ? LocalDateTime.now() : null)
                .build());

        profileRepository.save(ProfessionalProfile.builder()
                .user(user)
                .ville(seed.ville())
                .tarifConsultation(BigDecimal.valueOf(seed.tarif()))
                .anneesExperience(seed.annees())
                .noteMoyenne(seed.valide() ? seed.note() : null)
                .build());
        return user;
    }

    /** Dossiers PDF minimalistes pour que le téléchargement des pièces côté admin fonctionne en démo. */
    private void creerDocumentsFactices() throws IOException {
        Path racine = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(racine);
        ecrireSiAbsent(racine.resolve("demo-cv.pdf"), "Curriculum vitae");
        ecrireSiAbsent(racine.resolve("demo-lettre.pdf"), "Lettre de motivation");
        ecrireSiAbsent(racine.resolve("demo-diplome.pdf"), "Diplome");
    }

    private void ecrireSiAbsent(Path fichier, String titre) throws IOException {
        if (Files.exists(fichier)) {
            return;
        }
        String flux = "BT /F1 16 Tf 30 100 Td (" + titre + " - document de demonstration SA7TI TN) Tj ET";
        String pdf = "%PDF-1.4\n"
                + "1 0 obj<</Type/Catalog/Pages 2 0 R>>endobj\n"
                + "2 0 obj<</Type/Pages/Kids[3 0 R]/Count 1>>endobj\n"
                + "3 0 obj<</Type/Page/Parent 2 0 R/MediaBox[0 0 460 200]/Contents 4 0 R"
                + "/Resources<</Font<</F1 5 0 R>>>>>>endobj\n"
                + "4 0 obj<</Length " + flux.length() + ">>stream\n" + flux + "\nendstream endobj\n"
                + "5 0 obj<</Type/Font/Subtype/Type1/BaseFont/Helvetica>>endobj\n"
                + "trailer<</Root 1 0 R/Size 6>>\n%%EOF\n";
        Files.write(fichier, pdf.getBytes(StandardCharsets.ISO_8859_1));
    }

    // ------------------------------------------------------------------------------ Disponibilités

    /** Complète les disponibilités des 14 prochains jours (sauf dimanche) pour les professionnels de démo. */
    @Scheduled(cron = "0 0 3 * * *", zone = "Africa/Tunis")
    public void entretenirCreneaux() {
        LocalDateTime maintenant = LocalDateTime.now(JournalRules.FUSEAU);
        LocalDate aujourdhui = maintenant.toLocalDate();
        int rang = 0;

        for (ProSeed seed : PROS) {
            if (!seed.valide()) {
                continue;
            }
            Optional<User> pro = userRepository.findByEmail(seed.email());
            if (pro.isEmpty()) {
                continue;
            }
            int[] heures = rang % 2 == 0
                    ? new int[]{9, 10, 11, 14, 15, 16}
                    : new int[]{8, 9, 10, 13, 14, 17};
            rang++;

            for (int i = 0; i < JOURS_DE_DISPONIBILITE; i++) {
                LocalDate jour = aujourdhui.plusDays(i);
                if (jour.getDayOfWeek() == DayOfWeek.SUNDAY) {
                    continue;
                }
                List<Creneau> existants = creneauRepository.findAllByProfessionnelIdAndDate(pro.get().getId(), jour);
                for (int h : heures) {
                    LocalTime debut = LocalTime.of(h, 0);
                    boolean present = existants.stream().anyMatch(c -> c.getHeureDebut().equals(debut));
                    boolean futur = LocalDateTime.of(jour, debut).isAfter(maintenant.plusHours(1));
                    if (!present && futur) {
                        creneauRepository.save(Creneau.builder()
                                .professionnel(pro.get())
                                .date(jour)
                                .heureDebut(debut)
                                .heureFin(debut.plusHours(1))
                                .disponible(true)
                                .build());
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------- Clients

    private void creerClientGratuit(String hash) {
        if (userRepository.existsByEmail(EMAIL_CLIENT_GRATUIT)) {
            return;
        }
        User client = userRepository.save(User.builder()
                .nom("Karray").prenom("Mehdi")
                .email(EMAIL_CLIENT_GRATUIT)
                .passwordHash(hash)
                .role(Role.CLIENT)
                .status(UserStatus.ACTIF)
                .build());

        profilRepository.save(Profil.builder()
                .user(client)
                .dateNaissance(LocalDate.of(1995, 3, 22))
                .sexe("Homme")
                .taille(178.0)
                .poids(76.0)
                .objectif("Maintenir mon poids")
                .niveauActivite("LEGER")
                .build());
    }

    private void creerClientPremium(String hash) throws Exception {
        if (userRepository.existsByEmail(EMAIL_CLIENT_PREMIUM)) {
            return;
        }
        LocalDate aujourdhui = JournalRules.aujourdhui();
        LocalDateTime maintenant = LocalDateTime.now(JournalRules.FUSEAU);

        User client = userRepository.save(User.builder()
                .nom("Mansouri").prenom("Sarra")
                .email(EMAIL_CLIENT_PREMIUM)
                .passwordHash(hash)
                .role(Role.CLIENT)
                .status(UserStatus.ACTIF)
                .build());

        profilRepository.save(Profil.builder()
                .user(client)
                .dateNaissance(LocalDate.of(1998, 5, 14))
                .sexe("Femme")
                .taille(168.0)
                .poids(82.0)
                .objectif("Perdre du poids")
                .niveauActivite("LEGER")
                .build());

        // --- Abonnement Premium actif + paiement réussi
        Abonnement abonnement = abonnementRepository.save(Abonnement.builder()
                .user(client)
                .plan(PlanAbonnement.ANNUEL)
                .statut(StatutAbonnement.ACTIF)
                .typeAccompagnement("NUTRITIONNISTE_ET_COACH")
                .montant(new BigDecimal("550.00"))
                .devise("TND")
                .dateDebut(aujourdhui.minusDays(20))
                .dateFin(aujourdhui.minusDays(20).plusYears(1))
                .renouvellementAuto(true)
                .build());
        paiementRepository.save(Paiement.builder()
                .abonnement(abonnement)
                .montant(new BigDecimal("550.00"))
                .devise("TND")
                .statut(StatutPaiement.REUSSI)
                .methode("CARTE_SIMULEE")
                .quatreDerniersChiffres("4242")
                .datePaiement(maintenant.minusDays(20))
                .build());

        User ines = utilisateur("ines.bensalah@sahti.tn");
        User karim = utilisateur("karim.jlassi@sahti.tn");
        User sonia = utilisateur("sonia.gharbi@sahti.tn");
        User walid = utilisateur("walid.hammami@sahti.tn");

        // --- Demandes : acceptées (Ines, Karim), en attente (Sonia), refusée (Walid)
        Demande demandeInes = demandeRepository.save(Demande.builder()
                .client(client).professionnel(ines)
                .objectif("Perdre 8 kg en 4 mois")
                .message("Bonjour, je souhaite perdre du poids sans renoncer à la cuisine tunisienne.")
                .statut(DemandeStatut.ACCEPTEE)
                .reponse("Bienvenue ! Je serai ravie de vous accompagner. Nous adapterons vos plats préférés.")
                .createdAt(maintenant.minusDays(12))
                .repondueAt(maintenant.minusDays(11).withHour(10).withMinute(30))
                .build());
        demandeRepository.save(Demande.builder()
                .client(client).professionnel(karim)
                .objectif("Reprendre le sport en douceur")
                .message("Je débute, j'ai besoin d'un programme progressif à faire à la maison ou en salle.")
                .statut(DemandeStatut.ACCEPTEE)
                .reponse("Avec plaisir ! On commence par 3 séances par semaine.")
                .createdAt(maintenant.minusDays(9))
                .repondueAt(maintenant.minusDays(9).plusHours(3))
                .build());
        demandeRepository.save(Demande.builder()
                .client(client).professionnel(sonia)
                .objectif("Avis sur mon taux de cholestérol")
                .message("J'aimerais un second avis nutritionnel suite à mon dernier bilan sanguin.")
                .statut(DemandeStatut.EN_ATTENTE)
                .createdAt(maintenant.minusDays(1))
                .build());
        demandeRepository.save(Demande.builder()
                .client(client).professionnel(walid)
                .objectif("Préparer un 10 km")
                .message("Je voudrais courir mon premier 10 km dans trois mois.")
                .statut(DemandeStatut.REFUSEE)
                .reponse("Mon planning est complet pour le moment. Je vous conseille de contacter un autre coach.")
                .createdAt(maintenant.minusDays(6))
                .repondueAt(maintenant.minusDays(5))
                .build());

        // --- Conversations et messages
        Conversation convInes = conversationRepository.save(Conversation.builder()
                .client(client).professionnel(ines).createdAt(maintenant.minusDays(11)).build());
        Conversation convKarim = conversationRepository.save(Conversation.builder()
                .client(client).professionnel(karim).createdAt(maintenant.minusDays(9)).build());

        message(convInes, client, "Bonjour Ines, je veux perdre 8 kg en 4 mois tout en continuant à manger tunisien.",
                maintenant.minusDays(11).withHour(10).withMinute(5), true);
        message(convInes, ines, "Bonjour Sarra ! Parfait, nous allons adapter vos plats préférés. "
                        + "À quelle heure prenez-vous vos repas habituellement ?",
                maintenant.minusDays(11).withHour(10).withMinute(40), true);
        message(convInes, client, "Je déjeune vers 13 h et je dîne vers 20 h. Petit-déjeuner léger le matin.",
                maintenant.minusDays(11).withHour(11).withMinute(2), true);
        message(convInes, ines, "J'ai déposé votre plan alimentaire dans « Mes plans ». "
                        + "Dites-moi si une portion vous semble trop grande.",
                maintenant.minusDays(2).withHour(9).withMinute(15), true);
        message(convInes, ines, "Pensez à noter vos repas dans le journal, cela m'aide à ajuster le plan 🌿",
                maintenant.minusHours(1), false);

        message(convKarim, client, "Bonjour coach, je débute la musculation. Par où commencer ?",
                maintenant.minusDays(9).withHour(18).withMinute(0), true);
        message(convKarim, karim, "Bienvenue Sarra ! On démarre avec 3 séances par semaine. "
                        + "Je vous prépare votre programme.",
                maintenant.minusDays(9).withHour(19).withMinute(20), true);
        message(convKarim, karim, "Votre programme sportif est disponible dans « Mes plans ». "
                        + "Échauffez-vous toujours 5 minutes 💪",
                maintenant.minusDays(3).withHour(8).withMinute(45), true);

        // --- Rendez-vous : un à venir (confirmé) et un passé (terminé)
        reserverDemo(client, ines, prochainJourOuvre(aujourdhui.plusDays(1)), LocalTime.of(10, 0),
                "Bilan et ajustement du plan alimentaire");

        Creneau passe = creneauRepository.save(Creneau.builder()
                .professionnel(ines)
                .date(aujourdhui.minusDays(7))
                .heureDebut(LocalTime.of(10, 0))
                .heureFin(LocalTime.of(11, 0))
                .disponible(false)
                .build());
        rendezVousRepository.save(RendezVous.builder()
                .client(client).professionnel(ines).creneau(passe)
                .motif("Première consultation")
                .statut(RendezVousStatut.TERMINE)
                .rappelEnvoye(true)
                .createdAt(maintenant.minusDays(10))
                .build());

        // --- Plan alimentaire (nutritionniste) et programme sportif (coach)
        planRepository.save(Plan.builder()
                .client(client).author(ines).kind(PlanKind.NUTRITION)
                .titre("Plan perte de poids — cuisine tunisienne équilibrée")
                .conseils("Buvez 1,5 L d'eau par jour, utilisez l'huile d'olive crue (1 c. à soupe par repas) "
                        + "et limitez le pain blanc. Trois dattes peuvent remplacer un dessert sucré. "
                        + "Pesez-vous une fois par semaine, toujours le même jour.")
                .dateDebut(aujourdhui.minusDays(2))
                .dateFin(aujourdhui.plusDays(26))
                .lignesJson(mapper.writeValueAsString(lignesNutrition()))
                .build());
        planRepository.save(Plan.builder()
                .client(client).author(karim).kind(PlanKind.SPORT)
                .titre("Programme remise en forme — 4 semaines")
                .conseils("Hydratez-vous avant, pendant et après l'effort. En cas de douleur, arrêtez et prévenez-moi. "
                        + "Notez vos séances dans le journal : je suivrai votre progression.")
                .dateDebut(aujourdhui.minusDays(3))
                .dateFin(aujourdhui.plusDays(25))
                .lignesJson(mapper.writeValueAsString(lignesSport()))
                .build());

        // --- Notifications (les plus anciennes déjà lues)
        notification(client, "ABONNEMENT", "Abonnement Premium activé",
                "Votre abonnement est actif jusqu'au " + aujourdhui.minusDays(20).plusYears(1) + ".", true);
        notification(client, "DEMANDE", "Demande acceptée ✅",
                "Ines Ben Salah a accepté votre demande. Vous pouvez échanger par messagerie.", true);
        notification(client, "PLAN_ALIMENTAIRE", "Nouveau plan alimentaire",
                "Ines Ben Salah vous a envoyé : Plan perte de poids — cuisine tunisienne équilibrée", true);
        notification(client, "PROGRAMME_SPORTIF", "Nouveau programme sportif",
                "Karim Jlassi vous a envoyé : Programme remise en forme — 4 semaines", false);
        notification(client, "RENDEZ_VOUS", "Rendez-vous confirmé 📅",
                "Avec Ines Ben Salah, demain à 10:00.", false);
        notification(client, "MESSAGE", "Nouveau message de Ines Ben Salah",
                "Pensez à noter vos repas dans le journal, cela m'aide à ajuster le plan 🌿", false);

        // --- Journal : 14 jours d'historique + repas et activité du jour
        creerHistorique(client, aujourdhui);

        log.info("Client de démonstration Premium créé : {} (conversations : {}, {})",
                EMAIL_CLIENT_PREMIUM, convInes.getId(), convKarim.getId());
        log.debug("Demande acceptée Ines : {}", demandeInes.getId());
    }

    // ------------------------------------------------------------------------------ Rendez-vous

    private void reserverDemo(User client, User pro, LocalDate jour, LocalTime debut, String motif) {
        Optional<Creneau> creneau = creneauRepository.findAllByProfessionnelIdAndDate(pro.getId(), jour).stream()
                .filter(c -> c.getHeureDebut().equals(debut))
                .findFirst();
        if (creneau.isEmpty()) {
            return;
        }
        Creneau c = creneau.get();
        c.setDisponible(false);
        creneauRepository.save(c);
        rendezVousRepository.save(RendezVous.builder()
                .client(client).professionnel(pro).creneau(c)
                .motif(motif)
                .statut(RendezVousStatut.CONFIRME)
                .build());
    }

    private static LocalDate prochainJourOuvre(LocalDate date) {
        return date.getDayOfWeek() == DayOfWeek.SUNDAY ? date.plusDays(1) : date;
    }

    // ------------------------------------------------------------------------------ Plans

    private List<PlanDto.Ligne> lignesNutrition() {
        return List.of(
                new PlanDto.Ligne("Lundi", "Menu du jour",
                        "Petit-déjeuner : pain complet (2 tranches), 1 œuf, thé sans sucre\n"
                                + "Déjeuner : couscous aux légumes (250 g) + poulet grillé (120 g)\n"
                                + "Collation : 1 pomme + 5 amandes\n"
                                + "Dîner : soupe de lentilles + salade tunisienne"),
                new PlanDto.Ligne("Mardi", "Menu du jour",
                        "Petit-déjeuner : yaourt nature + 3 dattes\n"
                                + "Déjeuner : lablabi (1 bol) avec pain complet\n"
                                + "Collation : 1 banane\n"
                                + "Dîner : sardines grillées (150 g) + slata mechouia"),
                new PlanDto.Ligne("Mercredi", "Menu du jour",
                        "Petit-déjeuner : pain complet + fromage frais + thé\n"
                                + "Déjeuner : ojja aux œufs (2 œufs) + salade de crudités\n"
                                + "Collation : 1 orange\n"
                                + "Dîner : poulet grillé (150 g) + riz (100 g) + légumes vapeur"),
                new PlanDto.Ligne("Jeudi", "Menu du jour",
                        "Petit-déjeuner : lait + flocons d'avoine + 1 c. à café de miel\n"
                                + "Déjeuner : brik au thon au four + salade tunisienne\n"
                                + "Collation : yaourt nature\n"
                                + "Dîner : chorba frik légère + 1 fruit"),
                new PlanDto.Ligne("Vendredi", "Menu du jour",
                        "Petit-déjeuner : pain complet, olives, tomate, huile d'olive\n"
                                + "Déjeuner : couscous au poisson (portion modérée) + légumes\n"
                                + "Collation : 5 amandes + 1 pomme\n"
                                + "Dîner : omelette aux épinards + salade"),
                new PlanDto.Ligne("Samedi", "Menu du jour",
                        "Petit-déjeuner : œuf dur + pain complet + thé à la menthe\n"
                                + "Déjeuner : pâtes complètes sauce tomate maison (200 g cuites) + thon\n"
                                + "Collation : 3 dattes\n"
                                + "Dîner : salade de pois chiches + yaourt"),
                new PlanDto.Ligne("Dimanche", "Jour plaisir équilibré",
                        "Un repas au choix du plat familial, en portion raisonnable (≈ 250 g), "
                                + "accompagné de légumes. Pas de boisson sucrée. Marche de 30 minutes après le repas.")
        );
    }

    private List<PlanDto.Ligne> lignesSport() {
        return List.of(
                new PlanDto.Ligne("Lundi", "Haut du corps — 45 min",
                        "Échauffement 5 min\nPompes (sur les genoux) 4 × 10\nRowing haltère 3 × 10 par bras\n"
                                + "Développé épaules 3 × 12\nPlanche 3 × 30 s\nÉtirements 5 min"),
                new PlanDto.Ligne("Mardi", "Marche rapide — 40 min",
                        "Allure soutenue, environ 4 km. Gardez une respiration régulière et hydratez-vous."),
                new PlanDto.Ligne("Mercredi", "Bas du corps — 45 min",
                        "Échauffement 5 min\nSquats 4 × 15\nFentes 3 × 12 par jambe\nPont fessier 3 × 15\n"
                                + "Mollets 3 × 20\nGainage latéral 3 × 25 s par côté"),
                new PlanDto.Ligne("Jeudi", "Récupération active — 20 min",
                        "Yoga doux ou étirements. Respiration profonde, aucune charge."),
                new PlanDto.Ligne("Vendredi", "Circuit full body — 40 min",
                        "4 tours : 40 s d'effort / 20 s de repos\nJumping jacks • Squats • Pompes inclinées • "
                                + "Mountain climbers • Gainage. 1 min de repos entre les tours."),
                new PlanDto.Ligne("Samedi", "Cardio au choix — 30 min",
                        "Vélo, course légère ou natation à intensité modérée (vous devez pouvoir parler)."),
                new PlanDto.Ligne("Dimanche", "Repos",
                        "Repos complet. Sommeil de qualité et bonne hydratation.")
        );
    }

    // ------------------------------------------------------------------------------ Historique

    private record Ligne(String aliment, double grammes) {
    }

    private void creerHistorique(User client, LocalDate aujourdhui) {
        String[][] petitsDejeuners = {
                {"Pain complet:70", "Œuf:60", "Yaourt nature:125"},
                {"Pain complet:60", "Dattes:30", "Lait:200"},
                {"Pain complet:50", "Fromage:30", "Olives:20"}
        };
        String[] nomsPetitDej = {"Petit-déjeuner œuf et pain complet", "Petit-déjeuner lait et dattes",
                "Petit-déjeuner pain et fromage"};

        String[][] dejeuners = {
                {"Couscous aux légumes:300", "Poulet grillé:100"},
                {"Lablabi:350", "Pain complet:40"},
                {"Ojja aux œufs:250", "Pain complet:60", "Salade tunisienne:150"},
                {"Brik au thon:120", "Salade tunisienne:200", "Riz cuit:100"}
        };
        String[] nomsDej = {"Couscous au poulet", "Lablabi", "Ojja et salade", "Brik au thon et riz"};

        String[][] diners = {
                {"Lentilles cuites:250", "Pain complet:40"},
                {"Sardines grillées:150", "Slata mechouia:150", "Pain complet:50"},
                {"Poulet grillé:150", "Riz cuit:150", "Salade tunisienne:150"},
                {"Pâtes cuites:250", "Sauce tomate:100", "Fromage:20"}
        };
        String[] nomsDiner = {"Lentilles et pain", "Sardines et slata mechouia", "Poulet, riz et salade",
                "Pâtes sauce tomate"};

        String[] activites = {"Marche", "Course à pied", "Vélo", "Musculation", "Yoga", "Natation"};
        double[] met = {3.5, 8.0, 6.0, 5.0, 2.5, 7.0};
        int[] durees = {40, 30, 45, 50, 35, 40};
        double poids = 82.0;

        for (int i = 14; i >= 1; i--) {
            LocalDate jour = aujourdhui.minusDays(i);
            if (i % 7 == 0) {
                continue;   // jours sans saisie : visibles comme « vides » dans l'historique
            }
            int a = i % 3;
            int b = i % 4;
            enregistrerRepas(client, jour, MealType.PETIT_DEJEUNER, nomsPetitDej[a], lignes(petitsDejeuners[a]));
            enregistrerRepas(client, jour, MealType.DEJEUNER, nomsDej[b], lignes(dejeuners[b]));
            enregistrerRepas(client, jour, MealType.DINER, nomsDiner[(i + 1) % 4], lignes(diners[(i + 1) % 4]));
            if (i % 2 == 0) {
                enregistrerRepas(client, jour, MealType.COLLATION, "Collation fruit",
                        lignes(new String[]{i % 4 == 0 ? "Pomme:150" : "Banane:120"}));
            }

            if (i % 2 == 0 || i % 3 == 0) {
                int k = i % activites.length;
                enregistrerActivite(client, jour, activites[k], durees[k], met[k], poids);
            }
        }

        // Aujourd'hui : un petit-déjeuner et une activité, modifiables depuis le journal
        enregistrerRepas(client, aujourdhui, MealType.PETIT_DEJEUNER, "Petit-déjeuner œuf et pain complet",
                lignes(petitsDejeuners[0]));
        enregistrerActivite(client, aujourdhui, "Marche", 30, 3.5, poids);
    }

    private List<Ligne> lignes(String[] definitions) {
        List<Ligne> lignes = new ArrayList<>();
        for (String def : definitions) {
            String[] parts = def.split(":");
            lignes.add(new Ligne(parts[0], Double.parseDouble(parts[1])));
        }
        return lignes;
    }

    private void enregistrerRepas(User client, LocalDate jour, MealType type, String nom, List<Ligne> lignes) {
        MealLog repas = MealLog.builder()
                .user(client).name(nom).type(type).date(jour).source("MANUAL")
                .build();
        for (Ligne ligne : lignes) {
            Optional<Food> aliment = foodRepository.findByName(ligne.aliment());
            if (aliment.isEmpty()) {
                continue;
            }
            BigDecimal grammes = BigDecimal.valueOf(ligne.grammes());
            BigDecimal calories = aliment.get().getCaloriesPer100g()
                    .multiply(grammes)
                    .divide(BigDecimal.valueOf(100), 1, RoundingMode.HALF_UP);
            repas.getItems().add(MealLogItem.builder()
                    .meal(repas).food(aliment.get()).quantityGrams(grammes).calories(calories)
                    .build());
        }
        if (!repas.getItems().isEmpty()) {
            mealLogRepository.save(repas);
        }
    }

    private void enregistrerActivite(User client, LocalDate jour, String type, int duree, double met, double poids) {
        int calories = (int) Math.round(met * 3.5 * poids / 200 * duree);
        activiteRepository.save(Activite.builder()
                .user(client).type(type).duree(duree).caloriesDepensees(calories).dateEnregistrement(jour)
                .build());
    }

    // ------------------------------------------------------------------------------ Outils

    private User utilisateur(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Professionnel de démonstration introuvable : " + email));
    }

    private void message(Conversation conversation, User expediteur, String contenu, LocalDateTime date, boolean lu) {
        messageRepository.save(Message.builder()
                .conversation(conversation).expediteur(expediteur).contenu(contenu).dateEnvoi(date).lu(lu)
                .build());
    }

    private void notification(User user, String type, String titre, String message, boolean lue) {
        notificationRepository.save(Notification.builder()
                .user(user).type(type).titre(titre).message(message).lue(lue)
                .build());
    }
}
