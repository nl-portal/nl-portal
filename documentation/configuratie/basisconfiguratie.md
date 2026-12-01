# Basisconfiguratie

Dit is de configuratie die NL Portal nodig heeft om te draaien, ook als alle functionaliteiten uit staan. De
functionaliteiten zelf configureer je per pagina onder [Functionaliteiten](../functionaliteiten/overzicht.md).

| Onderdeel | Wat je instelt |
|---|---|
| [Deployment guide](deployment-guide.md) | Images, Helm charts en de schrijfwijze van environment variabelen. |
| [Keycloak](keycloak.md) | Inloggen van inwoners en ondernemers, en de token exchange. |
| [Database](database.md) | PostgreSQL-verbinding en migraties. |
| [Beveiliging](beveiliging/README.md) | CORS, publieke endpoints, security headers en actuator. |
| [Connectiviteit](connectiviteit.md) | Het aansluiten van systemen in de datalaag. |
| [Frontend-features](frontend-features.md) | Instellingen die de frontend van de backend krijgt. |

Minimaal heeft de backend nodig:

```shell
DATABASE_URL=jdbc:postgresql://postgres:5432/nl-portal
DATABASE_USERNAME=nlportal
DATABASE_PASSWORD=<wachtwoord>
JWKS_URI=https://keycloak.example.com/realms/nl-portal/protocol/openid-connect/certs
KEYCLOAK_CLIENT_ID=nl-portal-backend
KEYCLOAK_CLIENT_SECRET=<secret>
```

Zie `docker-compose/imports/backend.env` en `docker-compose/imports/frontend.env` in de monorepo voor een complete
voorbeeldconfiguratie.
