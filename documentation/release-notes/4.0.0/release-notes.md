# NL-Portal 4.0.0

## Nieuwe Functionaliteit

* **Eén versienummer voor libraries en images.**  
  De backend-libraries, frontend-libraries en de backend- en frontend-images hebben voortaan hetzelfde versienummer.
* **Frontend-features vanuit de backend.**  
  De frontend haalt feature-toggles en -eigenschappen op via `GET /api/public/frontend` (`nl-portal.frontend.toggles.*` en `nl-portal.frontend.properties.*`, env `NLPORTAL_FRONTEND_*`) in plaats van via `window.*`. Hiermee zijn onder andere de onderhoudsmelding op de overzichtspagina, de contactmomenten op de zaakdetailpagina en het aantal zaken in het overzichtsvoorbeeld configureerbaar. Zie [Frontend-features](../../configuratie/frontend-features.md).
* **Snelle links in de mobiele weergave.**  
  Frontend-`MenuItems` kunnen nu ook worden getoond in de nieuwe sectie **Quick Links** op de overzichtspagina. Zo kunnen gebruikers in de mobiele weergave sneller naar belangrijke onderdelen navigeren.
* **Uniforme documentafhandeling.**  
  Besluiten-, openproduct- en productdocumenten worden nu op dezelfde manier getoond en gedownload als zaak- en berichtdocumenten. Zie [Document filtering](../../functionaliteiten/integraties-en-bouwstenen/documenten-api.md#document-filtering).
* **Den Haag-componenten bijgewerkt naar de laatste versie.**
* **Zoeken naar klantcontacten beperken op gekoppeld object.**  
  Er is een optie toegevoegd om het zoeken naar klantcontact(en) te beperken op basis van de referentie van het gekoppelde object. Hiermee kunnen implementaties het zoeken naar contacten beperken tot contacten die zijn gekoppeld aan een OpenZaak-zaak, een OpenProduct-product of beide.
* **Ping-endpoint voor monitoring.**  
  Voor monitoring tools is er een ping endpoint beschikbaar gekomen `GET /api/public/ping`, response is platte tekst. Dit endpoint is standaard uit gezet. Via property kan deze aangezet worden via `nl-portal.support.ping-endpoint.enabled=true` of met de environment variabele `NLPORTAL_SUPPORT_PINGENDPOINT_ENABLED=true`.
* **Ondersteuning voor Keycloak standard token exchange (v2).**  
  De variant kies je met `nl-portal.authentication.keycloak.token-exchange-version` (`v1` of `v2`), of via de env-variabele `KEYCLOAK_TOKEN_EXCHANGE_VERSION`. `v1` blijft de standaardwaarde, dus bestaande omgevingen wijzigen niet van gedrag. Met `v2` zijn de `KC_FEATURES` vlaggen, de fine-grained token-exchange permission en de aparte token-exchange client niet langer nodig; twee clients volstaan. Zie [Standard token exchange (v2)](../../configuratie/keycloak-token-exchange-v2.md).

## Bugfixes

* **Backend- en frontend-dependencies bijgewerkt.**
* **Productstatus `in_aanvraag` werkt weer.**  
  De toegestane status `in_aanvraag` van een product ging mis bij het serialiseren en deserialiseren. Dit is opgelost.
* **Form.io-labels niet meer dubbel in taakformulieren.**  
  Form.io-componenten in taakformulieren tonen het label en de beschrijving niet meer dubbel. Dit gold onder andere voor `datetime`, `phoneNumber`, `url`, `currency`, `time`, `address` en `radio`.
* **`hideLabel` werkt voor meer Form.io-componenten.**  
  De instelling `hideLabel` (Hide label) werkt nu voor tekstvelden, tekstvakken, datum/tijd, select, adres, radio en selectboxes. Het label wordt verborgen en het veld krijgt een `aria-label`, zodat het voor schermlezers benoemd blijft. Formulieren die `hideLabel` al aan hadden staan, tonen dit label vanaf deze versie dus niet meer.
* **Nauwkeuriger bedragen in `payment-direct`.**  
  `payment-direct` gaat nauwkeuriger om met decimalen in bedragen.
* **`payment-direct` controleert de return URL.**  
  `payment-direct` gebruikt een meegegeven return URL alleen als die dezelfde origin heeft als de `return-url` van het betaalprofiel, anders die `return-url`.
* **Beveiligingsheaders in het frontend-image.**  
  Het frontend-image stuurt nu `X-Frame-Options`, `Strict-Transport-Security` (met `includeSubDomains` en `preload`), `X-Content-Type-Options` en `Referrer-Policy` mee. De Content-Security-Policy bevat `frame-src` en `frame-ancestors` en geen `localhost` meer. Foutpagina's en de `Server`-header tonen geen nginx-versie meer.

## Breaking changes

**Voor iedereen (ook gebruikers van de Docker-images):**
* **Enum `OpenProductFrequentie` gewijzigd.**  
  De enum `OpenProductFrequentie` is gewijzigd en ondersteunt nu ook een lege waarde.
* **Nieuwe imagenamen.**  
  De backend- en frontend-images heten nu `ghcr.io/nl-portal/nl-portal-backend` en `ghcr.io/nl-portal/nl-portal-frontend`, met hetzelfde versienummer als de libraries. Wijs je deployment naar de nieuwe images. Zie migratie-instructies.
* **Frontend feature-configuratie via `window.*` is verwijderd.**  
  Het gaat om `config.js` en `config.template.js`. `window.*` bevat nu alleen nog OIDC- en API-URL-configuratie; alle feature-toggles en -eigenschappen worden nu op de backend gezet. Zie migratie-instructies.
* **Documenten API: `rsin` en `document-type-url` zijn verplicht.**  
  Elke configuratie onder `nl-portal.config.documentenapis.properties.configurations.<naam>` moet nu een `rsin` en een `document-type-url` hebben (env: `NLPORTAL_CONFIG_DOCUMENTENAPIS_PROPERTIES_CONFIGURATIONS_<NAAM>_RSIN` en `..._DOCUMENTTYPEURL`). `document-type-url` is het standaard informatieobjecttype (bijvoorbeeld "Bijlage") voor uploads waarbij het formulier geen specifiek type meegeeft, zodat elk document een type heeft. Ontbrak een van beide, dan gaf uploaden een nullpointer; nu weigert de Documenten API de upload. Zie migratie-instructies.
* **Uploads zijn standaard maximaal 5 MB per bestand.**  
  Spring Boot 4.2 begrenst een geüpload bestand standaard op 1 MB. NL Portal zet die grens op 5 MB (`spring.webflux.multipart.max-disk-usage-per-part`); een groter bestand geeft een fout. Pas de grens aan met `SPRING_WEBFLUX_MULTIPART_MAXDISKUSAGEPERPART` (bijvoorbeeld `25MB`) en laat de maximale bestandsgrootte in je formulieren daarop aansluiten.
* **Actuator-toegang is opt-in.**  
  Alleen `/actuator/health` is nog open. `/actuator/refresh`, `/actuator/restart` en andere actuator-endpoints zijn alleen bereikbaar als je actuator-toegang aanzet. Zie migratie-instructies.
* **Backend-proxy in het frontend-image is opt-in.**  
  Het frontend-image stuurt `/graphql` en `/api` standaard niet meer door naar `localhost:8080`. Zet de proxy aan met `BACKEND_PROXY_ENABLED=true` en `BACKEND_PROXY_URL`, of routeer deze paden via de ingress naar de backend. Zie migratie-instructies.
* **[Configuration Panel 3.0.0](https://github.com/nl-portal/nl-portal-configuration-panel/blob/release/3.x/documentation/release-notes/3.x.x/3.0.0/release-notes.md) vereist, met versleuteling.**  
  NL Portal 4.0 werkt niet met een Configuration Panel 2.x. Met `CONFIGURATION_PANEL_ENABLED=true` is `CONFIGURATION_PANEL_ENCRYPTION_KEY` verplicht, tenzij `CONFIGURATION_PANEL_ENCRYPTION_ENABLED=false`. Zie migratie-instructies.

**Alleen voor broncode-ontwikkelaars en maatwerkimplementaties:**

* **Upgrade naar Spring Boot 4.2.0.**  
  Spring Framework 7 / Spring Security 7, Kotlin 2.4.21. Bouwen en uitbreiden vereist Java 21; controleer eigen code, configuratie en dependencies op Spring Boot 4- / Spring Security 7-wijzigingen. Ook naar een nieuwe major versie: Apache Tika 4, json-path 3 en kotlin-logging 8.
* **Frontend-platform bijgewerkt.**  
  React 19, Vite 8, TypeScript 6.0. Vereist Node 24.
* **Nieuwe base images.**  
  Het backend-image draait op `eclipse-temurin:21-jre-noble` (Ubuntu 24.04) in plaats van Alpine; het frontend-image op `nginx/nginx-unprivileged:1.31.9-alpine-slim`. Bouw je een eigen image op basis van het backend-image, gebruik dan `apt-get` in plaats van `apk`.
* **Den Haag design tokens bijgewerkt naar `@gemeente-denhaag/design-tokens` 1.6.2.**  
  Vanaf 1.6.0 zijn de kleurschalen hernoemd en is een aantal tokens verwijderd. De Den Haag-componenten die met de libraries meekomen gebruiken de nieuwe namen. Overschrijf je in je eigen thema Den Haag-tokens, of verwijs je ernaar (bijvoorbeeld in je `--nlportal-*` tokens), dan hebben die geen effect meer: de Den Haag-kleuren komen weer door en spacing valt weg. Zie migratie-instructies.
* **Haalcentraal HR: `hoofdvestiging` is `vestiging` geworden.**  
  In de GraphQL-response is `hoofdvestiging` gewijzigd naar `vestiging`. Hierdoor krijg je ook het juiste adres als je bent ingelogd voor een vestiging.
* **`rsin` en `documentTypeUrl` niet langer nullable.**  
  `DocumentApisConfig.DocumentenApisConfigProperties.DocumentApiConfig`: `rsin` en `documentTypeUrl` zijn niet langer nullable (`String` met standaardwaarde `""`).
* **`payment-direct` is opgesplitst in producent en afnemer.**  
  `payment-direct` is nu alleen de interne API voor Worldline Direct (`DirectPaymentService` voor checkout en status, `DirectPaymentWebhookService` voor het controleren van webhooks) en heeft geen eigen GraphQL of REST meer. De taak-module neemt het betalen van taken over via deze API: `doDirectPayment` en `getDirectPaymentStatus` zijn vervangen door `doTaakPayment` en `getTaakPaymentStatus`, die bedrag, kenmerk en order-id uit de taak halen. Het webhook-endpoint `/api/public/payment/direct/postsale` is ongewijzigd en zit nu in de taak-module. Maatwerk en toekomstige app-features kunnen dezelfde interne API gebruiken voor hun eigen betalingen.

## Deprecations

* **Keycloak legacy token exchange (v1).**  
  De legacy token exchange is verouderd. In de hele 4.x-lijn blijft `v1` de standaardwaarde, zodat bestaande omgevingen niets hoeven te wijzigen; draai je op `v1`, dan meldt de applicatie dat bij het opstarten met een waarschuwing. In **5.0** wordt `v2` de standaard — dat is een breaking change — en in een latere release verdwijnt `v1` helemaal. Migreren kan zonder downtime, zie [Migratie van v1 naar v2](../../configuratie/keycloak-token-exchange-v2.md#migratie-van-v1-naar-v2).

## Removals

* **`payment`-module (Ogone) verwijderd.**  
  Gebruik in plaats daarvan de `payment-direct`-module.
* **`messaging`-module verwijderd.**  
  De `messaging`-module (`nl.nl-portal:messaging`) is verwijderd, samen met de Spring Cloud Stream consumers voor portal case- en taakberichten (`UpdatePortalCaseMessage`, `UpdateExternalIdPortalCaseMessage` en vergelijkbare berichten).

Bekend probleem in 3.x (ook beschreven in de release notes van 3.1.2), voor wie nog op 3.x zit:
* **`CreateExternalCaseMessage` bevat de ruwe `submission`.**  
  De `messaging`-module publiceert bij het aanmaken van een case een `CreateExternalCaseMessage` (destination `create-external-case`) met de **ruwe** `submission` zoals de gebruiker die heeft ingediend, en niet de versie die tegen het JSON-schema van de case definition is gefilterd en gevalideerd. Dit is bewust: afnemers van de libraries kunnen use cases hebben die wij niet kunnen voorzien. Verwerk je deze berichten, bijvoorbeeld om een zaak aan te maken? Valideer de `submission` dan zelf tegen het schema van de case definition (`caseDefinitionId`) en negeer velden die niet in het schema staan.

## Migratie-instructies

Kom je van een oudere 3.x-versie? Lees eerst de release notes van de 3.x-versies na de jouwe in de 3.x-documentatie (versiekiezer linksboven).

**Messaging-module verwijderd.**  
Verwijder de dependency `nl.nl-portal:messaging` uit je `pom.xml` of `build.gradle`, en verwijder de `spring.cloud.stream`-bindings voor de portal case- en taakberichten uit je configuratie.

**Actuator-toegang.**  
Roep je `/actuator/refresh`, `/actuator/restart` of andere actuator-endpoints aan (bijvoorbeeld notify van het Configuration Panel), zet dan `NLPORTAL_SECURITY_ACTUATOR_JWKSETURI` en geef de aanroepende client de actuator-autoriteit (standaard `ROLE_ACTUATOR`). `/actuator/health` werkt zonder wijziging. Zie [Actuator](../../configuratie/beveiliging/actuator.md).

**Backend-proxy in het frontend-image.**  
Stuurt je omgeving `/graphql` of `/api` via het frontend-image naar de backend (`GRAPHQL_URI`/`REST_URI` zonder eigen host), zet dan `BACKEND_PROXY_ENABLED=true` en `BACKEND_PROXY_URL` (alleen schema, host en poort, bijvoorbeeld `http://nl-portal-backend:8080`). Routeert je ingress deze paden al naar de backend, dan hoef je niets te doen.

**Configuration Panel.**  
NL Portal 4.0 breekt een bestaand Configuration Panel 2.x. Werk daarom eerst het Configuration Panel bij naar 3.0.0, met versleuteling uit (`CONFIG_ENCRYPTION_ENABLED=false`, zodat je NL Portal 3.x blijft werken), en upgrade daarna NL Portal met `CONFIGURATION_PANEL_ENCRYPTION_ENABLED=false`. Zet versleuteling pas aan als alle NL Portal-instanties op 4.0 draaien, met dezelfde sleutel in beide: eerst in NL Portal (`CONFIGURATION_PANEL_ENCRYPTION_KEY`), dan in het Configuration Panel. Zie [Configuration Panel versleuteling](../../configuratie/configuration-panel-versleuteling.md) en de [release notes van Configuration Panel 3.0.0](https://github.com/nl-portal/nl-portal-configuration-panel/blob/release/3.x/documentation/release-notes/3.x.x/3.0.0/release-notes.md).

**Documenten API-configuratie.**  
Controleer dat elke documenten-API-configuratie een `rsin` en een `document-type-url` heeft. Ontbreekt er een, dan mislukken uploads naar die documenten-API.

**Keycloak token exchange v1 → v2 (optioneel).**  
Niet verplicht voor 4.x: laat je alles staan, dan blijft je omgeving op `v1` werken. Wil je nu al over, dan beschrijft [Migratie van v1 naar v2](../../configuratie/keycloak-token-exchange-v2.md#migratie-van-v1-naar-v2) het pad zonder downtime, inclusief terugrolstap. Let op: zet `KEYCLOAK_TOKEN_EXCHANGE_VERSION=v2` en maak `KEYCLOAK_TOKEN_EXCHANGE_AUDIENCE` in dezelfde wijziging leeg — een audience die uit de v1-opstelling blijft staan laat elke exchange mislukken.

**Frontend-features naar de backend.**  
Verplaats de voorheen via `window.*` gezette features naar `nl-portal.frontend.*` (of de env-vorm `NLPORTAL_FRONTEND_*` met relaxed binding). Mapping oude `window.*` var → nieuwe backend-property:

| Oude `window.*` var | Nieuwe backend-property |
|---|---|
| `MESSAGE_COUNT_ENABLE` | `toggles.message-count-enabled` |
| `MESSAGE_COUNT_POLLING_INTERVAL` | `properties.message-count-polling-interval` |
| `CASES_PARTIAL_SEARCH` | `toggles.cases-partial-search-enabled` |
| `SHOW_INHABITANT_AMOUNT` | `toggles.my-inhabitant-count-enabled` |
| `OPEN_PRODUCTEN` | `toggles.open-product-enabled` |
| `SHOW_CASE_RESULT_EXPLANATION` | `toggles.cases-result-explanation-enabled` |
| `OVERVIEW_INTRO_ENABLED` | `toggles.overview-intro-enabled` |
| `OVERVIEW_MAINTENANCE_ALERT_ENABLED` | `toggles.overview-maintenance-alert-enabled` |
| `OVERVIEW_MAINTENANCE_ALERT_TITLE_NL/EN` | `properties.overview-maintenance-alert-title-nl/en` |
| `OVERVIEW_MAINTENANCE_ALERT_TEXT_NL/EN` | `properties.overview-maintenance-alert-text-nl/en` |
| `OVERVIEW_CURRENT_CASES_PREVIEW_LENGTH` | `properties.overview-current-cases-preview-length` |
| `THEME_CLASS` | `properties.theme-class` |
| BRP/adres-URL's (`ADDRESS_RESEARCH_URL`, etc.) | `properties.my-address-research-url`, etc. |

Verwijderde variabelen zonder vervanging: `USE_THEME_API` (logo en stijl komen uit `nl-portal.frontend.theme`), `USE_LEGACY_OGONE_PAYMENT`, `OPEN_KLANT_VERSION`, `ACCOUNT_SHOW_NOTIFICATION_SUBSECTION`, `OVERVIEW_SHOW_CURRENT_CASES_PREVIEW`.

**Images bijwerken.**  
De `-app`-infix in de imagenaam vervalt. Werk de image-referenties in je deployment (docker-compose, Helm-values, Kubernetes-manifests) bij:

| Oud | Nieuw |
|---|---|
| `ghcr.io/nl-portal/nl-portal-app-backend:3.x.x` | `ghcr.io/nl-portal/nl-portal-backend:4.0.0` |
| `ghcr.io/nl-portal/nl-portal-app-frontend:3.x.x` | `ghcr.io/nl-portal/nl-portal-frontend:4.0.0` |

Tags zijn beschikbaar per volledige versie (`4.0.0`), minor (`4.0`) en major (`4`).

Gebruik je de [Helm charts](https://github.com/nl-portal/helm-charts), werk dan bij naar `nl-portal-backend` 4.0.0, `nl-portal-frontend` 4.0.0, `nl-portal-configpanel-backend` 4.0.0 en `nl-portal-configpanel-frontend` 4.0.0.

**Den Haag design tokens 1.6.2.**  
Werk `@gemeente-denhaag/design-tokens` bij naar 1.6.2 en hernoem de Den Haag-tokens die je in je eigen thema overschrijft of gebruikt:

| Oud (1.1.0) | Nieuw (1.6.2) |
|---|---|
| `--denhaag-color-<kleur>-1` t/m `-5` (o.a. `green`, `blue`, `grey`, `ocher`) | `--denhaag-color-<kleur>-100`, `-300`, `-500`, `-600`, `-700` |
| `--denhaag-color-white` | `--denhaag-color-neutrals-white` |
| `--denhaag-space-block-*`, `--denhaag-space-inline-*` | `--denhaag-size-*` op gelijke waarde: `xs` → `200` (8px), `sm` → `300`, `md` → `400`, `lg` → `500`, `xl` → `600`, `2xl` → `800`, `3xl` → `1000`, `4xl` → `1200`, `5xl` → `1600` (64px) |
| `--denhaag-typography-scale-base-font-size`, `-lg-`, `-xl-` | `--denhaag-font-size-18`, `-20`, `-24` |
| `--denhaag-border-radius` | `--basis-border-radius-md` |
| `--denhaag-focus-border` | `var(--basis-focus-outline-width) var(--utrecht-focus-outline-style) var(--utrecht-focus-outline-color)` |
| `--denhaag-header-md-height` | `--denhaag-header-lg-height` |

Let op: de nieuwe `--basis-space-*` tokens hebben een andere schaal (`md` is 8px, was 16px). Gebruik ze dus niet als één-op-één vervanging van de oude `--denhaag-space-*` tokens. Zie de [changelog van `@gemeente-denhaag/design-tokens`](https://github.com/nl-design-system/denhaag/blob/main/proprietary/tokens/CHANGELOG.md).

**Broncode / maatwerk.**  
Bouw en draai met Java 21; bouw de frontend met Node 24. Controleer eigen uitbreidingen op Spring Boot 4.2- / Spring Security 7-wijzigingen. Gebruikt je eigen code Apache Tika, json-path of kotlin-logging, controleer die dan op de wijzigingen in Tika 4, json-path 3 en kotlin-logging 8.

**Payment-module verwijderd.**  
Verwijder de dependency op de `payment`-module uit je `pom.xml` of `build.gradle`.

**Betalingen die nog met 3.x zijn gestart (optioneel).**  
Door de nauwkeurigere omrekening naar centen accepteert `payment-direct` een betaling die vóór de update is gestart en erna wordt afgerond niet altijd meer. Zet `nl-portal.config.payment.direct.properties.accept-legacy-amount-rounding` (env `NLPORTAL_CONFIG_PAYMENT_DIRECT_PROPERTIES_ACCEPTLEGACYAMOUNTROUNDING`) tijdelijk op `true` om ook de oude omrekening te accepteren, en zet de instelling daarna weer uit. De instelling verdwijnt in 5.0.

## Bekende problemen

Er zijn geen bekende problemen.
