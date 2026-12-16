# Berichten

Met Berichten ontvangt een inwoner of ondernemer berichten van de organisatie in NL Portal, eventueel met bijlagen. Een
bericht wordt als object in de [Objecten API](integraties-en-bouwstenen/objecten-api.md) of in [Open VTB](integraties-en-bouwstenen/vtb-api.md) klaargezet door een component
naar keuze, bijvoorbeeld een zaakafhandelcomponent.

## Werking

**Berichtenoverzicht** (`/berichten`): de berichten van de gebruiker, nieuwste eerst, met zoeken op onderwerp. Een
bericht verschijnt vanaf de `publicatiedatum`.

**Bericht** (`/berichten/bericht/<id>`): de tekst van het bericht en de bijlagen, die de gebruiker kan downloaden. Bij
het openen markeert NL Portal het bericht als geopend (`geopend` = `true`). Bijlagen zijn pas te downloaden als het
bericht is geopend.

Optioneel toont het menu het aantal ongelezen berichten. De frontend vraagt dit aantal periodiek op.

Het object van een bericht heeft deze velden:

| Veld | Beschrijving |
|---|---|
| `onderwerp` | Onderwerp van het bericht. |
| `berichtTekst` | Tekst van het bericht. |
| `publicatiedatum` | Datum vanaf wanneer het bericht zichtbaar is. |
| `identificatie` | `{type, value}`: `bsn` of `kvk` en het nummer van de ontvanger. |
| `berichtType` | `notificatie`, `betaalverzoek`, `uitnodiging` of `verzoek`. |
| `handelingsperspectief` | `betalen`, `informatie verstrekken` of `informatie ontvangen`. |
| `einddatumHandelingstermijn` | Datum waarvoor de ontvanger moet handelen. |
| `bijlages` | URL's van documenten in de [Documenten API](integraties-en-bouwstenen/documenten-api.md). |
| `geopend` | Of de ontvanger het bericht heeft geopend. Wordt door NL Portal gezet. |
| `referentie` | Optionele verwijzing, bijvoorbeeld naar een zaak. |

Berichten gaan verplaatst worden naar Open VTB

| Veld | Beschrijving |
|---|---|
| `onderwerp` | Onderwerp van het bericht. |
| `berichtTekst` | Tekst van het bericht. |
| `publicatiedatum` | Datum vanaf wanneer het bericht zichtbaar is. |
| `identificatie` | `{type, value}`: `bsn` of `kvk` en het nummer van de ontvanger. |
| `berichtType` | link naar berichtType met properties handelingsPerspectief, mijnOverheidBerichtenbox, verantwoordelijkeOrganisatie. |
| `einddatumHandelingsTermijn` | Datum waarvoor de ontvanger moet handelen. |
| `bijlagen` | URL's van documenten in de [Documenten API](integraties-en-bouwstenen/documenten-api.md). |
| `geopend` | Of de ontvanger het bericht heeft geopend. Wordt door NL Portal gezet. |
| `geopendOp` | Datum dat het bericht is geopend. Wordt door NL Portal gezet. |
| `referentie` | Optionele verwijzing, bijvoorbeeld naar een zaak. |

