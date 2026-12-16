# Modélisation UML de SAHTI

> **Périmètre vérifié dans le code de l’application.** Ce document décrit les pages Angular déclarées dans `web/src/app/app.routes.ts`, leurs actions visibles et les entités JPA du backend. Les demandes de suivi sont visibles aux professionnels validés correspondant au type demandé et disposant de créneaux ; le premier à traiter la demande y est associé. Le paiement est une simulation interne, sans débit bancaire réel.

## 1. Acteurs et fonctionnalités visibles

| Acteur | Écran / accès | Actions effectivement proposées |
|---|---|---|
| Visiteur | Accueil, `/login`, `/register`, `/pro/register`, `/forgot-password` | Consulter l’accueil, créer un compte client, déposer un dossier coach/nutritionniste avec justificatifs, se connecter, demander une réinitialisation du mot de passe. |
| Client | `/dashboard`, `/journal`, `/client/care`, `/client/payment` | Gérer son profil et le profil enfant, consulter l’aide et la boîte de réception, consulter les recettes publiées et leur fiche, demander un suivi, consulter ses demandes/plans/rendez-vous/messages/réclamations/notifications, enregistrer repas et activités, consulter les aliments du catalogue, demander un rendez-vous, souscrire à une offre via une simulation de paiement. |
| Coach | `/professional` | Gérer profil et disponibilités, consulter/traiter les demandes reçues, voir les clients autorisés, consulter leur progression, publier un programme sportif, gérer les rendez-vous, échanger des messages, consulter ses notifications. |
| Nutritionniste | `/professional/nutrition` | Mêmes fonctions professionnelles disponibles, avec publication de plans nutritionnels au lieu de programmes sportifs. |
| Administrateur | `/admin` | Voir les indicateurs, examiner les candidatures professionnelles, gérer les comptes, consulter les abonnements et paiements simulés, traiter les signalements, gérer le catalogue alimentaire et les recettes. |

Les routes professionnelles et d’administration sont protégées par authentification et rôle. La création d’un dossier professionnel ne donne pas immédiatement accès à l’espace professionnel : sa validation administrative est requise. Une demande sans professionnel choisi est visible par les professionnels validés du type demandé qui ont publié des disponibilités ; le premier professionnel qui l’accepte lui est associé. Dès qu’un coach ou un nutritionniste accepte le client, toutes les autres demandes en attente de ce client sont retirées des boîtes de réception de tous les autres professionnels, quelle que soit leur spécialité, et ne peuvent pas être acceptées. Le diagramme de cas d’utilisation ci-dessous exclut les opérations backend non présentées comme action dans l’interface.

## 2. Diagramme de cas d’utilisation

```mermaid
flowchart LR
  V[Visiteur]
  C[Client]
  P[Professionnel]
  CO[Coach]
  NU[Nutritionniste]
  A[Administrateur]
  CO -->|spécialise| P
  NU -->|spécialise| P

  subgraph SAHTI[Application SAHTI]
    UC1([Créer un compte client])
    UC2([Déposer un dossier professionnel])
    UC3([Se connecter])
    UC4([Réinitialiser le mot de passe])
    UC5([Gérer son profil client])
    UC5a([Gérer le profil enfant et consulter son IMC])
    UC5b([Consulter l’aide et la boîte de réception])
    UC6([Consulter les recettes publiées])
    UC7([Afficher ingrédients et préparation])
    UC8([Enregistrer un repas])
    UC9([Calculer les calories du repas])
    UC10([Consulter le catalogue alimentaire])
    UC11([Enregistrer une activité])
    UC12([Demander un suivi coach ou nutrition])
    UC13([Consulter demandes et abonnements])
    UC14([Retirer ou rétablir le consentement])
    UC15([Consulter un plan reçu])
    UC16([Demander un rendez-vous])
    UC17([Consulter et gérer ses rendez-vous])
    UC18([Échanger des messages])
    UC19([Déposer et suivre une réclamation])
    UC20([Consulter les notifications])
    UC21([Souscrire à une offre])
    UC22([Simuler et confirmer le paiement])
    UC23([Gérer profil professionnel])
    UC24([Gérer ses disponibilités])
    UC25([Consulter les demandes reçues])
    UC26([Accepter ou refuser une demande])
    UC27([Consulter les clients autorisés et leur progression])
    UC28([Créer un plan ou programme pour un client])
    UC29([Confirmer ou refuser un rendez-vous])
    UC30([Examiner les candidatures professionnelles])
    UC31([Gérer les comptes utilisateurs])
    UC32([Consulter abonnements et paiements])
    UC33([Traiter les réclamations])
    UC34([Gérer les aliments du catalogue])
    UC35([Gérer et publier les recettes])
    UC36([Consulter le tableau de bord d’administration])
  end

  V --> UC1
  V --> UC2
  V --> UC3
  V --> UC4
  C --> UC3
  C --> UC5
  C --> UC5a
  C --> UC5b
  C --> UC6
  UC6 -. "ouvrir une recette" .-> UC7
  C --> UC8
  UC8 -. "calcul automatique selon les données de l'aliment et la quantité" .-> UC9
  C --> UC10
  C --> UC11
  C --> UC12
  C --> UC13
  C --> UC14
  C --> UC15
  C --> UC16
  C --> UC17
  C --> UC18
  C --> UC19
  C --> UC20
  C --> UC21
  UC21 --> UC22
  P --> UC3
  P --> UC23
  P --> UC24
  P --> UC25
  P --> UC26
  P --> UC27
  P --> UC28
  P --> UC29
  P --> UC18
  P --> UC20
  A --> UC3
  A --> UC30
  A --> UC31
  A --> UC32
  A --> UC33
  A --> UC34
  A --> UC35
  A --> UC36
```

