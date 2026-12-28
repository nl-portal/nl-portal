# Migratie-instructies NL-Portal 4.1.0

**[ADDRESS BEFORE RELEASE, nl-portal-issues#187] Uploads naar meer dan één Documenten API.**  
Heb je meer dan één configuratie onder `nl-portal.config.documentenapis.properties.configurations` en moeten uploads naar een andere configuratie dan `default-document-api`, zet dan op die `portalFileUpload` componenten de eigenschap `documentapi` op de naam van de configuratie. Zie [Documenten uploaden](../../functionaliteiten/taken.md#documenten-uploaden).

**[ADDRESS BEFORE RELEASE, nl-portal-issues#188] Maatwerk op de Machtigingsdienst.**  
Pas aanroepen aan naar `getAuthenticationMachtingsDienst`, `hasMachtingsDienst` en `authenticationMachtingsDiensten`.

**Frontend: `OIDC_AUTHORITY_URL` instellen (aanbevolen).**  
`OIDC_URL` en `OIDC_REALM` werken nog, maar zijn deprecated. Vervang ze in de configuratie van de frontend door `OIDC_AUTHORITY_URL` met de volledige issuer-URL. Voor Keycloak is dat `<OIDC_URL>/realms/<OIDC_REALM>`, bijvoorbeeld `https://keycloak.example.com/realms/nl-portal`. Gebruik je een eigen `config.js`, pas dan `window.OIDC_URL` en `window.OIDC_REALM` op dezelfde manier aan.
