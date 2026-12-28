# Migratie-instructies NL-Portal 4.0.0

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