**Règles de lecture :** coach et nutritionniste sont des spécialisations de l’acteur Professionnel. L’affichage des calories est calculé à partir de la quantité saisie et des calories pour 100 g de l’aliment sélectionné (ou renseigné en saisie libre). « Paiement » désigne la confirmation d’une simulation ; aucun paiement réel n’est exécuté.

Dans l’interface actuelle, le rendez-vous et la messagerie sont accessibles après acceptation du suivi, avec consentement actif, et abonnement actif. Le client ne peut transmettre une demande de suivi qu’après avoir donné son consentement au partage indiqué dans le formulaire.

## 3. Diagramme de classes métier (entités persistées)

Les classes sont les entités JPA du backend. Les associations correspondent aux références JPA et clés étrangères du modèle ; les champs ont été réduits aux propriétés métier utiles pour lire le diagramme. `Recipe` conserve les ingrédients et la préparation comme texte et n’est pas associée à `Food`. Les données du profil enfant utilisées pour le repère de croissance sont sauvegardées par le navigateur dans `localStorage` ; elles n’ont pas d’entité ou de table côté backend.

```mermaid
classDiagram
  direction LR

  class User {
    Long id
    String nom
    String prenom
    String email
    String passwordHash
    Role role
    UserStatus status
    LocalDateTime createdAt
  }
  class ClientProfile {
    Long id
    String gender
    LocalDate birthDate
    BigDecimal heightCm
    BigDecimal weightKg
    String goal
    String activityLevel
    String dietaryPreferences
    String allergies
  }
  class ProfessionalApplication {
    Long id
    Role type
    String specialite
    String bio
    String cvPath
    String lettrePath
    String diplomePath
    ApplicationStatus status
    LocalDateTime submittedAt
    LocalDateTime reviewedAt
  }
  class ProfessionalAvailability {
    Long id
    int weekday
    LocalTime startsAt
    LocalTime endsAt
  }
  class CoachingRequest {
    Long id
    boolean consentGiven
    Role professionalType
    String message
    CoachingRequestStatus status
    LocalDateTime createdAt
  }
  class Appointment {
    Long id
    LocalDateTime startsAt
    String status
    String mode
    String note
  }
  class Subscription {
    Long id
    String service
    String period
    String status
    LocalDate startDate
    LocalDate endDate
    String paymentReference
  }
  class DemoPayment {
    Long id
    String reference
    String service
    String period
    int amountTnd
    String status
    LocalDateTime createdAt
    LocalDateTime usedAt
  }
  class WellnessPlan {
    Long id
    String type
    String title
    String details
    LocalDate startsOn
    LocalDate endsOn
    LocalDateTime createdAt
  }
  class DirectMessage {
    Long id
    String content
    LocalDateTime sentAt
    LocalDateTime readAt
  }
  class AppNotification {
    Long id
    String title
    String body
    boolean read
    LocalDateTime createdAt
  }
  class Report {
    Long id
    String category
    String details
    String status
    LocalDateTime createdAt
  }
  class Food {
    Long id
    String name
    String category
    String origin
    String serving
    BigDecimal caloriesPer100g
    BigDecimal proteinPer100g
    BigDecimal carbohydratesPer100g
    BigDecimal fatPer100g
    String photoPath
  }
  class MealEntry {
    Long id
    String customFoodName
    BigDecimal customCaloriesPer100g
    MealType type
    LocalDate date
    BigDecimal quantityGrams
  }
  class ActivityEntry {
    Long id
    String type
    LocalDate date
    int durationMinutes
    ActivityIntensity intensity
    String notes
  }
  class PasswordResetToken {
    Long id
    String token
    LocalDateTime expiresAt
    boolean used
  }
  class Recipe {
    Long id
    String name
    String category
    String description
    String ingredients
    String instructions
    int prepMinutes
    boolean published
    String photoPath
  }

  class Role {
    <<enumeration>>
    CLIENT
    COACH
    NUTRITIONNISTE
    ADMIN
  }
  class UserStatus {
    <<enumeration>>
    ACTIF
    EN_ATTENTE
    SUSPENDU
    REFUSE
  }
  class ApplicationStatus {
    <<enumeration>>
    EN_ATTENTE
    APPROUVE
    REFUSE
  }
  class CoachingRequestStatus {
    <<enumeration>>
    EN_ATTENTE
    ACCEPTEE
    REFUSEE
  }
  class MealType {
    <<enumeration>>
    PETIT_DEJEUNER
    DEJEUNER
    DINER
    COLLATION
  }
  class ActivityIntensity {
    <<enumeration>>
    FAIBLE
    MODEREE
    ELEVEE
  }

  User "1" *-- "0..1" ClientProfile : profil client
  User "1" *-- "0..1" ProfessionalApplication : dossier professionnel
  User "1" <-- "0..*" ProfessionalAvailability : professionnel
  User "1" <-- "0..*" CoachingRequest : client demandeur
  User "0..1" <-- "0..*" CoachingRequest : professionnel destinataire
  User "1" <-- "0..*" Appointment : client
  User "1" <-- "0..*" Appointment : professionnel
  User "1" <-- "0..*" Subscription : titulaire
  User "1" <-- "0..*" DemoPayment : payeur
  User "1" <-- "0..*" WellnessPlan : client destinataire
  User "0..1" <-- "0..*" WellnessPlan : professionnel auteur
  User "1" <-- "0..*" DirectMessage : expediteur
  User "1" <-- "0..*" DirectMessage : destinataire
  User "1" <-- "0..*" AppNotification : destinataire
  User "1" <-- "0..*" Report : auteur
  User "0..1" <-- "0..*" Report : utilisateur signale
  User "1" <-- "0..*" MealEntry : client
  Food "0..1" <-- "0..*" MealEntry : aliment du catalogue
  User "1" <-- "0..*" ActivityEntry : client
  User "1" <-- "0..*" PasswordResetToken : compte

  User ..> Role : role
  User ..> UserStatus : statut
  ProfessionalApplication ..> ApplicationStatus : statut
  CoachingRequest ..> CoachingRequestStatus : statut
  MealEntry ..> MealType : type de repas
  ActivityEntry ..> ActivityIntensity : intensite
```

