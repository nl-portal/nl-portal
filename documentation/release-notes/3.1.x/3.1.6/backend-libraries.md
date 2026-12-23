# NL-Portal Backend Libraries 3.1.6

Deze release bevat een beveiligingsoplossing voor de machtigingsdienst in de
`common-ground-authentication`-module.

## Nieuwe Functionaliteit

* Property `nl-portal.authentication.machtingsdienst.allow-unknown-diensten` (env-variabele
  `NLPORTAL_AUTHENTICATION_MACHTINGSDIENST_ALLOWUNKNOWNDIENSTEN`, standaard `false`). Bij `true` geldt
  geen beperking voor een ondernemer van wie geen enkele dienst uit het token in de configuratie
  staat, zoals vóór 3.1.6. Geldt niet als `resource-url` niet kan worden geladen.
* `AuthenticationMachtigingsDienstService.filterAllowedZaakTypes` beperkt een lijst zaaktypen tot de
  zaaktypen die de machtiging toestaat.

## Bugfixes

* **Machtigingsdienst beperkt ook bij een ontbrekende of onbekende dienst.** Een ondernemer met een
  machtiging (`urn:etoegang:core:ServiceUUID`) zag alle zaken en taken van de eigen KVK als
  `resource-url` niet kon worden geladen, of als geen van de diensten uit het token in de configuratie
  stond. In beide gevallen ziet de ondernemer nu geen zaken en taken. De log bevat bij een laadfout
  `Could not load json from` en per geweigerde aanvraag `Denied mandate`. Zie
  [GHSA-383m-684w-464x](https://github.com/nl-portal/nl-portal/security/advisories/GHSA-383m-684w-464x).
* Zaken van een product of thema waren voor een ondernemer met een machtiging niet beperkt tot de
  zaaktypen van de machtiging zodra één zaaktype van het product of thema was toegestaan. Nu worden
  alleen zaaktypen opgevraagd die zowel bij het product of thema horen als door de machtiging zijn
  toegestaan.

## Breaking changes

* **`AuthenticationMachtigingsDienstService.zaakTypes` en `taakTypes` kunnen een lege lijst
  teruggeven.** Een lege lijst betekent geen toegang, `null` blijft geen beperking.
  `isAllowedZaakType`, `isAllowedZaakTypes` en `isAllowedTaakType` geven voor een lege lijst `false`.
  Eigen code die deze methodes gebruikt, moet de lege lijst afhandelen.
* **Een ondernemer met een onbekende dienst ziet geen zaken en taken meer** als `resource-url` is
  ingesteld. Zie de migratie in [NL-Portal App 3.1.6](app.md#migratie).

## Deprecations

* Ogone e-Commerce wordt niet meer ondersteund. Alle Ogone-code wordt verwijderd in 4.0.0. Gebruik
  de `payment-direct`-module. Zie de release notes van
  [NL-Portal Backend Libraries 3.1.3](../3.1.3/backend-libraries.md#deprecations).
* De legacy token exchange (v1) blijft in 3.x de standaard, maar is door Keycloak als verouderd
  gemarkeerd en wordt in een toekomstige Keycloak versie verwijderd. Keycloak voegt geen
  ondersteuning voor token exchange permissions toe aan Fine-Grained Admin Permissions v2, dus v1
  blijft FGAP v1 vereisen.

## Bekende problemen

* Open source ondersteuning voor Spring Boot 3 (Spring Framework 6.2) is beëindigd. Een aantal
  kwetsbaarheden is alleen opgelost in commerciële versies en blijft daarom in 3.x aanwezig. Zie de
  release notes van [NL-Portal Backend Libraries 3.1.2](../3.1.2/backend-libraries.md).
* De `messaging`-module publiceert bij het aanmaken van een case een `CreateExternalCaseMessage`
  met de ruwe `submission`. Zie de release notes van
  [NL-Portal Backend Libraries 3.1.2](../3.1.2/backend-libraries.md).
