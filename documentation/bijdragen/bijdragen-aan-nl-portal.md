# Bijdragen aan NL Portal

Dankjewel voor je interesse in de ontwikkeling van NL Portal. Alle code staat in de monorepo
[nl-portal/nl-portal](https://github.com/nl-portal/nl-portal): backend, frontend, de docker-compose omgeving en deze
documentatie. Backend en frontend hebben één gedeeld versienummer.

De volledige afspraken (branchmodel, commitberichten, copyright-headers, bouwen en testen) staan in
[CONTRIBUTING.md](https://github.com/nl-portal/nl-portal/blob/main/CONTRIBUTING.md). Deze pagina vat de werkwijze samen.

## Feature of bugfix toevoegen

1. Maak een issue aan in [nl-portal-issues](https://github.com/nl-portal/nl-portal-issues), de centrale issue tracker
   voor alle NL Portal repositories. Zo stemmen we features en bugfixes op elkaar af en voorkomen we dubbel werk. Voor
   een grotere feature is dat een RFC; laat een maintainer meekijken voordat je begint met bouwen.
2. Werk in een fork, of in een branch in de repository als je schrijfrechten hebt. Branches heten `feature/*`,
   `bugfix/*`, `hotfix/*`, `story/*` of `chore/*`.
3. Implementeer de feature of bugfix, met tests.
4. Schrijf de documentatie en, waar nodig, de release notes. Zie [Documentatie schrijven](documentatie-schrijven.md).
5. Maak een pull request naar `main` en vul het pull request template in. De titel is een geldige
   [Conventional Commit](https://www.conventionalcommits.org/), want die wordt de squash-merge commit. Koppel het issue
   in de regel `Closes #`.
6. Een maintainer reviewt de pull request en merget deze na akkoord.

We streven naar een maandelijkse release. Heb je een fix of feature sneller nodig, laat het ons weten.

## Bouwen en testen

* Backend: `./gradlew build` vanuit `backend/`. Docker moet draaien voor de integratietests.
* Frontend: `pnpm install`, daarna `pnpm -r build`, `pnpm test`, `pnpm lint` en `pnpm prettier` vanuit `frontend/`.

Zie [Ontwikkelomgeving](../configuratie/ontwikkelomgeving.md) voor het lokaal draaien van NL Portal.

## Beveiligingsproblemen

Meld beveiligingsproblemen niet in een publiek issue. Zie de
[Security Policy](https://github.com/nl-portal/nl-portal/blob/main/SECURITY.md).