### Correspondance interface ↔ modèle

| Information affichée ou saisie | Classe / données utilisées |
|---|---|
| Recettes, fiche recette, photo | `Recipe` : nom, catégorie, description, ingrédients, instructions, durée, publication et chemin photo. Seules les recettes publiées sont présentées au client. |
| Catalogue alimentaire et calories | `Food` : valeurs nutritionnelles pour 100 g ; `MealEntry` : aliment choisi ou saisie libre, quantité, type et date. Le backend renvoie l’entrée avec les calories calculées. |
| Demande et décision de suivi | `CoachingRequest` liée au client et au professionnel destinataire ; statut en attente, acceptée ou refusée ; consentement du client. |
| Créneaux et rendez-vous | `ProfessionalAvailability` définit les jours/heures ; `Appointment` relie client et professionnel avec date, mode, note et statut. |
| Offres et confirmation simulée | `DemoPayment` porte référence/montant/état ; `Subscription` représente l’abonnement activé. La référence est aussi conservée sur l’abonnement. |
| Plans publiés | `WellnessPlan` est associé au client et au professionnel auteur ; les détails contiennent le plan nutritionnel ou le programme sportif. |
| Messages, alertes, réclamations | `DirectMessage`, `AppNotification` et `Report` relient les informations aux comptes concernés. |

