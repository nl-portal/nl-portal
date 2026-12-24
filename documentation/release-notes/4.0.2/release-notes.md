# NL-Portal 4.0.2

## Nieuwe Functionaliteit

* **Machtigingsdienst: `allow-unknown-diensten`.**  
  Nieuwe property `nl-portal.authentication.machtingsdienst.allow-unknown-diensten` (env-variabele `NLPORTAL_AUTHENTICATION_MACHTINGSDIENST_ALLOWUNKNOWNDIENSTEN`, standaard `false`). Bij `true` geldt geen beperking voor een ondernemer van wie geen enkele dienst uit het token in de configuratie staat, zoals vóór 4.0.2. Geldt niet als `resource-url` niet kan worden geladen. Zie [Machtigingsdienst](../../functionaliteiten/integraties-en-bouwstenen/machtigingsdienst.md).

## Bugfixes

* **Machtigingsdienst beperkt ook bij een ontbrekende of onbekende dienst.**  
  Een ondernemer met een machtiging (`urn:etoegang:core:ServiceUUID`) zag alle zaken en taken van de eigen KVK als `resource-url` niet kon worden geladen, of als geen van de diensten uit het token in de configuratie stond. In beide gevallen ziet de ondernemer nu geen zaken en taken. De log bevat bij een laadfout `Could not load json from` en per geweigerde aanvraag `Denied mandate`. Zie [GHSA-383m-684w-464x](https://github.com/nl-portal/nl-portal/security/advisories/GHSA-383m-684w-464x).
* **Zaken van een product of thema beperkt tot de zaaktypen van de machtiging.**  
  Voor een ondernemer met een machtiging werden alle zaaktypen van een product of thema opgevraagd zodra één ervan was toegestaan. Nu worden alleen zaaktypen opgevraagd die zowel bij het product of thema horen als door de machtiging zijn toegestaan.

## Breaking changes

* **Een ondernemer met een onbekende dienst ziet geen zaken en taken meer.**  
  Als `resource-url` is ingesteld en geen enkele dienst uit het token in het JSON-bestand staat, gold voorheen geen beperking. Zie [Migratie-instructies](#migratie-instructies).

**Alleen voor broncode-ontwikkelaars en maatwerkimplementaties:**

* **`AuthenticationMachtigingsDienstService.zaakTypes` en `taakTypes` kunnen een lege lijst teruggeven.**  
  Een lege lijst betekent geen toegang, `null` blijft geen beperking. `isAllowedZaakType`, `isAllowedZaakTypes` en `isAllowedTaakType` geven voor een lege lijst `false`. Eigen code die deze methodes gebruikt, moet de lege lijst afhandelen.
* **`ZakenApiService.getZaken` neemt de doorsnede van `zaakTypeUUIDs` en de machtiging.**  
  Voorheen werden de zaaktypen van de machtiging toegevoegd aan `zaakTypeUUIDs`. Nieuw: `AuthenticationMachtigingsDienstService.filterAllowedZaakTypes`.

## Deprecations

Er zijn geen nieuwe deprecations.

## Migratie-instructies

Alleen nodig als `resource-url` is ingesteld en ondernemers met een dienst die niet in het JSON-bestand staat alles moeten kunnen zien:

* neem die dienst op in het JSON-bestand, of
* stel `all-machtiging-uuid` in op die dienst, of
* stel `allow-unknown-diensten` in op `true` om het oude gedrag te behouden.

Controleer na de upgrade de log op `Could not load json from`: dan kon het JSON-bestand niet worden geladen en ziet geen enkele ondernemer met een machtiging zaken of taken.

## Bekende problemen

Er zijn geen bekende problemen.
