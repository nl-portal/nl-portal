# Frontend-features

De frontend van NL Portal haalt zijn instellingen bij het laden op bij de backend, via `GET /api/public/frontend`. Je
zet ze dus op de backend, onder `nl-portal.frontend`. Alleen de OIDC- en API-URL's staan in de frontend zelf (zie
`docker-compose/imports/frontend.env`).

## Instellingen

De env-variabelen volgen de relaxed binding van Spring Boot, zie de [Deployment guide](deployment-guide.md).

### Toggles

| Property | Env-variabele | Beschrijving |
|---|---|---|
| `nl-portal.frontend.toggles.message-count-enabled` | `NLPORTAL_FRONTEND_TOGGLES_MESSAGECOUNTENABLED` | Toont het aantal ongelezen [berichten](../functionaliteiten/berichten.md). |
| `nl-portal.frontend.toggles.cases-partial-search-enabled` | `NLPORTAL_FRONTEND_TOGGLES_CASESPARTIALSEARCHENABLED` | Zoeken op een deel van de zaakidentificatie, zie [Zaken](../functionaliteiten/zaken.md). |
| `nl-portal.frontend.toggles.cases-result-explanation-enabled` | `NLPORTAL_FRONTEND_TOGGLES_CASESRESULTEXPLANATIONENABLED` | Toont de toelichting bij het resultaat van een zaak. |
| `nl-portal.frontend.toggles.cases-contact-moments-enabled` | `NLPORTAL_FRONTEND_TOGGLES_CASESCONTACTMOMENTSENABLED` | Toont de contactmomenten bij een zaak, zie [Contactgegevens](../functionaliteiten/contactgegevens.md). |
| `nl-portal.frontend.toggles.my-inhabitant-count-enabled` | `NLPORTAL_FRONTEND_TOGGLES_MYINHABITANTCOUNTENABLED` | Toont het aantal bewoners op het adres, zie [Mijn gegevens](../functionaliteiten/mijn-gegevens.md). |
| `nl-portal.frontend.toggles.open-product-enabled` | `NLPORTAL_FRONTEND_TOGGLES_OPENPRODUCTENABLED` | Toont thema's en producten, zie [Producten](../functionaliteiten/producten.md). |
| `nl-portal.frontend.toggles.overview-intro-enabled` | `NLPORTAL_FRONTEND_TOGGLES_OVERVIEWINTROENABLED` | Toont een introductietekst op de overzichtspagina. |
| `nl-portal.frontend.toggles.overview-maintenance-alert-enabled` | `NLPORTAL_FRONTEND_TOGGLES_OVERVIEWMAINTENANCEALERTENABLED` | Toont een onderhoudsmelding op de overzichtspagina. |
| `nl-portal.frontend.toggles.vtb-berichten-enabled` | `NLPORTAL_FRONTEND_TOGGLES_VTBBERICHTENENABLED` | (toekomstige versie) Haalt [berichten](../functionaliteiten/berichten.md#berichten-uit-open-vtb) uit Open VTB. |
| `nl-portal.frontend.toggles.custom` | `NLPORTAL_FRONTEND_TOGGLES_CUSTOM` | Eigen toggles als JSON-tekst, voor maatwerk in een eigen frontend-app. |

Toggles staan standaard uit.

### Eigenschappen

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.frontend.properties.message-count-polling-interval` | `NLPORTAL_FRONTEND_PROPERTIES_MESSAGECOUNTPOLLINGINTERVAL` | `30000` | Interval in milliseconden voor het aantal ongelezen berichten. |
| `nl-portal.frontend.properties.overview-current-cases-preview-length` | `NLPORTAL_FRONTEND_PROPERTIES_OVERVIEWCURRENTCASESPREVIEWLENGTH` | `4` | Aantal zaken in het voorbeeld op de overzichtspagina. |
| `nl-portal.frontend.properties.overview-current-tasks-preview-length` | `NLPORTAL_FRONTEND_PROPERTIES_OVERVIEWCURRENTTASKSPREVIEWLENGTH` | `5` | (toekomstige versie) Aantal taken in het voorbeeld op de overzichtspagina en de themapagina's. |
| `nl-portal.frontend.properties.overview-maintenance-alert-title-nl`, `-en` | `NLPORTAL_FRONTEND_PROPERTIES_OVERVIEWMAINTENANCEALERTTITLENL`, `...EN` | | Titel van de onderhoudsmelding. |
| `nl-portal.frontend.properties.overview-maintenance-alert-text-nl`, `-en` | `NLPORTAL_FRONTEND_PROPERTIES_OVERVIEWMAINTENANCEALERTTEXTNL`, `...EN` | | Tekst van de onderhoudsmelding. |
| `nl-portal.frontend.properties.theme-class` | `NLPORTAL_FRONTEND_PROPERTIES_THEMECLASS` | | Class op het `<html>`-element, zie [Eigen vormgeving](eigen-vormgeving.md). |
| `nl-portal.frontend.properties.my-*-url` | `NLPORTAL_FRONTEND_PROPERTIES_MY...URL` | | Links op de pagina Mijn gegevens, zie [Mijn gegevens](../functionaliteiten/mijn-gegevens.md#frontend). |
| `nl-portal.frontend.properties.custom` | `NLPORTAL_FRONTEND_PROPERTIES_CUSTOM` | | Eigen eigenschappen als JSON-tekst, voor maatwerk. |

{% hint style="info" %}
Beschikbaar in een toekomstige versie van NL Portal: de themapagina's gebruiken `overview-current-cases-preview-length`
ook voor het aantal zaken in het voorbeeld.
{% endhint %}

### Thema

| Property | Env-variabele | Beschrijving |
|---|---|---|
| `nl-portal.frontend.theme.logo` | `NLPORTAL_FRONTEND_THEME_LOGO` | Logo in de header. |
| `nl-portal.frontend.theme.style` | `NLPORTAL_FRONTEND_THEME_STYLE` | CSS met design tokens, zie [Eigen vormgeving](eigen-vormgeving.md). |

### Modules

`nl-portal.frontend.modules-whitelist` (env `NLPORTAL_FRONTEND_MODULESWHITELIST`, kommagescheiden) bepaalt van welke
backend-modules de frontend hoort of ze aan staan. De standaard app zet `zakenapi`, `product`, `haalcentraalhr`,
`haalcentraal2`, `taak`, `openproduct` en `berichten`. De response bevat per module `enabled`, met de naam zonder
`api` (`zakenapi` wordt `zaken`).

## Configureren

De onderhoudsmelding op de overzichtspagina zet je bijvoorbeeld aan met:

```shell
NLPORTAL_FRONTEND_TOGGLES_OVERVIEWMAINTENANCEALERTENABLED=true
NLPORTAL_FRONTEND_PROPERTIES_OVERVIEWMAINTENANCEALERTTITLENL=Onderhoud
NLPORTAL_FRONTEND_PROPERTIES_OVERVIEWMAINTENANCEALERTTEXTNL=Deze omgeving is tijdelijk in onderhoud.
```

Of in YAML:

```yaml
nl-portal:
    frontend:
        toggles:
            overview-maintenance-alert-enabled: true
        properties:
            overview-maintenance-alert-title-nl: Onderhoud
            overview-maintenance-alert-text-nl: Deze omgeving is tijdelijk in onderhoud.
```

In het [Configuration Panel](configuration-panel.md) staan deze instellingen op de pagina **Portaalinterface**, logo en
stijl onder **Logo** en **Stijl**.

## Controleren

Vraag `GET <backend>/api/public/frontend` op. De response bevat `theme`, `properties`, `toggles` en `modules`; een
instelling zonder waarde ontbreekt in de response.

## Problemen oplossen

Een instelling die niet doorkomt, heeft meestal een verkeerde env-naam. Relaxed binding negeert een onbekende naam
zonder foutmelding. De prefix is `NLPORTAL_FRONTEND_`; de oude prefix `NLPORTAL_CONFIG_FEATURES_` uit eerdere
voorbeelden werkt niet.