## 4. Diagrammes de séquence des parcours principaux

### 4.1 Connexion

Le formulaire de connexion appelle le service Angular, qui envoie les identifiants au backend. Après vérification du compte, la réponse contient le jeton et le rôle utilisés par l’application pour ouvrir l’espace autorisé.

```mermaid
sequenceDiagram
  actor Utilisateur
  participant Login as Page login
  participant Auth as AuthService Angular
  participant Controller as AuthController
  participant Service as AuthService Spring
  participant Users as UserRepository
  participant JWT as JwtUtil

  Utilisateur->>Login: Saisir email et mot de passe, cliquer Se connecter
  Login->>Auth: login(identifiants)
  Auth->>Controller: POST /api/auth/login
  Controller->>Service: login(LoginRequest)
  Service->>Users: Rechercher le compte par email
  Users-->>Service: Utilisateur trouvé
  Service->>Service: Vérifier le mot de passe et le statut du compte
  Service->>JWT: Générer le jeton d’authentification
  JWT-->>Service: Jeton
  Service-->>Controller: AuthResponse (jeton, rôle, identité)
  Controller-->>Auth: Réponse HTTP 200
  Auth->>Auth: Enregistrer la session côté navigateur
  Auth-->>Login: Connexion réussie
  Login-->>Utilisateur: Ouvrir l’espace associé au rôle
```

### 4.2 Demande de suivi client, puis décision du professionnel

La demande est créée depuis la rubrique « Accompagnement » du tableau de bord client. Une demande sans professionnel choisi est visible par les professionnels validés du type choisi qui disposent de créneaux. Le premier professionnel qui accepte la demande lui est associé ; toutes les autres demandes du même client sont alors masquées aux autres professionnels, y compris ceux de l’autre spécialité. Il n’y a pas d’étape d’affectation par l’admin dans ce parcours.

```mermaid
sequenceDiagram
  actor Client
  participant Care as Tableau de bord / formulaire de suivi
  participant API as CoachingRequestController
  participant Service as CoachingRequestService
  participant DB as Base de données
  actor Pro as Coach ou nutritionniste
  participant Workspace as Espace professionnel

  Client->>Care: Choisir coach/nutrition, saisir le message et donner son consentement
  Care->>API: POST /api/coaching-requests ou /batch
  API->>Service: create(client authentifié, demande)
  Service->>DB: Chercher les professionnels validés du type demandé avec disponibilités
  DB-->>Service: Destinataires professionnels
  Service->>DB: Enregistrer CoachingRequest (EN_ATTENTE, professionnel non affecté)
  Service->>DB: Créer une notification pour chaque professionnel destinataire
  DB-->>Service: Demande et notifications créées
  Service-->>Care: 201 + demande
  Care-->>Client: Afficher la demande dans « Demandes & abonnements »
  Pro->>Workspace: Ouvrir « Demandes & clients »
  Workspace->>API: GET /api/coaching-requests/inbox
  API->>Service: inbox(professionnel authentifié)
  Service->>DB: Charger les demandes de son type non attribuées ou déjà attribuées à lui
  DB-->>Workspace: Demandes avec client, message et statut
  Pro->>Workspace: Cliquer Accepter ou Refuser
  Workspace->>API: PATCH /api/coaching-requests/{id} (ACCEPTEE ou REFUSEE)
  API->>Service: review(professionnel authentifié, id, statut)
  Service->>DB: Vérifier que la demande est en attente et de son type
  Service->>DB: Associer le professionnel si la demande n’en a pas encore
  Service->>DB: Enregistrer le statut accepté/refusé et notifier le client
  DB-->>Service: Statut enregistré
  Service-->>Workspace: Demande mise à jour
  Workspace-->>Pro: Afficher le nouveau statut
```

