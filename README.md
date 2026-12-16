# SA7TI — application Android client

Application native Android en Kotlin et Jetpack Compose. Elle utilise l’API
Spring Boot existante du projet SAHTI : comptes clients, profil, aliments,
journal des repas, activités, demandes d’accompagnement et suivi Premium
restent enregistrés dans la même base MySQL que le site. Ce dossier est un
projet Android Studio autonome ; le code web n’est pas inclus.

## Architecture

L’organisation suit la structure MVVM demandée :

```text
tn/sahti/mobile/
├── MainActivity.kt
├── activities/       # activités Android complémentaires si nécessaire
├── adapters/         # adaptation DTO → modèles d’affichage Compose
├── api/              # Retrofit, endpoints et configuration HTTP
├── database/         # persistance locale de la session
├── fragments/        # écrans Compose client, accueil et accompagnement
├── models/           # modèles API et modèles d’affichage
├── repositories/     # accès aux données et règles de compte
├── utils/            # champs partagés, calendrier et messages d’erreur
└── viewmodels/       # états StateFlow et actions des écrans
```

`MainActivity.kt` reste le point d’entrée déclaré dans le manifeste. Les écrans
Compose affichent les états des `ViewModel` et transmettent leurs actions ; les
champs de formulaire temporaires restent dans les composables.

## Ouvrir et lancer

1. Ouvrir ce dossier `SAHTI-Mobile` dans Android Studio et laisser Gradle se synchroniser.
2. Démarrer le backend et MySQL du projet SAHTI sur le port `8081`.
3. Lancer l’application sur un émulateur Android. L’émulateur utilise
   `http://10.0.2.2:8081/` pour joindre le backend du poste.
   Pour un téléphone physique connecté au même Wi-Fi, compiler avec l’adresse
   IPv4 LAN du poste ; `10.0.2.2` est réservé à l’émulateur.

La réinitialisation du mot de passe dépend du SMTP configuré côté backend.
Définir `MAIL_USERNAME` et `MAIL_PASSWORD` dans l’environnement du backend pour
que le code de réinitialisation soit envoyé par courriel. L’application affiche
un message explicite si le serveur ne peut pas envoyer ce courriel.

L’estimation des calories par photo utilise Gemini côté backend (aucune clé
secrète n’est intégrée à l’APK). Définir `GEMINI_API_KEY` sur le backend ; le
modèle par défaut est `gemini-3.8-flash` et peut être changé via `GEMINI_MODEL`.
L’estimation visuelle et la portion de 300 g sont indicatives : le client peut
modifier la portion avant d’ajouter le repas au journal. La photo est envoyée au
backend pour analyse par le service Gemini.

Pour compiler l’APK debug depuis PowerShell :

```powershell
.\gradlew.bat assembleDebug
```

L’APK est créé dans `app/build/outputs/apk/debug/app-debug.apk`.

Pour un téléphone physique, remplacer l’adresse par celle du poste qui exécute
le backend et autoriser le port `8081` sur le profil réseau privé du pare-feu :

```powershell
.\gradlew.bat assembleDebug -PsahtiApiBaseUrl=http://192.168.1.13:8081/
```

L’adresse `192.168.1.13` est un exemple à remplacer si elle change. Le téléphone
et le poste doivent être sur le même réseau Wi-Fi. Pour une version release,
fournir l’adresse HTTPS du backend :

```powershell
.\gradlew.bat assembleRelease -PsahtiApiBaseUrl=https://api.exemple.tn/
```

Le serveur doit être déployé et accessible par l’appareil. Les identifiants DB
restent uniquement côté backend ; l’application ne se connecte jamais à MySQL
directement.

## Fonctions client

- Inscription client, connexion, session persistante et déconnexion.
- Récupération du mot de passe par code, avec les mêmes règles de mot de passe
  que le site (8 caractères minimum, lettres et chiffres).
- Profil : genre, date de naissance, taille, poids, objectif, activité,
  préférences et allergies.
- À l’enregistrement du profil, le tableau de bord calcule l’IMC comme sur le
  site. Pour un profil féminin adulte, il peut estimer les prochaines règles,
  l’ovulation et la fenêtre fertile à partir des informations locales de cycle.
- Les champs du profil reprennent les plages de validation du site : taille et
  poids selon l’âge, objectifs, préférences/allergies de 500 caractères, et
  durées de cycle et de règles.
- Accueil client, suivi du statut Premium et demandes nutrition / coaching avec
  consentement explicite et validation des champs comme sur le site.
- Gestion des demandes acceptées, des abonnements et des formules individuelles
  ou Duo. Le paiement reste une simulation sans débit ni collecte de carte.
- Plans personnalisés, demandes de rendez-vous selon les disponibilités,
  messagerie réservée aux suivis Premium actifs, réclamations et notifications.
- Recettes publiées avec recherche et filtre par catégorie.
- La liste de recettes est visible par tous les comptes clients ; elle combine
  les recettes publiées par l’équipe et une sélection de recettes SA7TI.
- Image d’accueil SA7TI et image de fond de connexion reprises du site ; les
  champs de date utilisent un calendrier et les valeurs de taille, poids et
  portions un clavier numérique.
- Les photos de recette publiées par un administrateur sont chargées depuis le
  backend SAHTI.
- Le scan est réservé aux comptes ayant un abonnement Premium actif. Il propose
  un aliment depuis l’image et estime ses calories à partir du catalogue SAHTI
  et d’une portion de départ modifiable de 300 g ; le modèle visuel seul ne peut
  pas mesurer le poids réel de l’assiette.
- Catalogue SAHTI, recherche des aliments, choix de portion et journal quotidien.
- Suivi des séances d’activité, progression et suppression d’entrées.
- Photo d’un repas analysée par le service IA Gemini via le backend pour
  proposer le nom du plat et les calories par 100 g. La portion initiale de
  300 g est modifiable avant l’ajout au journal ; l’estimation doit être
  confirmée par le client.

L’analyse reste une estimation visuelle : elle ne mesure pas le poids réel et
peut confondre des recettes proches. La photo est transmise au backend, puis au
service Gemini pour analyse. Une clé `GEMINI_API_KEY` doit être configurée côté
serveur.

Pour la configuration du backend et de MySQL, voir `backend/README.md` dans le
dépôt SAHTI.
