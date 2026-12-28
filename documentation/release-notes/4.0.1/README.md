# NL-Portal 4.0.1

## Nieuwe Functionaliteit

Er is geen nieuwe functionaliteit.

## Bugfixes

* **`submitTaakV2` rondt alleen formuliertaken af.**  
  `submitTaakV2` rondde elke open taak van de ingelogde gebruiker af, ongeacht de soort. Een betaaltaak (`ogonebetaling`) kon zo zonder betaling worden afgerond en een URL-taak (`url`) zonder de externe pagina te bezoeken. `submitTaakV2` rondt nu alleen formuliertaken (`portaalformulier`) af en geeft voor andere soorten een foutmelding. Betaaltaken worden afgerond door de webhook van de betaalprovider, URL-taken door de backoffice. Zie [GHSA-fw6g-r8m2-gf2g](https://github.com/nl-portal/nl-portal/security/advisories/GHSA-fw6g-r8m2-gf2g).

## Breaking changes

**Alleen voor broncode-ontwikkelaars en maatwerkimplementaties:**

* **`TaakService.submitTaakV2` rondt alleen formuliertaken af.**  
  Eigen code die URL- of betaaltaken via deze methode afrondt, ook met `correctedBy`, krijgt nu een `400 Bad Request`. De standaard frontend roept `submitTaakV2` alleen aan voor formuliertaken en hoeft niet te worden aangepast.

## Deprecations

Er zijn geen nieuwe deprecations.

## Migratie-instructies

Er is geen migratie nodig.

## Bekende problemen

Er zijn geen bekende problemen.
