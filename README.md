# Projet - Audit offensif et sécurisation d'une application Web et de ses API REST

**Module :** Sécurité des applications — ENSET Mohammedia (II-CCN / Master SDIA)
**Binôme :** ECHBANI ELIDRISSI Aya, Nisrine ACHIR
**Encadrant :** Pr. Abdelmajid BOUSSELHAM

Application de **gestion de demandes** (Spring Boot + JWT + API REST), développée en deux
états pour illustrer la démarche d'audit offensif puis de sécurisation.

---

## 1. Les deux branches Git

| Branche | État | Usage |
|---|---|---|
| `vulnerable` | Application volontairement vulnérable | Partie 3 : audit offensif (captures « Avant ») |
| `secure` | Mêmes fonctionnalités, failles corrigées | Partie 5-6 : validation (captures « Après ») |

```bash
git checkout vulnerable   # pour attaquer
git checkout secure       # pour montrer la correction
```

Le code est identique à l'exception des mécanismes de sécurité : c'est ce qui rend la
comparaison Avant/Après cohérente.

---

## 2. Technologies

Spring Boot 3.5, Spring Security, Spring Data JPA, **base H2 en mémoire** (aucune
installation), JWT (jjwt), OpenAPI/Swagger (springdoc), Spring Boot Actuator, Java 21.

---

## 3. Lancer l'application

```bash
mvnw.cmd spring-boot:run          # Windows
./mvnw spring-boot:run            # Linux / macOS
```

- Application : http://localhost:8081
- Swagger UI : http://localhost:8081/swagger-ui.html
- Contrat OpenAPI (pour Schemathesis) : http://localhost:8081/v3/api-docs
- Console H2 : http://localhost:8081/h2-console (JDBC URL `jdbc:h2:mem:demandesdb`)

### Comptes de test (créés au démarrage)

| Utilisateur | Mot de passe | Rôle |
|---|---|---|
| admin | admin123 | ADMIN |
| alice | alice123 | USER |
| bob | bob123 | USER |

---

## 4. Endpoints de l'API

| Méthode | URL | Accès attendu |
|---|---|---|
| POST | /api/auth/register | Public |
| POST | /api/auth/login | Public |
| GET | /api/demandes | Utilisateur connecté (ses demandes) |
| POST | /api/demandes | Utilisateur connecté |
| GET | /api/demandes/{id} | Propriétaire de la demande |
| GET | /api/demandes/search?objet=... | Utilisateur connecté |
| GET | /api/admin/users | ADMIN |
| GET | /api/admin/demandes | ADMIN |
| PATCH | /api/admin/demandes/{id} | ADMIN |

---

## 5. Vulnérabilités présentes dans la branche `vulnerable`

Chaque faille est commentée dans le code (chercher `VULNERABILITE`), et détectable par un
outil précis.

| # | Faille | OWASP | Emplacement | Outil de détection |
|---|---|---|---|---|
| V1 | IDOR / BOLA (pas de contrôle du propriétaire) | A01 / API1 | `DemandeController.consulter` | Burp (rejouer avec un autre id) |
| V2 | Escalade verticale (routes `/admin` ouvertes) | A01 / API5 | `SecurityConfig`, `AdminController` | Burp, test manuel |
| V3 | Injection SQL (concaténation) | A03 | `DemandeController.rechercher` | ZAP (actif), Semgrep |
| V4 | CORS permissif (`*`) | A05 | `CorsConfig` | ZAP (passif), Burp |
| V5 | Actuator entièrement exposé | A05 | `application.properties` | ZAP, navigateur |
| V6 | Messages d'erreur détaillés (stack trace) | A05 | `application.properties` | ZAP, Burp |
| V7 | En-têtes HTTP de sécurité absents | A05 | `SecurityConfig` | ZAP, Burp |
| V8 | Mots de passe en clair (NoOpPasswordEncoder) | A07 | `SecurityConfig`, `DataInit` | Semgrep, revue de code |
| V9 | Secret JWT faible, en dur, expiration 24 h | A07 | `JwtUtil`, `application.properties` | Semgrep, revue de code |

---

## 6. Corrections apportées dans la branche `secure`

| # | Correction |
|---|---|
| V1 | `consulter` vérifie le propriétaire → **403** sinon |
| V2 | `/api/admin/**` restreint à `hasRole('ADMIN')` |
| V3 | Recherche via **requête paramétrée** (plus de concaténation) |
| V4 | CORS limité à `http://localhost:5173` |
| V5 | Actuator réduit à `/actuator/health` |
| V6 | Messages d'erreur génériques |
| V7 | En-têtes ajoutés par Spring Security (configuration par défaut activée) |
| V8 | **BCryptPasswordEncoder** |
| V9 | Secret JWT fort et externalisé, expiration 15 min |

---

## 7. Démarche d'audit (résumé)

1. **Burp Suite** — tests manuels : IDOR, accès admin, rejeu de requêtes.
2. **OWASP ZAP** — DAST : analyse passive (en-têtes, CORS, Actuator) et active (injection).
3. **Semgrep** — SAST : concaténation SQL, secret en dur, mot de passe en clair.
4. **Schemathesis** — tests automatisés des endpoints à partir du contrat OpenAPI.
5. **OWASP ASVS** — matrice de conformité (authentification, contrôle d'accès, entrées,
   tokens, configuration).

---

## 8. Structure du projet

```
src/main/java/ma/enset/demandes/
  DemandesApplication.java
  model/        User, Demande, Role
  repo/         UserRepository, DemandeRepository
  security/     JwtUtil, JwtFilter, SecurityConfig
  config/       CorsConfig, OpenApiConfig, DataInit
  web/          AuthController, DemandeController, AdminController
  dto/          AuthDtos, DemandeDtos
src/main/resources/application.properties
```

> Aucun secret réel n'est présent. Les données de test sont fictives. Les tests offensifs
> ne doivent être exécutés que sur cette application locale.
