# NL-Portal App 3.1.5

Deze release bevat NL-Portal Backend Libraries 3.1.5 en NL-Portal Frontend Libraries 3.1.5.

## Nieuwe Functionaliteit

Er is geen nieuwe functionaliteit.

## Bugfixes

* `submitTaakV2` rondt alleen nog formuliertaken af. Betaal- en URL-taken konden door de gebruiker
  worden afgerond zonder betaling of zonder de externe pagina te bezoeken. Zie de release notes van
  [NL-Portal Backend Libraries 3.1.5](backend-libraries.md#bugfixes) en
  [GHSA-fw6g-r8m2-gf2g](https://github.com/nl-portal/nl-portal/security/advisories/GHSA-fw6g-r8m2-gf2g).

## Breaking changes

Er zijn geen breaking changes voor de app. Voor eigen code op basis van de backend libraries, zie
[NL-Portal Backend Libraries 3.1.5](backend-libraries.md#breaking-changes).

## Migratie

Er is geen migratie nodig.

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
