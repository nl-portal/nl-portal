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

Zie [Migratie-instructies](migrations.md).

## Bekende problemen

Er zijn geen bekende problemen.
