# Ontwikkelomgeving

Deze pagina is voor ontwikkelaars die NL Portal vanuit de broncode bouwen of uitbreiden. Wil je alleen de
gepubliceerde images bekijken, zie [Opzetten NL Portal](opzetten-nl-portal.md).

De docker-compose omgeving staat in `docker-compose/` in de monorepo. Alle details, ook over demodata en bekende
problemen, staan in [`docker-compose/README.md`](https://github.com/nl-portal/nl-portal/blob/main/docker-compose/README.md).

## Wat heb je nodig

* Docker Desktop (op Linux met Docker Engine: ook de Buildx-plugin voor `RUN_MODE=local`).
* Voor het draaien vanuit de broncode: Java 21, Node 24 en pnpm 11.

## Profielen en `RUN_MODE`

De compose-omgeving bestaat uit profielen. Een service zonder profiel start altijd.

| Service | Poort | Profiel |
|---|---|---|
| NL Portal database (PostgreSQL) | 5432 | altijd |
| Keycloak | 8082 | altijd |
| ClamAV | 3310 | altijd |
| Open Zaak | 8001 | `zgw`, `openzaak` |
| Open Object (Objecten API en Objecttypen API) | 8010 | `zgw`, `objecten` |
| Open Notificaties | 8012 | `zgw`, `objecten` |
| OpenKlant 2 | 8014 | `zgw`, `openklant` |
| OpenProduct | 8015 | `zgw`, `openproduct` |
| Haal Centraal BRP | 5010 | `haalcentraal` |
| Haal Centraal Bewoning | 5011 | `haalcentraal` |

Hoe NL Portal zelf draait, kies je met de variabele `RUN_MODE`:

| `RUN_MODE` | Wat draait er | Backend | Frontend |
|---|---|---|---|
| `sources` (standaard) | Alleen de ondersteunende services. Je start backend en frontend zelf. | - | - |
| `local` | Images gebouwd uit je checkout. | 8080 | 3000 |
| `remote` | De gepubliceerde images van de huidige minor. | 8080 | 3000 |

`local` en `remote` gebruiken dezelfde poorten en kunnen niet tegelijk draaien.

## Images bouwen uit je checkout (`local`)

Hiermee draai je je wijzigingen zoals ze verscheept worden. Dit werkt op elke branch:

```shell
cd docker-compose
RUN_MODE=local docker compose --profile zgw --profile haalcentraal up -d --build
```

De containers worden geconfigureerd met `docker-compose/imports/backend.env` en `docker-compose/imports/frontend.env`.

## Vanuit de broncode (`sources`)

Voor actieve ontwikkeling start je alleen de ondersteunende services en draai je backend en frontend zelf, met snelle
reload:

```shell
cd docker-compose
docker compose --profile zgw up -d
```

Er zijn twee app-varianten:

| Variant | Backend | Frontend | Gebruik |
|---|---|---|---|
| Ontwikkel-app | `./gradlew :app-dev:bootRun` vanuit `backend/` | `pnpm install && pnpm dev` vanuit `frontend/` | Alle modules aan, GraphQL-introspectie aan, demodata voor producten en thema's. Wordt nooit gepubliceerd. |
| Verscheepte app | `./gradlew :app:bootRun` vanuit `backend/` | `pnpm app:dev` vanuit `frontend/` | Gelijk aan de gepubliceerde images. |

De verscheepte app leest zijn configuratie uit `backend/app/.env.properties`. Maak dit bestand aan vanuit het template:

```shell
cd backend/app
cp .env.properties.example .env.properties
```

De GraphQL-endpoint is `http://localhost:8080/graphql`, de frontend `http://localhost:3000`. `pnpm dev` bouwt de
`@nl-portal/*` libraries in watch-modus; een wijziging in een library wordt direct opgepakt.

## Testgebruikers

| Gebruikersnaam | Wachtwoord | Identificatie (BSN/KVK) |
|---|---|---|
| burger | burger | 999993847 |
| bedrijf | bedrijf | 14127293 |

## Samen met het Configuration Panel

Start eerst de docker-compose omgeving van het Configuration Panel. Haal daarna in `docker-compose/imports/backend.env`
het commentaar weg bij de regels onder **Configuration Panel**, en start NL Portal met `NETWORK=configuration-panel`:

```shell
NETWORK=configuration-panel RUN_MODE=local docker compose --profile zgw --profile haalcentraal up -d --build
```

Zie [Configuration Panel](configuration-panel.md) voor de stappen en de combinaties van `RUN_MODE` die werken.

## Bouwen en testen

* Backend: `./gradlew build` vanuit `backend/`. Docker moet draaien voor de integratietests.
* Frontend: `pnpm -r build`, `pnpm test`, `pnpm lint` en `pnpm typecheck` vanuit `frontend/`.
