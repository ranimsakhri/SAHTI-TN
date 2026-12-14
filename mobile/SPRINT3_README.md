# SA7TI TN — Sprint 3 : MVP Accompagnement Premium (partie MOBILE)

Architecture **MVVM** conservée : `models` → `api` (Retrofit) → `repositories` → `viewmodels` (+ Factory) → `activities` / `fragments` (ViewBinding) + `adapters`.
Thème SA7TI conservé (vert `#75A77A`, vert foncé `#1E4D3A`, crème `#FDF6E9`, or `#F2C94C`) ; couleurs et styles centralisés dans `res/values/colors.xml` et `styles_sahti.xml`.

## Besoins couverts côté mobile

| BF | Fonctionnalité | Écran / classe |
|----|----------------|----------------|
| BF05 | Choix du type d'accompagnement (nutritionniste / coach) | `AccompagnementFragment` (onglet « Accompagnement ») |
| BF06 | Choix de l'abonnement mensuel / annuel + paiement simulé | `AbonnementActivity`, `PaiementActivity` |
| BF07 | Gestion + état de l'abonnement (statut, dates, annulation) | `MonAbonnementActivity`, carte d'état dans `AccompagnementFragment`, badge « Premium ✓ » dans `AccueilFragment` |
| BF15 | Recherche / consultation des professionnels validés | `ProfessionnelsActivity`, `ProfessionnelDetailActivity` |
| BF16 | Demande d'accompagnement + suivi | `DemandeAccompagnementActivity`, `MesDemandesActivity` |
| BF17 | Messagerie client ↔ professionnel | `ConversationsActivity`, `ChatActivity` (actualisation toutes les 5 s) |
| BF18 | Rendez-vous (créneaux, réservation, annulation) | `PrendreRendezVousActivity`, `RendezVousActivity` |
| BF24 | Historique des paiements (vue client) | `MonAbonnementActivity` + `PaiementAdapter` |

### Règles d'accès Premium (mobile)
* `SessionManager.isPremium()` : état d'abonnement mis en cache (ACTIF et non expiré), mis à jour par `AbonnementRepository`.
* Sans Premium : les raccourcis (demandes, messagerie, rendez-vous) renvoient vers l'offre ; le backend reste l'autorité.
* Si le backend répond **HTTP 403 avec `{"code":"PREMIUM_REQUIRED"}`** (ou HTTP 402), `appelerApi()` lève une `PremiumRequiredException` et `BaseAccompagnementActivity.gererErreur()` affiche « Fonctionnalité Premium » avec un bouton vers les offres.

### Paiement simulé
Aucun champ de carte : `PaiementActivity` envoie seulement `{plan, typeAccompagnement, simulerEchec}`. Le choix « Paiement accepté / refusé » sert à démontrer les deux cas.

## Contrat d'API attendu du backend (Spring Boot, JWT déjà géré par `AuthInterceptor`)

