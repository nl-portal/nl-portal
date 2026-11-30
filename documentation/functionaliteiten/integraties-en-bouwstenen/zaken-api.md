# Zaken API

De bouwsteen Zaken API koppelt NL Portal aan een [ZGW Zaken API](https://vng-realisatie.github.io/gemma-zaken/standaard/zaken/),
bijvoorbeeld Open Zaak. Andere modules gebruiken hem om zaken, rollen, statussen, resultaten, zaakdocumenten en
zaakobjecten op te halen. De functionaliteit voor de inwoner staat bij [Zaken](../zaken.md).

## Werking

NL Portal zoekt zaken via `POST /zaken/api/v1/zaken/_zoek` en haalt daarnaast rollen, statussen, substatussen,
resultaten, zaakinformatieobjecten en zaakobjecten op. Er wordt gefilterd op de ingelogde gebruiker:

* inwoner: rol met het BSN van de gebruiker;
* ondernemer: rol met het KvK-nummer (en eventueel het vestigingsnummer) van de gebruiker.

NL Portal authenticeert zich met een JWT-token (HS256) dat per verzoek wordt gemaakt met `client-id` en `secret`, zoals de
ZGW API's voorschrijven. Zie [Connectiviteit](../../configuratie/connectiviteit.md) voor het aanmaken van een applicatie
in Open Zaak.

## Configuratie

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.config.zakenapi.enabled` | `NLPORTAL_CONFIG_ZAKENAPI_ENABLED` | `false` | Zet de bouwsteen aan. |
| `nl-portal.config.zakenapi.properties.url` | `NLPORTAL_CONFIG_ZAKENAPI_PROPERTIES_URL` | | Basis-URL, zonder `/zaken/api/v1`. |
| `nl-portal.config.zakenapi.properties.client-id` | `NLPORTAL_CONFIG_ZAKENAPI_PROPERTIES_CLIENTID` | | Client-id van de applicatie in de Zaken API. |
| `nl-portal.config.zakenapi.properties.secret` | `NLPORTAL_CONFIG_ZAKENAPI_PROPERTIES_SECRET` | | Secret van de applicatie, minimaal 32 tekens. |
| `nl-portal.config.zakenapi.properties.zaak-types-ids-excluded` | `NLPORTAL_CONFIG_ZAKENAPI_PROPERTIES_ZAAKTYPESIDSEXCLUDED` | leeg | UUID's van zaaktypen die nooit worden getoond. Kommagescheiden als env-variabele. |
| `nl-portal.config.zakenapi.properties.use-nnp-kvk-query-identificators` | `NLPORTAL_CONFIG_ZAKENAPI_PROPERTIES_USENNPKVKQUERYIDENTIFICATORS` | `false` | Zoek zaken van ondernemers op `nietNatuurlijkPersoon.kvkNummer` in plaats van `annIdentificatie`. |

De bouwsteen laadt alleen als ook de [Catalogi API](catalogi-api.md) en de [Objecten API](objecten-api.md) aan staan.
Welke documenten bij een zaak worden getoond, stel je in bij de [Documenten API](documenten-api.md).

```yaml
nl-portal:
    config:
        zakenapi:
            enabled: true
            properties:
                url: https://openzaak.example.com
                client-id: nl-portal
                secret: <secret>
```

```shell
NLPORTAL_CONFIG_ZAKENAPI_ENABLED=true
NLPORTAL_CONFIG_ZAKENAPI_PROPERTIES_URL=https://openzaak.example.com
NLPORTAL_CONFIG_ZAKENAPI_PROPERTIES_CLIENTID=nl-portal
NLPORTAL_CONFIG_ZAKENAPI_PROPERTIES_SECRET=<secret>
```

In te stellen via het [Configuration Panel](../../configuratie/configuration-panel.md), op de pagina **Zaken API**.

## Voor broncode-ontwikkelaars en maatwerkimplementaties

**Module:** `zgw:zaken-api`, een servicelaag zonder eigen GraphQL of REST. Afhankelijk van `core`,
`zgw:catalogi-api`, `zgw:common-ground-authentication`, `zgw:documenten-api`, `zgw:idtoken-authentication` en
`zgw:objectenapi`. GraphQL en REST voor zaken staan in `zgw:zaken`, zie [Zaken](../zaken.md).

**Uitbreidingspunt** (`@ConditionalOnMissingBean`): `ZakenApiService`.
