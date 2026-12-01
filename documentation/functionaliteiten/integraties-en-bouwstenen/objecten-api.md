# Objecten API

De bouwsteen Objecten API koppelt NL Portal aan een
[Objecten API](https://objects-and-objecttypes-api.readthedocs.io/), bijvoorbeeld Open Object. Taken, berichten,
formulierdefinities, extra zaakdetails en (in de oudere module Product) producten worden als objecten opgeslagen.

## Werking

De Objecten API is de datalaag voor de informatiearme uitwisseling tussen NL Portal en de omliggende systemen (zie
[Patronen](../../over-nl-portal/architectuur/patronen/README.md)). Een zaakafhandelcomponent zet bijvoorbeeld een taak
als object klaar; NL Portal toont de taak en werkt het object bij als de gebruiker de taak afrondt.

Welke objecten bij welke functionaliteit horen, stel je per functionaliteit in met de URL van het objecttype:

| Functionaliteit | Property met het objecttype |
|---|---|
| [Taken](../taken.md) | `nl-portal.config.taak.properties.object-type-url` |
| [Berichten](../berichten.md) | `nl-portal.config.berichten.properties.bericht-object-type-url` |
| [Formulieren](../formulieren.md) | `nl-portal.config.form.properties.form-definition-object-type-url` |
| [Producten](../producten.md) (prefill, oudere module Product) | `nl-portal.config.openproduct.properties.prefill.type-url`, `nl-portal.config.prefill.properties.type-url`, `nl-portal.config.product.properties.*` |

NL Portal stuurt het token mee als `Authorization: Token <token>`. NL Portal haalt alleen objecten op van de
geconfigureerde host.

## Configuratie

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.config.objectenapi.enabled` | `NLPORTAL_CONFIG_OBJECTENAPI_ENABLED` | `false` | Zet de bouwsteen aan. |
| `nl-portal.config.objectenapi.properties.url` | `NLPORTAL_CONFIG_OBJECTENAPI_PROPERTIES_URL` | | Basis-URL, zonder `/api/v2`. |
| `nl-portal.config.objectenapi.properties.token` | `NLPORTAL_CONFIG_OBJECTENAPI_PROPERTIES_TOKEN` | | Token van NL Portal in de Objecten API. |

```shell
NLPORTAL_CONFIG_OBJECTENAPI_ENABLED=true
NLPORTAL_CONFIG_OBJECTENAPI_PROPERTIES_URL=https://objecten.example.com
NLPORTAL_CONFIG_OBJECTENAPI_PROPERTIES_TOKEN=<token>
```

In te stellen via het [Configuration Panel](../../configuratie/configuration-panel.md), op de pagina **Objecten API**.

## Voor broncode-ontwikkelaars en maatwerkimplementaties

**Module:** `zgw:objectenapi`, een servicelaag zonder GraphQL of REST, afhankelijk van `core`. Wordt gebruikt door
`form`, `zgw:berichten`, `zgw:taak`, `zgw:zaken`, `zgw:zaken-api` en `product`.

**Uitbreidingspunten** (`@ConditionalOnMissingBean`): `ObjectsApiClient` en `ObjectenApiService`.
