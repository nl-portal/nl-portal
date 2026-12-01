# Besluiten API

De bouwsteen Besluiten API koppelt NL Portal aan een
[ZGW Besluiten API](https://vng-realisatie.github.io/gemma-zaken/standaard/besluiten/), bijvoorbeeld Open Zaak. Een
inwoner of ondernemer ziet bij een zaak de besluiten die daarover zijn genomen, met de bijbehorende documenten.

## Werking

Op de detailpagina van een zaak toont NL Portal de besluiten bij die zaak, met het besluittype uit de
[Catalogi API](catalogi-api.md), de audittrail en de documenten. Documenten bij een besluit worden gefilterd en
gedownload zoals zaakdocumenten, zie [Documenten API](documenten-api.md).

NL Portal authenticeert zich met een JWT-token (HS256) op basis van `client-id` en `secret`.

## Configuratie

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.config.besluitenapi.enabled` | `NLPORTAL_CONFIG_BESLUITENAPI_ENABLED` | `false` | Zet de bouwsteen aan. |
| `nl-portal.config.besluitenapi.properties.url` | `NLPORTAL_CONFIG_BESLUITENAPI_PROPERTIES_URL` | | Basis-URL, zonder `/besluiten/api/v1`. |
| `nl-portal.config.besluitenapi.properties.client-id` | `NLPORTAL_CONFIG_BESLUITENAPI_PROPERTIES_CLIENTID` | | Client-id van de applicatie. |
| `nl-portal.config.besluitenapi.properties.secret` | `NLPORTAL_CONFIG_BESLUITENAPI_PROPERTIES_SECRET` | | Secret van de applicatie, minimaal 32 tekens. |

De bouwsteen laadt alleen als ook de [Zaken API](zaken-api.md) en de [Documenten API](documenten-api.md) aan staan.

```shell
NLPORTAL_CONFIG_BESLUITENAPI_ENABLED=true
NLPORTAL_CONFIG_BESLUITENAPI_PROPERTIES_URL=https://openzaak.example.com
NLPORTAL_CONFIG_BESLUITENAPI_PROPERTIES_CLIENTID=nl-portal
NLPORTAL_CONFIG_BESLUITENAPI_PROPERTIES_SECRET=<secret>
```

In te stellen via het [Configuration Panel](../../configuratie/configuration-panel.md), op de pagina **Besluiten API**.

## Voor broncode-ontwikkelaars en maatwerkimplementaties

**Module:** `zgw:besluiten`, afhankelijk van `graphql`, `zgw:idtoken-authentication`, `zgw:catalogi-api`,
`zgw:documenten-api` en `zgw:zaken-api`.

**GraphQL:** geen eigen queries. Besluiten zijn bereikbaar via het veld `Zaak.besluiten`. Op `Besluit` worden
`audittrails`, `documenten` en `besluittype` apart opgehaald.

**REST:** `GET /api/besluiten/{besluitId}/document/{documentId}/content` downloadt een document bij een besluit. Vereist
een ingelogde gebruiker met toegang tot de zaak van het besluit.

**Uitbreidingspunten** (`@ConditionalOnMissingBean`): `BesluitenApiClient`, `BesluitenService`, `BesluitenQuery`,
`BesluitDocumentResource` en `BesluitDocumentResourceHttpSecurityConfigurer`.
