# NL-Portal 4.1.0

## Nieuwe Functionaliteit

De volgende functionaliteiten zijn nieuw toegevoegd:

* **Documenten API kiezen per upload-component.**  
  Met de eigenschap `documentapi` op het `portalFileUpload` component kies je naar welke Documenten API-configuratie de bestanden gaan. Zonder `documentapi` gaan ze naar `default-document-api`. Zie [Documenten uploaden](../../functionaliteiten/taken.md#documenten-uploaden) en [Documenten API](../../functionaliteiten/integraties-en-bouwstenen/documenten-api.md).
* **Prefill voor acties van Open Product.**  
  Een actie kan een formulier openen dat is voorgevuld met gegevens uit het product. NL Portal maakt daarvoor een prefill-object in de Objecten API (`nl-portal.config.openproduct.properties.prefill.type-url`). Zie [Producten](../../functionaliteiten/producten.md).
* **Machtigingsdienst: producttypen en diensten in de configuratie.**  
  Een dienst kan nu ook producttypen beperken (`productTypes`): de ondernemer ziet dan alleen producten, thema's en hoofdthema's van die producttypen. Diensten kunnen ook direct in de configuratie staan (`nl-portal.authentication.machtingsdienst.configurations`), naast of in plaats van `resource-url`. Staat geen van de diensten uit het token in de configuratie, dan ziet de ondernemer ook geen producten en thema's, net als bij zaken en taken sinds 4.0.2. Zie [Machtigingsdienst](../../functionaliteiten/integraties-en-bouwstenen/machtigingsdienst.md).
* **Aantal taken in het voorbeeld instelbaar.**  
  `nl-portal.frontend.properties.overview-current-tasks-preview-length` (standaard `5`) bepaalt het aantal taken op de overzichtspagina en de themapagina's. De themapagina's gebruiken ook `overview-current-cases-preview-length` voor het aantal zaken. Zie [Frontend-features](../../configuratie/frontend-features.md#eigenschappen).
* **Form.io wordt pas geladen als een taakformulier opent.**
* **Document voor informatieobjecttype**
  Als documentapi property mee gegeven bij de upload zal deze als eerste gebruikt worden om de document configuratie te vinden, voor dat eventueel de informatieobjecttypeurl gebruikt wordt

* **Inloggen stopt als de OIDC-provider niet bereikbaar is.**  
  Is de OIDC-provider (bijvoorbeeld Keycloak) niet bereikbaar, dan probeert de frontend het inloggen `OIDC_MAX_RETRIES` keer opnieuw (standaard `3`), met `OIDC_RETRY_DELAY_SECONDS` ertussen (standaard `1`). Daarna toont de frontend de foutpagina, in plaats van de provider onbeperkt te blijven aanroepen. Een vernieuwing van het token die vastloopt op een timeout wordt ook maximaal `OIDC_MAX_RETRIES` keer opnieuw geprobeerd.
* **Elke OIDC-provider, niet alleen Keycloak.**  
  De frontend krijgt de volledige issuer-URL via `OIDC_AUTHORITY_URL` en bouwt geen Keycloak-URL meer op. De Content-Security-Policy van het frontend-image leidt de toegestane origin af van deze URL.
  De backend krijgt een volledige issuer-url via `KEYCLOAK_TOKEN_EXCHANGE_ENDPOINT_URL` to be keycloak independent, falling back to the token's iss claim when not set.
## Bugfixes

De volgende bugs zijn opgelost

* **Bedrijf zonder hoofdvestiging ziet zijn gegevens.**  
  Heeft het basisprofiel in het Handelsregister geen hoofdvestiging, dan toont Mijn gegevens de bedrijfsgegevens toch. Zonder vestigingsnummer in het token blijft het bezoekadres leeg. Zie [Mijn gegevens](../../functionaliteiten/mijn-gegevens.md).

## Breaking changes

**Voor iedereen (ook gebruikers van de Docker-images):**

* **[ADDRESS BEFORE RELEASE, nl-portal-issues#187] Uploads gaan niet meer op informatieobjecttype naar een Documenten API.**  
  In 4.0.0 ging een upload naar de configuratie waarvan de `document-type-url` overeenkwam met het informatieobjecttype van de upload. Vanaf 4.1.0 gaat een upload naar de configuratie in `documentapi`, en anders naar `default-document-api`. Zie migratie-instructies.

**Alleen voor broncode-ontwikkelaars en maatwerkimplementaties:**


* **[ADDRESS BEFORE RELEASE, nl-portal-issues#188] `AuthenticationMachtigingsDienstService`: methodes en property hernoemd.**  
  `getAuthenticationMachtingDienst` heet nu `getAuthenticationMachtingsDienst`, `hasMachtingDienst` heet `hasMachtingsDienst` en `authenticationMachtingDiensten` heet `authenticationMachtingsDiensten` (nu een `MutableList`). `AuthenticationMachtigingsDienst` staat nu in `AuthenticationMachtigingsDienstConfig.kt` (zelfde package). `AuthenticationMachtigingsDienst` en `AuthenticationMachtigingsDienstConfig` zijn geen `data class` meer.
* **[ADDRESS BEFORE RELEASE, nl-portal-issues#189] Haalcentraal HR: `hoofdvestiging` is nullable.**  
  `Embedded.hoofdvestiging` is nu `Vestiging?`.

## Deprecations

* **Frontend: `OIDC_URL` en `OIDC_REALM`.**  
  Gebruik `OIDC_AUTHORITY_URL`. Is `OIDC_AUTHORITY_URL` niet gezet, dan gebruikt de frontend nog `<OIDC_URL>/realms/<OIDC_REALM>`, en leidt het frontend-image de CSP-origin af van `OIDC_URL`. Zie migratie-instructies.
* **`OidcProvider`: props `url` en `realm`.**  
  Gebruik `authorityUrl` met de volledige issuer-URL. Zonder `authorityUrl` gebruikt `OidcProvider` nog `${url}/realms/${realm}`.

## Migratie-instructies

**[ADDRESS BEFORE RELEASE, nl-portal-issues#187] Uploads naar meer dan één Documenten API.**  
Heb je meer dan één configuratie onder `nl-portal.config.documentenapis.properties.configurations` en moeten uploads naar een andere configuratie dan `default-document-api`, zet dan op die `portalFileUpload` componenten de eigenschap `documentapi` op de naam van de configuratie. Zie [Documenten uploaden](../../functionaliteiten/taken.md#documenten-uploaden).

**[ADDRESS BEFORE RELEASE, nl-portal-issues#188] Maatwerk op de Machtigingsdienst.**  
Pas aanroepen aan naar `getAuthenticationMachtingsDienst`, `hasMachtingsDienst` en `authenticationMachtingsDiensten`.

**Frontend: `OIDC_AUTHORITY_URL` instellen (aanbevolen).**  
`OIDC_URL` en `OIDC_REALM` werken nog, maar zijn deprecated. Vervang ze in de configuratie van de frontend door `OIDC_AUTHORITY_URL` met de volledige issuer-URL. Voor Keycloak is dat `<OIDC_URL>/realms/<OIDC_REALM>`, bijvoorbeeld `https://keycloak.example.com/realms/nl-portal`. Gebruik je een eigen `config.js`, pas dan `window.OIDC_URL` en `window.OIDC_REALM` op dezelfde manier aan.

## Bekende problemen

Er zijn geen bekende problemen

<!--
Checklist bij de release (verwijder dit blok in de release notes):
- Vervang in documentation/ elke aanduiding "Beschikbaar in een toekomstige versie van NL Portal." en
  "(toekomstige versie)" van functionaliteit in deze release door "Beschikbaar vanaf NL Portal x.x.x.".
  Zie bijdragen/documentatie-schrijven.md.
- Er staat geen "ADDRESS BEFORE RELEASE" meer in deze release notes: elke gemarkeerde breaking change is
  backwards compatible gemaakt (en staat dan onder Deprecations) of is een beveiligingsfix.
-->
