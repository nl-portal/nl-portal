# NL-Portal App 3.1.6

Deze release bevat NL-Portal Backend Libraries 3.1.6 en NL-Portal Frontend Libraries 3.1.6.

## Nieuwe Functionaliteit

* Env-variabele `NLPORTAL_AUTHENTICATION_MACHTINGSDIENST_ALLOWUNKNOWNDIENSTEN` (standaard `false`).
  Zie [Migratie](#migratie).

## Bugfixes

* Een ondernemer met een machtiging zag alle zaken en taken van de eigen KVK als de
  machtigingsdiensten niet konden worden geladen, of als de dienst uit het token niet in de
  configuratie stond. Die ondernemer ziet nu geen zaken en taken. Zie de release notes van
  [NL-Portal Backend Libraries 3.1.6](backend-libraries.md#bugfixes) en
  [GHSA-383m-684w-464x](https://github.com/nl-portal/nl-portal/security/advisories/GHSA-383m-684w-464x).
* Zaken van een product of thema zijn voor een ondernemer met een machtiging beperkt tot de
  zaaktypen van de machtiging.
* De frontend image weigert weergave in een frame. Zie de release notes van
  [NL-Portal Frontend Libraries 3.1.6](frontend-libraries.md#bugfixes) en
  [GHSA-whmm-mpfr-hj9g](https://github.com/nl-portal/nl-portal/security/advisories/GHSA-whmm-mpfr-hj9g).
* `connect-src` van de frontend image staat `http://localhost:*` niet meer toe en de ongeldige
  `Access-Control-Allow-Origin`-headers zijn verwijderd. Zie de release notes van
  [NL-Portal Frontend Libraries 3.1.6](frontend-libraries.md#bugfixes) en
  [GHSA-8xfp-rv2g-94vp](https://github.com/nl-portal/nl-portal/security/advisories/GHSA-8xfp-rv2g-94vp).

## Breaking changes

* Als `NLPORTAL_AUTHENTICATION_MACHTINGSDIENST_RESOURCEURL` is ingesteld, ziet een ondernemer van
  wie geen enkele dienst uit het token in het JSON-bestand staat geen zaken en taken meer. Voorheen
  gold voor die ondernemer geen beperking. Zie [Migratie](#migratie).
* Voor eigen code op basis van de backend libraries, zie
  [NL-Portal Backend Libraries 3.1.6](backend-libraries.md#breaking-changes).
* Het portaal kan niet meer in een `<iframe>` worden geladen. Zie [Migratie](#migratie).

## Migratie

### Frontend

* Controleer dat `OIDC_URL`, `GRAPHQL_URI` en `REST_URI` alle adressen bevatten waarmee de frontend
  verbindt. `http://localhost:*` wordt niet meer standaard toegestaan.
* Een installatie die het portaal bewust in een frame laadt, kan dat niet meer.

### Machtigingsdienst

Alleen nodig als `NLPORTAL_AUTHENTICATION_MACHTINGSDIENST_RESOURCEURL` is ingesteld en ondernemers
met een dienst die niet in het JSON-bestand staat alles moeten kunnen zien:

* neem die dienst op in het JSON-bestand, of
* stel `NLPORTAL_AUTHENTICATION_MACHTINGSDIENST_ALLMACHTIGINGUUID` in op die dienst, of
* stel `NLPORTAL_AUTHENTICATION_MACHTINGSDIENST_ALLOWUNKNOWNDIENSTEN=true` in om het oude gedrag te
  behouden.

Controleer na de upgrade de log op `Could not load json from`: dan kon het JSON-bestand niet worden
geladen en ziet geen enkele ondernemer met een machtiging zaken of taken.

## Deprecations

* Ogone e-Commerce wordt niet meer ondersteund. Alle Ogone-code wordt verwijderd in 4.0.0: de
  `payment`-module van de backend, de configuratie onder `nl-portal.config.payment.ogone` en
  `USE_LEGACY_OGONE_PAYMENT`, en de Ogone-hooks van de frontend. Gebruik direct betalen
  (`payment-direct`). Zie de release notes van
  [NL-Portal Backend Libraries 3.1.3](../3.1.3/backend-libraries.md) en
  [NL-Portal Frontend Libraries 3.1.3](../3.1.3/frontend-libraries.md).
* De legacy token exchange (v1) blijft in 3.x de standaard, maar is door Keycloak als verouderd
  gemarkeerd en wordt in een toekomstige Keycloak versie verwijderd. Keycloak voegt geen
  ondersteuning voor token exchange permissions toe aan Fine-Grained Admin Permissions v2, dus v1
  blijft FGAP v1 vereisen.

## Bekende problemen

* Open source ondersteuning voor Spring Boot 3 is beëindigd. Een aantal kwetsbaarheden in Spring
  Framework, Spring Cloud en Spring Data blijft daarom in 3.x aanwezig. Zie de release notes van
  [NL-Portal Backend Libraries 3.1.2](../3.1.2/backend-libraries.md).
* De `messaging`-module publiceert bij het aanmaken van een case een `CreateExternalCaseMessage`
  met de ruwe `submission`. Zie de release notes van
  [NL-Portal Backend Libraries 3.1.2](../3.1.2/backend-libraries.md).
