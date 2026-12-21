# Berichten

Met Berichten ontvangt een inwoner of ondernemer berichten van de organisatie in NL Portal, eventueel met bijlagen. Een
bericht wordt als object in de [Objecten API](integraties-en-bouwstenen/objecten-api.md) klaargezet door een component
naar keuze, bijvoorbeeld een zaakafhandelcomponent. In een toekomstige versie kan NL Portal berichten ook uit
[Open VTB](#berichten-uit-open-vtb) halen.

## Werking

**Berichtenoverzicht** (`/berichten`): de berichten van de gebruiker, nieuwste eerst, met zoeken op onderwerp. Een
bericht verschijnt vanaf de `publicatiedatum`. Zoeken op onderwerp kan alleen bij berichten uit de Objecten API.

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

## Berichten uit Open VTB

{% hint style="info" %}
Beschikbaar in een toekomstige versie van NL Portal.
{% endhint %}

{% hint style="warning" %}
Berichten uit Open VTB zijn opt-in en nog in ontwikkeling. Standaard komen berichten uit de Objecten API. Open VTB gaat
in een toekomstige major versie de berichten uit de Objecten API vervangen, zodra Open VTB daar volwassen genoeg voor is.
Zie [Open VTB](integraties-en-bouwstenen/vtb-api.md).
{% endhint %}

Met de toggle `vtb-berichten-enabled` haalt NL Portal de berichten uit [Open VTB](integraties-en-bouwstenen/vtb-api.md)
in plaats van uit de Objecten API. Overzicht, bericht, bijlagen en het aantal ongelezen berichten werken zoals
hierboven, behalve zoeken op onderwerp.

Een bericht in Open VTB heeft deze velden:

| Veld | Beschrijving |
|---|---|
| `onderwerp` | Onderwerp van het bericht. |
| `berichtTekst` | Tekst van het bericht. |
| `publicatiedatum` | Datum vanaf wanneer het bericht zichtbaar is. |
| `ontvanger` | URN van de ontvanger: `urn:nld:brp:bsn:nummer:<bsn>` of `urn:nld:hr:kvk:nummer:<kvk>`. |
| `berichtType` | Link naar het berichttype, met onder andere `handelingsPerspectief`, `mijnOverheidBerichtenbox` en `verantwoordelijkeOrganisatie`. |
| `einddatumHandelingsTermijn` | Datum waarvoor de ontvanger moet handelen. |
| `bijlagen` | Lijst van `{informatieObject, omschrijving}`. `informatieObject` is de URN van een document, zie [Open VTB](integraties-en-bouwstenen/vtb-api.md#werking). |
| `geopendOp` | Moment waarop de ontvanger het bericht heeft geopend. Wordt door NL Portal gezet. |
| `referentie` | Optionele verwijzing, bijvoorbeeld naar een zaak. |

## Configuratie

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.config.berichten.enabled` | `NLPORTAL_CONFIG_BERICHTEN_ENABLED` | `false` | Zet berichten aan. Vereist de [Objecten API](integraties-en-bouwstenen/objecten-api.md) en de [Documenten API](integraties-en-bouwstenen/documenten-api.md). |
| `nl-portal.config.berichten.properties.bericht-object-type-url` | `NLPORTAL_CONFIG_BERICHTEN_PROPERTIES_BERICHTOBJECTTYPEURL` | | URL van het objecttype voor berichten. |
| `nl-portal.frontend.toggles.message-count-enabled` | `NLPORTAL_FRONTEND_TOGGLES_MESSAGECOUNTENABLED` | `false` | Toont het aantal ongelezen berichten. |
| `nl-portal.frontend.properties.message-count-polling-interval` | `NLPORTAL_FRONTEND_PROPERTIES_MESSAGECOUNTPOLLINGINTERVAL` | `30000` | Interval in milliseconden waarmee de frontend het aantal ongelezen berichten opvraagt. |
| `nl-portal.frontend.modules-whitelist` | `NLPORTAL_FRONTEND_MODULESWHITELIST` | | Bevat `berichten` om berichten in de frontend te tonen. Zonder `berichten` blijven berichten in 4.x zichtbaar; vanaf 5.0.0 is `berichten` in de whitelist verplicht. |

```shell
NLPORTAL_CONFIG_BERICHTEN_ENABLED=true
NLPORTAL_CONFIG_BERICHTEN_PROPERTIES_BERICHTOBJECTTYPEURL=https://objecten.example.com/api/v2/objecttypes/<uuid>
NLPORTAL_FRONTEND_TOGGLES_MESSAGECOUNTENABLED=true
```

In te stellen via het [Configuration Panel](../configuratie/configuration-panel.md), op de pagina **Berichten**. De
frontend-instellingen staan op de pagina **Portaalinterface**.

### Open VTB

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.frontend.toggles.vtb-berichten-enabled` | `NLPORTAL_FRONTEND_TOGGLES_VTBBERICHTENENABLED` | `false` | (toekomstige versie) Haalt berichten uit Open VTB in plaats van uit de Objecten API. Vereist [Open VTB](integraties-en-bouwstenen/vtb-api.md#configuratie). |

Ook met Open VTB moet `nl-portal.config.berichten.enabled` aan staan.

```shell
NLPORTAL_FRONTEND_TOGGLES_VTBBERICHTENENABLED=true
```

[ADDRESS BEFORE RELEASE] Open VTB in het Configuration Panel.

## Voor broncode-ontwikkelaars en maatwerkimplementaties

**Module:** `zgw:berichten`, afhankelijk van `core`, `graphql`, `zgw:common-ground-authentication`, `zgw:objectenapi`,
`zgw:vtb-api` en `zgw:documenten-api`.

**GraphQL:**

| Operatie | Beschrijving |
|---|---|
| `getBerichten(pageNumber, pageSize, onderwerp): BerichtenPage` | Berichten van de gebruiker, nieuwste eerst. Standaard 20 per pagina. |
| `getBericht(id): Bericht` | Eén bericht. Markeert het bericht als geopend. |
| `getUnopenedBerichtenCount: Int!` | Aantal ongeopende berichten. |

**REST:** `GET /api/berichten/{berichtId}/document/{documentId}/content` downloadt een bijlage van een geopend bericht.

**Uitbreidingspunten** (`@ConditionalOnMissingBean`): `BerichtenQuery`, `BerichtDocumentResource` en
`BerichtDocumentResourceHttpSecurityConfigurer`.

### Open VTB

{% hint style="info" %}
Beschikbaar in een toekomstige versie van NL Portal.
{% endhint %}

Alleen beschikbaar met `nl-portal.config.vtbapi.enabled`.

**GraphQL:**

| Operatie | Beschrijving |
|---|---|
| `getVTBBerichten(pageNumber, pageSize): VTBBerichtenPage` | Berichten van de gebruiker, nieuwste eerst. Standaard 20 per pagina. |
| `getVTBBericht(id): VTBBericht` | Eén bericht. Markeert het bericht als geopend. |
| `getUnopenedVTBBerichtenCount: Int` | Aantal ongeopende berichten. |

**REST:** `GET /api/vtbberichten/{berichtId}/document/{documentId}/content` downloadt een bijlage van een geopend bericht.

**Uitbreidingspunten** (`@ConditionalOnMissingBean`): `VTBBerichtenQuery`, `VTBBerichtDocumentResource` en
`VTBBerichtDocumentResourceHttpSecurityConfigurer`.
