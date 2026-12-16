# SA7TI backend local setup

The application expects a local MySQL database named `sahti`. Configure the
database connection and required credentials through environment variables
before starting the backend. Do not commit real values or files uploaded by
users.

Required variables:

- `JWT_SECRET`: a random signing key of at least 32 bytes
- `SAHTI_ADMIN_PASSWORD`: password for the seeded admin account

Optional variables:

- `DB_URL` (defaults to the local `sahti` database)
- `DB_USERNAME` (defaults to `root`)
- `DB_PASSWORD` (defaults to empty)
- `SAHTI_ADMIN_EMAIL` (defaults to `admin@sahti.tn`)
- `SAHTI_UPLOAD_DIR` (defaults to `uploads`)
- `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, and `MAIL_PASSWORD` (needed to send reset codes to real email inboxes; recipient addresses may use any provider)
- `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS`, and `MAIL_SMTP_STARTTLS_REQUIRED` (optional; defaults enable authenticated STARTTLS)
- `GEMINI_API_KEY` (needed for Premium photo based meal estimation)
- `GEMINI_MODEL` (optional; defaults to `gemini-3.8-flash`)

On Windows PowerShell, set the required variables for the current terminal
session before running `.\mvnw.cmd spring-boot:run`:

```powershell
$env:JWT_SECRET = "<generate-a-random-secret-of-at-least-32-bytes>"
$env:SAHTI_ADMIN_PASSWORD = "<choose-a-local-admin-password>"
```

To deliver forgot-password codes, configure an SMTP sender account. The SMTP
host and port can belong to any mail provider; the user receiving the reset
code can use any email provider. Add these values in the same terminal before
starting the backend:

```powershell
$env:MAIL_HOST = "<your SMTP server>"
$env:MAIL_PORT = "587"
$env:MAIL_USERNAME = "<SMTP sender address>"
$env:MAIL_PASSWORD = "<SMTP password or app password>"
```

For Premium meal-photo estimation, configure the Gemini key separately:

```powershell
$env:GEMINI_API_KEY = "<Gemini API key>"
```

Create the `sahti` database before the first launch. Hibernate updates the
tables on startup, and the backend seeds a small Tunisian food catalog for
demonstration. The shared client APIs are:

- `GET/PUT /api/profile`
- `GET /api/foods`
- `GET/POST/DELETE /api/meals`
- `GET/POST/DELETE /api/activities`
- `GET /api/progress`

Profile, meal, activity, and progress endpoints require a client JWT. Meal
calories are estimates derived from the selected catalog food and quantity.

The Premium endpoint `POST /api/ai/estimate-meal` accepts a multipart `image`
part (JPEG, PNG or WEBP, up to 5 MB), checks the client's active subscription,
and returns an AI estimate per 100 g for a meal photo. The default portion is
300 g and can be adjusted by the client. Set `GEMINI_API_KEY` in the backend
environment; the key must never be put in the Android app. This is a visual
estimate, not a measurement of the meal's actual weight or a medical result.

## Paiement en mode simulation

Le parcours local utilise une simulation gratuite : aucune carte ni aucun identifiant Konnect ne sont requis. La validation active un abonnement dans l application sans prelevement reel. Les references `DEMO-` indiquent cette simulation.
