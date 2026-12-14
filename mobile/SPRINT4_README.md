# SAHTI TN — Mobile (Sprints 2 → 4)

Application Android (Kotlin, MVVM, ViewBinding) pour les **clients**. Même architecture et même thème
que les sprints précédents (fond vert `sahti_bg`, cartes crème, boutons vert foncé / or).

## Ce qui change dans cette version

### 1. Règle « jours passés en lecture seule » (repas ET activités)
- `utils/JournalRules.kt` : seul le jour courant est modifiable.
- Journal : sur un jour passé, les boutons *Ajouter* et *Supprimer* disparaissent et un bandeau
  « 🔒 consultation uniquement » s'affiche. Les dates futures ne sont pas sélectionnables.
- Les **activités sont maintenant chargées pour la date choisie** (avant, elles affichaient toujours celles
  d'aujourd'hui, quel que soit le jour).
- Le backend applique la même règle (codes `DAY_LOCKED` / `FUTURE_DAY`) : la règle ne dépend pas de l'appli.

### 2. Repas composés d'ingrédients (calories = somme)
- Écran « Ajouter un repas » : type, **nom du plat**, puis ingrédients choisis par **listes déroulantes**
  (catégorie → ingrédient) + quantité en grammes. Exemple : pâtes + tomate + épices.
- Chaque ingrédient affiche ses kcal ; le total du repas est la somme. Quantité modifiable (✎) ou ingrédient retiré (✕).
- Le backend **recalcule** les calories avec les valeurs de la base (`/api/meal-logs`).
- Le journal affiche chaque repas avec ses ingrédients.

### 3. Scan du plat par IA — Premium uniquement
- Zone « 📸 Scanner mon plat » dans la section ingrédients.
  - Non Premium → redirection vers **AbonnementActivity → PaiementActivity** (paiement simulé).
  - Premium → `ScanPlatActivity` (appareil photo ou galerie) → `POST api/ai/analyze-food`.
- L'IA ne peut choisir que des ingrédients de la base SAHTI ; le résultat (aliments, grammes, kcal, niveau de
  confiance) **pré-remplit la liste des ingrédients** : l'utilisateur corrige puis valide (BF12).
- Le backend refuse l'analyse sans abonnement actif (`403 PREMIUM_REQUIRED`) : le contrôle ne repose pas que sur l'appli.

### 4. Sprint 4 côté client
- **BF21 Notifications** : cloche avec compteur sur l'accueil, écran `NotificationsActivity`.
- **BF19 / BF20** : `MesPlansActivity` (plan alimentaire du nutritionniste, programme sportif du coach) — Premium.
- **BF26** : `PlanIaActivity`, proposition **indicative** de plan nutritionnel (avertissement + bouton
  « Faire valider par un nutritionniste »).
- Accès depuis l'onglet Accompagnement → « Mon espace Premium ».

### 5. Corrections
- `ProfilRequest.kt` n'avait pas de déclaration `package` (les imports échouaient).
- Suppression des déclarations d'`Activity` pour des Fragments dans le manifeste.
- Anciens fichiers remplacés : `MealApi`, `RepasApi`, `MealEntryDto`, `CreateMealRequest`, `Repas*`, factories dédiées
  (une seule `AccompagnementViewModelFactory` pour tous les ViewModels).
- Packages unifiés (`repositories`, `viewmodels`).

## Architecture (MVVM)
```
api/            Retrofit (MealApi, ActiviteApi, AiApi, PlanApi, NotificationApi, …)
models/         DTO (MealLogModels, AiModels, PlanModels, NotificationResponse, …)
repositories/   MealRepository, FoodRepository, ActiviteRepository, AiRepository, PlanRepository, NotificationRepository
viewmodels/     MealViewModel, FoodViewModel, ActiviteViewModel, ScanViewModel, PlanViewModel, PlanIaViewModel, NotificationViewModel
activities/     AjouterRepasActivity, ScanPlatActivity, NotificationsActivity, MesPlansActivity, PlanIaActivity, …
fragments/      JournalFragment (réécrit), AccueilFragment, AccompagnementFragment, …
utils/          JournalRules, PremiumGate, ImageUtils, ApiHelper (+ PremiumRequiredException)
```

## Endpoints utilisés
| Fonction | Endpoint |
|---|---|
| Aliments | `GET api/foods?q=&category=` |
| Repas du jour | `GET api/meal-logs?date=` · `POST api/meal-logs` · `DELETE api/meal-logs/{id}` |
| Activités | `GET api/activites?date=` · `POST api/activites` · `DELETE api/activites/{id}` |
| Scan IA (Premium) | `POST api/ai/analyze-food` (multipart `image`) |
| Plan IA (Premium) | `POST api/ai/nutrition-plan-proposal` |
| Plans (Premium) | `GET api/nutrition-plans/mine` · `GET api/workout-plans/mine` |
| Notifications | `GET api/notifications` · `PUT api/notifications/{id}/lue` · `PUT api/notifications/lire-tout` |

Ces endpoints sont fournis par `backend_patch.zip`. Les endpoints du Sprint 3 (professionnels, demandes,
conversations, rendez-vous) restent ceux décrits dans `SPRINT3_README.md`.

## Lancer
1. Appliquer `backend_patch` sur le backend (copier les fichiers `backend/src/...` et `application.properties`).
2. IA réelle : définir `ANTHROPIC_API_KEY` (optionnel `SAHTI_AI_MODEL`). **Sans clé, le backend répond en mode
   DÉMO** (résultat fictif, signalé dans l'appli) — pratique pour une démonstration hors ligne.
3. Ouvrir `sahtiTN_mobile` dans Android Studio, vérifier `BASE_URL` dans `RetrofitClient` (émulateur : `http://10.0.2.2:8080/`).
4. Scénario de test : s'inscrire → profil → Journal → ajouter un repas (pâtes, tomate, épices) → vérifier le total →
   cliquer « Scanner mon plat » (redirige vers le paiement) → s'abonner (paiement simulé) → scanner → corriger → enregistrer →
   choisir un jour passé (lecture seule).

## Limites connues
- Le code n'a pas pu être compilé dans l'environnement de génération (pas de SDK Android ni de Maven) : une première
  synchronisation Gradle / compilation dans Android Studio est nécessaire.
- Le **plan IA** fonctionne par règles si aucune clé d'IA n'est configurée.
- La création des plans par les professionnels (Web) n'est pas dans ce livrable ; l'endpoint `POST` existe côté backend.