### 4.3 Ajouter un repas et obtenir l’estimation calorique

Le client choisit soit un aliment du catalogue, soit une saisie libre. Pour le catalogue, les calories par 100 g viennent de l’aliment administré. Pour une saisie libre, le client fournit les calories indiquées ou estimées pour 100 g. Le backend calcule l’estimation dans la conversion en réponse (`MealEntryDto.from`) selon la quantité et renvoie cette valeur à l’interface.

```mermaid
sequenceDiagram
  actor Client
  participant Journal as Page « Journal & activités »
  participant FoodAPI as FoodController
  participant MealAPI as MealController
  participant Service as MealService
  participant FoodRepo as FoodRepository
  participant MealRepo as MealEntryRepository
  participant DTO as MealEntryDto
  participant DB as Base de données

  Client->>Journal: Ouvrir l’ajout d’un repas
  Journal->>FoodAPI: GET /api/foods?q=...&category=...
  FoodAPI->>FoodRepo: Rechercher dans le catalogue
  FoodRepo->>DB: Lire foods
  DB-->>Journal: Aliments et données nutritionnelles / 100 g
  Client->>Journal: Choisir aliment, quantité, type et date
  Journal->>MealAPI: POST /api/meals
  MealAPI->>Service: create(client authentifié, entrée)
  Service->>FoodRepo: Charger l’aliment choisi (si catalogue)
  FoodRepo-->>Service: Aliment et calories / 100 g
  Service->>MealRepo: Enregistrer MealEntry liée au client
  MealRepo->>DB: INSERT meals
  DB-->>MealRepo: Entrée enregistrée
  MealRepo-->>Service: MealEntry enregistrée
  Service->>DTO: from(MealEntry)
  DTO->>DTO: calories / 100 g × quantité en g ÷ 100
  DTO-->>Service: entrée avec caloriesEstimated
  Service-->>Journal: 201 + entrée et estimation calorique
  Journal-->>Client: Mettre à jour le journal et le total affiché
```

### 4.4 L’administrateur publie une recette, le client la consulte

La création/modification et la publication se font dans l’onglet « Recettes » de l’administration. Le client consulte uniquement les recettes publiées depuis le tableau de bord ; le clic sur une carte ouvre les détails déjà chargés.

```mermaid
sequenceDiagram
  actor Admin
  participant AdminUI as Administration / Recettes
  participant AdminAPI as AdminController
  participant RecipeRepo as RecipeRepository
  participant DB as Base de données
  actor Client
  participant Dashboard as Tableau de bord client
  participant PublicAPI as PlusController
  participant PlusService

  Admin->>AdminUI: Enregistrer une recette et son état de publication
  AdminUI->>AdminAPI: POST /api/admin/recipes ou PUT /api/admin/recipes/{id}
  AdminAPI->>RecipeRepo: Enregistrer Recipe
  RecipeRepo->>DB: INSERT/UPDATE recipes
  DB-->>AdminUI: Recette enregistrée
  opt Ajouter ou remplacer la photo
    AdminUI->>AdminAPI: POST /api/admin/recipes/{id}/image (multipart)
    AdminAPI->>DB: Enregistrer le chemin du fichier image
  end
  Client->>Dashboard: Ouvrir les recettes
  Dashboard->>PublicAPI: GET /api/recipes
  PublicAPI->>PlusService: publishedRecipes()
  PlusService->>RecipeRepo: Charger les recettes publiées
  RecipeRepo->>DB: SELECT recipes publiées
  DB-->>Dashboard: Recettes, ingrédients, préparation et photo
  Client->>Dashboard: Cliquer une recette
  Dashboard->>Dashboard: showRecipe(recette déjà chargée)
  Dashboard-->>Client: Ouvrir la fiche détaillée
```

### 4.5 Demander un rendez-vous selon les disponibilités

Le client choisit un coach ou nutritionniste, consulte ses créneaux, puis envoie une demande de rendez-vous. Le professionnel peut confirmer ou refuser la demande dans son onglet « Rendez-vous ».