## Configuratie

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.config.berichten.enabled` | `NLPORTAL_CONFIG_BERICHTEN_ENABLED` | `false` | Zet berichten aan. Vereist de [Objecten API](integraties-en-bouwstenen/objecten-api.md) en de [Documenten API](integraties-en-bouwstenen/documenten-api.md). |
| `nl-portal.config.berichten.properties.bericht-object-type-url` | `NLPORTAL_CONFIG_BERICHTEN_PROPERTIES_BERICHTOBJECTTYPEURL` | | URL van het objecttype voor berichten. |
| `nl-portal.frontend.toggles.message-count-enabled` | `NLPORTAL_FRONTEND_TOGGLES_MESSAGECOUNTENABLED` | `false` | Toont het aantal ongelezen berichten. |
| `nl-portal.frontend.properties.message-count-polling-interval` | `NLPORTAL_FRONTEND_PROPERTIES_MESSAGECOUNTPOLLINGINTERVAL` | `30000` | Interval in milliseconden waarmee de frontend het aantal ongelezen berichten opvraagt. |
| `nl-portal.frontend.modules-whitelist` | `NLPORTAL_FRONTEND_MODULESWHITELIST` | | Bevat `berichten` om berichten in de frontend te tonen. Zonder `berichten` blijven berichten in 4.x zichtbaar; vanaf 5.0.0 is `berichten` in de whitelist verplicht. |

Om berichten uit OpenVTB op te halen in plaats van Open Objecten is er een frontend toggle en VTB api moet aangezet worden
| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.frontend.toggles.vtb-berichten-enabled` | `NLPORTAL_FRONTEND_TOGGLES_VTBBERICHTENENABLED` | `false` | Zorgt er voor dat de frontend VTB berichten |
| `nl-portal.config.vtbapi.enabled`| `NLPORTAL_CONFIG_VTBAPI_ENABLED`| `false`| Zet VTB API aan|
| `nl-portal.config.vtbapi.properties.url`| `NLPORTAL_CONFIG_VTBAPI_PROPERTIES_URL`| | URL naar OpenVTB|
| `nl-portal.config.vtbapi.properties.token`| `NLPORTAL_CONFIG_VTBAPI_PROPERTIES_TOKEN`| | Token om te authoriseren bij OpenVTB|

```shell
NLPORTAL_CONFIG_BERICHTEN_ENABLED=true
NLPORTAL_CONFIG_BERICHTEN_PROPERTIES_BERICHTOBJECTTYPEURL=https://objecten.example.com/api/v2/objecttypes/<uuid>
NLPORTAL_FRONTEND_TOGGLES_MESSAGECOUNTENABLED=true
```
Voor OpenVTB
```shell
NLPORTAL_FRONTEND_TOGGLES_VTBBERICHTENENABLED=true
NLPORTAL_CONFIG_VTBAPI_ENABLED=true
NLPORTAL_CONFIG_VTBAPI_PROPERTIES_URL=https://openvtb.example.com/
NLPORTAL_CONFIG_VTBAPI_PROPERTIES_TOKEN=<token>
```
In te stellen via het [Configuration Panel](../configuratie/configuration-panel.md), op de pagina **Berichten**. De
frontend-instellingen staan op de pagina **Portaalinterface**.

## Voor broncode-ontwikkelaars en maatwerkimplementaties

**Module:** `zgw:berichten`, afhankelijk van `core`, `graphql`, `zgw:common-ground-authentication`, `zgw:objectenapi`, `vtb-api`
en `zgw:documenten-api`.

**GraphQL:**

Berichten uit Open Objecten
| Operatie | Beschrijving |
|---|---|
| `getBerichten(pageNumber, pageSize, onderwerp): BerichtenPage` | Berichten van de gebruiker, nieuwste eerst. Standaard 20 per pagina. |
| `getBericht(id): Bericht` | Eén bericht. Markeert het bericht als geopend. |
| `getUnopenedBerichtenCount: Int!` | Aantal ongeopende berichten. |

**REST:** `GET /api/berichten/{berichtId}/document/{documentId}/content` downloadt een bijlage van een geopend bericht.

**Uitbreidingspunten** (`@ConditionalOnMissingBean`): `BerichtenQuery`, `BerichtDocumentResource` en
`BerichtDocumentResourceHttpSecurityConfigurer`.

Berichten uit Open VTB
| Operatie | Beschrijving |
|---|---|
| `getVTBBerichten(pageNumber, pageSize): VTBBerichtenPage` | Berichten van de gebruiker, nieuwste eerst. Standaard 20 per pagina. |
| `getVTBBericht(id): VTBBericht` | Eén bericht. Markeert het bericht als geopend. |
| `getUnopenedVTBBerichtenCount: Int` | Aantal ongeopende berichten. |

**REST:** `GET /api/vtbberichten/{berichtId}/document/{documentId}/content` downloadt een bijlage van een geopend bericht.

**Uitbreidingspunten** (`@ConditionalOnMissingBean`): `VTBBerichtenQuery`, `VTBBerichtDocumentResource` en
`VTBBerichtDocumentResourceHttpSecurityConfigurer`.
