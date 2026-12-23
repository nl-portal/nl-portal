# NL-Portal Frontend Libraries 3.1.6

Deze release bevat beveiligingsoplossingen voor de nginx-configuratie van de frontend image.

## Nieuwe Functionaliteit

Er is geen nieuwe functionaliteit.

## Bugfixes

* **De frontend image weigert weergave in een frame.** Het portaal kon op een andere website in een
  `<iframe>` worden geladen (clickjacking). Alle antwoorden, ook `config.js` en foutpagina's, bevatten
  nu `X-Frame-Options: DENY` en `frame-ancestors 'none'` in de `Content-Security-Policy`. Zie
  [GHSA-whmm-mpfr-hj9g](https://github.com/nl-portal/nl-portal/security/advisories/GHSA-whmm-mpfr-hj9g).
* **`connect-src` staat `http://localhost:*` niet meer toe.** De frontend mag alleen nog verbinden met
  de eigen origin, `OIDC_URL`, `GRAPHQL_URI` en `REST_URI`. De ongeldige
  `Access-Control-Allow-Origin`-headers zijn verwijderd. Zie
  [GHSA-8xfp-rv2g-94vp](https://github.com/nl-portal/nl-portal/security/advisories/GHSA-8xfp-rv2g-94vp).

## Breaking changes

* Het portaal kan niet meer in een `<iframe>` worden geladen.
* De frontend kan geen verbinding meer maken met een `localhost`-adres dat niet in `OIDC_URL`,
  `GRAPHQL_URI` of `REST_URI` staat.

## Deprecations

* Ogone e-Commerce wordt niet meer ondersteund. Alle Ogone-code wordt verwijderd in 4.0.0, samen
  met de `payment`-module van de backend. Gebruik direct betalen (`payment-direct`). Zie de release
  notes van [NL-Portal Frontend Libraries 3.1.3](../3.1.3/frontend-libraries.md#deprecations).
* De hook `useUpdateProductVerbruiksObjectMutation` en de bijbehorende typen uit
  `@nl-portal/nl-portal-api` worden verwijderd in 4.0.0, samen met de onderliggende GraphQL-mutatie.
  Implementaties die verbruiksobjecten moeten kunnen wijzigen, dienen over te stappen op de
  `openproduct`-module van de backend. Zie de release notes van NL-Portal Frontend Libraries 3.0.5.

## Bekende problemen

* `@formio/js` gebruikt Quill 2.0.3, waarvoor een kwetsbaarheid met lage ernst bekend is
  (GHSA-v3m3-f69x-jf25). Er is nog geen versie van Quill met een oplossing.