```mermaid
sequenceDiagram
  actor Client
  participant Care as Page « Mes suivis »
  participant API as PlusController
  participant Service as PlusService
  participant DB as Base de données
  actor Pro as Coach ou nutritionniste
  participant Workspace as Espace professionnel

  Care->>API: GET /api/coaching-requests/mine
  API->>Service: mine(client authentifié)
  Service->>DB: Charger les demandes du client
  DB-->>Care: Demandes et professionnels associés
  Care-->>Client: Proposer les professionnels dont le suivi est accepté
  Client->>Care: Consulter les créneaux proposés
  Care->>API: GET /api/professionals/{professionalId}/availability
  API->>Service: clientAvailability(client, professionalId)
  Service->>DB: Charger ProfessionalAvailability
  DB-->>Care: Jours et horaires disponibles
  Client->>Care: Choisir date, heure, mode et envoyer
  Care->>API: POST /api/appointments
  API->>Service: book(client authentifié, rendez-vous)
  Service->>DB: Enregistrer Appointment (DEMANDE)
  DB-->>Care: Rendez-vous créé
  Pro->>Workspace: Ouvrir l’onglet « Rendez-vous »
  Workspace->>API: GET /api/appointments
  API->>Service: appointments(professionnel authentifié)
  Service->>DB: Charger les rendez-vous associés
  DB-->>Workspace: Rendez-vous en attente
  Pro->>Workspace: Confirmer ou refuser
  Workspace->>API: PATCH /api/appointments/{id}?status=...
  API->>Service: reviewAppointment(pro, id, statut)
  Service->>DB: Mettre à jour le rendez-vous
  DB-->>Workspace: Nouveau statut
```

### 4.6 Souscription et paiement simulé

Cette séquence correspond à la page de paiement actuelle. La confirmation active l’abonnement et apparaît dans l’administration. Elle ne déclenche aucun débit auprès d’une banque ou d’un prestataire externe.

```mermaid
sequenceDiagram
  actor Client
  participant Care as Page « Mes suivis »
  participant API as PlusController
  participant Service as PlusService
  participant DB as Base de données
  participant Payment as Page « Paiement »
  actor Admin
  participant AdminUI as Administration / Paiements

  Client->>Care: Choisir offre et période, accepter les conditions
  Care->>API: POST /api/payments/checkout
  API->>Service: createCheckout(client, offre, période)
  Service->>DB: Créer DemoPayment en attente et sa référence
  DB-->>Care: Référence, montant et offre
  Care->>Payment: Ouvrir le formulaire de paiement avec les détails
  Client->>Payment: Choisir carte ou e-Dinar simulé et confirmer
  Payment->>API: POST /api/payments/{reference}/verify
  API->>Service: verifyPayment(client, reference)
  Service->>DB: Marquer DemoPayment « SIMULATION » et créer Subscription « ACTIF »
  DB-->>Payment: Confirmation et état de l’abonnement
  Payment-->>Client: Afficher le reçu de simulation et le suivi activé
  Admin->>AdminUI: Ouvrir l’onglet « Paiements » ou « Abonnements »
  AdminUI->>API: GET /api/admin/payments ou /api/admin/subscriptions
  API->>Service: Charger les opérations et abonnements
  Service->>DB: Lire DemoPayment et Subscription
  DB-->>AdminUI: Afficher les lignes enregistrées
```

## 5. Contrôles de cohérence pour la soutenance

- Chaque cas d’utilisation listé est rattaché à une page ou à un bouton/comportement présent dans l’interface décrite ci-dessus.
- Les chemins d’API cités sont ceux utilisés par les pages et contrôleurs actuels ; les contrôleurs sont montrés comme échanges internes, pas comme acteurs de l’interface.
- Dès l’acceptation d’un client par un professionnel, ses autres demandes en attente disparaissent des boîtes de réception de tous les professionnels.
- Les parcours client → professionnel de demande de suivi et de rendez-vous ne passent pas par une affectation admin.
- « Paiement » est explicitement une simulation locale ; les choix carte et e-Dinar sont des options visuelles de simulation.
- Le diagramme de classes couvre les entités métier persistées et leurs associations. Les composants Angular, DTO, contrôleurs, services et repositories ne sont pas des entités métier et ne sont donc pas mélangés aux classes JPA.
