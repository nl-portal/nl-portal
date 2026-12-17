# NL-Portal Backend Libraries 3.1.5

Deze release bevat een beveiligingsoplossing voor de `taak`-module.

## Nieuwe Functionaliteit

Er is geen nieuwe functionaliteit.

## Bugfixes

* `submitTaakV2` rondde elke open taak van de ingelogde gebruiker af, ongeacht de soort. Een
  betaaltaak (`ogonebetaling`) kon zo zonder betaling worden afgerond en een URL-taak (`url`) zonder
  de externe pagina te bezoeken. `submitTaakV2` rondt nu alleen formuliertaken (`portaalformulier`)
  af en geeft voor andere soorten een foutmelding. Betaaltaken worden afgerond door de webhook van
  de betaalprovider, URL-taken door de backoffice. Zie
  [GHSA-fw6g-r8m2-gf2g](https://github.com/nl-portal/nl-portal/security/advisories/GHSA-fw6g-r8m2-gf2g).

## Breaking changes

* **`TaakService.submitTaakV2` rondt alleen formuliertaken af.** Eigen code die URL- of betaaltaken
  via deze methode afrondt, krijgt nu een `400 Bad Request`. De standaard frontend roept
  `submitTaakV2` alleen aan voor formuliertaken en hoeft niet te worden aangepast.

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
