# Campus : gestion universitaire (Spring Boot + frontend web)

Application complète : dashboard, CRUD étudiants via web services REST, authentification, paiement, assistant IA.

## Lancer
Prérequis : Java 17+ et Maven 3.9+.

    mvn spring-boot:run
    # puis ouvrir http://localhost:8080

Comptes de démonstration : `admin / admin123` (administration) et `etudiant / etudiant123` (étudiant).
Base H2 (fichier `./data/campus`), console : http://localhost:8080/h2-console

Assistant IA (optionnel) : `export ANTHROPIC_API_KEY=sk-ant-...` avant de lancer.

## Architecture
    Navigateur (static/index.html, fetch + Authorization: Basic)
            │  REST/JSON
    ┌───────▼──────────────── Spring Boot ─────────────────┐
    │ SecurityConfig   authentification BCrypt, rôles       │
    │ StudentController  CRUD /api/students                 │
    │ DashboardController /api/me, /api/stats               │
    │ PaymentController  /api/payments/checkout ──► PaymentGateway ─► (Wave, Orange Money, Stripe…)
    │                      └─► met à jour le solde de Student      │
    │ AiController ─► AiService ─► lit les Student ─► API Anthropic│
    └───────────────────────── JPA / H2 ───────────────────┘

## API
| Méthode | Route | Accès |
|---|---|---|
| GET | /api/me | connecté |
| GET | /api/stats | ADMIN |
| GET | /api/students | ADMIN : tous · STUDENT : son dossier |
| POST / PUT / DELETE | /api/students[/{id}] | ADMIN |
| GET | /api/payments | ADMIN : tous · STUDENT : les siens |
| POST | /api/payments/checkout | ADMIN ou l’étudiant concerné |
| POST | /api/ai/ask `{question}` | connecté |

## Passer en production
- **Paiement réel** : le paiement est simulé (`SimulatedPaymentGateway`). Créez une classe qui implémente `PaymentGateway` (Wave, Orange Money, PayDunya, Stripe…), gardez les clés dans des variables d’environnement et retirez `@Service` de la classe simulée.
- **Base de données** : remplacez H2 par PostgreSQL ou MySQL dans `application.properties`.
- **Sécurité** : servez en HTTPS, changez les mots de passe de démonstration et envisagez JWT ou OAuth2 à la place de HTTP Basic.