| Méthode | URL | Corps | Réponse |
|---------|-----|-------|---------|
| GET | `api/abonnements/mon-abonnement` | – | `AbonnementResponse` (`statut` = `AUCUN` si aucun abonnement) |
| POST | `api/abonnements/souscrire` | `{plan: MENSUEL\|ANNUEL, typeAccompagnement, simulerEchec}` | `{abonnement, paiement{statut: REUSSI\|ECHOUE, reference, montant…}, message}` |
| POST | `api/abonnements/annuler` | – | `AbonnementResponse` (`renouvellementAuto=false`, accès jusqu'à `dateFin`) |
| GET | `api/abonnements/paiements` | – | `[PaiementResponse]` |
| GET | `api/professionnels?type=&q=` | – | `[ProfessionnelResponse]` (**uniquement validés par l'admin**, Premium requis) |
| GET | `api/professionnels/{id}` | – | `ProfessionnelResponse` |
| GET | `api/professionnels/{id}/creneaux` | – | `[CreneauResponse]` (créneaux libres) |
| POST | `api/demandes` | `{professionnelId, objectif, message}` | `DemandeResponse` (statut `EN_ATTENTE`) |
| GET | `api/demandes` | – | `[DemandeResponse]` (`conversationId` renseigné si `ACCEPTEE`) |
| PUT | `api/demandes/{id}/annuler` | – | `DemandeResponse` |
| GET | `api/conversations` | – | `[ConversationResponse]` |
| GET | `api/conversations/{id}/messages` | – | `[MessageResponse]` (`expediteurRole`: `CLIENT` / `NUTRITIONNISTE` / `COACH`) |
| POST | `api/conversations/{id}/messages` | `{contenu}` | `MessageResponse` |
| POST | `api/rendez-vous` | `{creneauId, motif}` | `RendezVousResponse` (refus si demande non acceptée) |
| GET | `api/rendez-vous` | – | `[RendezVousResponse]` |
| PUT | `api/rendez-vous/{id}/annuler` | – | `RendezVousResponse` |

Erreurs : corps JSON `{ "code": "...", "message": "..." }` (le `message` est affiché tel quel dans l'app).
Les formats exacts sont dans `app/src/main/java/.../models/`. Dates : `yyyy-MM-dd`, heures : `HH:mm`, date-heure ISO.

## Scénario de démonstration de bout en bout
1. Connexion client → onglet **Accompagnement** (badge « Offre découverte »).
2. Choisir **Nutritionniste** ou **Coach** → offres **Mensuel / Annuel** → **Paiement simulé** (accepté).
3. Abonnement actif (badge « Premium ✓ ») → liste des professionnels validés → fiche.
4. **Demander un accompagnement** → (web : le professionnel accepte) → **Mes demandes** → *Ouvrir la conversation*.
5. **Messagerie** : échange de messages.
6. **Prendre rendez-vous** sur un créneau → **Mes rendez-vous** (annulation possible).
7. **Mon abonnement** : état, dates, historique des paiements, annulation.

## Hors périmètre de ce zip
Le projet fourni ne contenait que l'application **Android**. Les parties **WEB** (espaces nutritionniste / coach / administrateur, validation des professionnels BF22, suivi des paiements BF24 côté admin, disponibilités) et **BACKEND** (règles Premium, abonnement, paiement simulé) sont à implémenter selon le contrat d'API ci-dessus.

## Fichiers ajoutés / modifiés
* **Ajoutés** : `models/*` (Abonnement, Paiement, Professionnel, Demande, Conversation, Message, Creneau, RendezVous, Plan…), `api/*Api.kt` (5), `repositories/*` (5), `viewmodels/*` (5 + `AccompagnementViewModelFactory`), `activities/*` (12), `fragments/AccompagnementFragment`, `adapters/*` (7), `utils/ApiHelper`, `FormatUtils`, `StatutUi`, `AccompagnementConstants`, layouts `activity_*`, `item_*`, `fragment_accompagnement`, `view_toolbar_sahti`, drawables/styles/couleurs.
* **Modifiés** : `RetrofitClient` (5 API), `SessionManager` (état Premium), `DashboardActivity` (onglet Accompagnement), `AccueilFragment` (bouton + badge Premium), `AndroidManifest.xml`, `app/build.gradle.kts` (RecyclerView), `colors.xml`.

> Le code n'a pas pu être compilé dans mon environnement (pas de SDK Android) : faire un *Sync Gradle* puis *Build* dans Android Studio.


---
## Mise à jour : accompagnement complété (Sprint 3 + 4)
* **Backend fourni** : tous les endpoints ci-dessus existent maintenant (voir `SAHTI_FINAL/backend_copie/LISEZMOI.md`), avec des **données de test** :
  se connecter avec `client.demo@sahti.tn` / `Client123` (Premium actif) pour voir immédiatement professionnels, demandes, messagerie, rendez-vous, plans, notifications et historique.
* **Journal → Activités du jour** : bouton **Modifier** (uniquement pour le jour courant, comme les repas) — `PUT api/activites/{id}`.
* **Historique & progression** (nouvel écran, Accompagnement → Mon espace Premium) : 7 / 30 / 90 jours, moyennes, totaux, barres jour par jour — `GET api/progress/history`.
* Corrections : nom du professionnel manquant dans « Demande à … », la confirmation de demande, « Disponibilités de … » et la confirmation de rendez-vous.
* Notifications : icône pour les demandes (🤝).
