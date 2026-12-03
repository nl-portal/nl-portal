# Configuration Panel

Het Configuration Panel is een beheerapplicatie waarmee je de NL Portal backend en theming kunt configureren via een gebruiksvriendelijke interface — zonder code aan te passen of eigen images te bouwen.

Zie de [nl-portal-configuration-panel repository](https://github.com/nl-portal/nl-portal-configuration-panel) voor installatie-instructies, environment variabelen en versiecompatibiliteit.

## Wat kun je configureren

### Backend modules

Via het Configuration Panel kun je de backend modules in- en uitschakelen en configureren. Waarden uit het Configuration Panel hebben voorrang op environment variabelen.

| Pagina | Beschrijving |
|--------|--------------|
| Zaken API | [Zaken API](../functionaliteiten/integraties-en-bouwstenen/zaken-api.md) (Open Zaak) |
| Catalogi API | [Catalogi API](../functionaliteiten/integraties-en-bouwstenen/catalogi-api.md): zaaktypen, statustypen, resultaattypen |
| Documenten APIs | [Documenten API](../functionaliteiten/integraties-en-bouwstenen/documenten-api.md) (meerdere configuraties mogelijk) |
| Besluiten API | [Besluiten API](../functionaliteiten/integraties-en-bouwstenen/besluiten-api.md) |
| Objecten API | [Objecten API](../functionaliteiten/integraties-en-bouwstenen/objecten-api.md) (Open Object) |
| OpenKlant 2 | [Contactgegevens](../functionaliteiten/contactgegevens.md): digitale adressen en contactmomenten |
| HaalCentraal 2 | [Mijn gegevens](../functionaliteiten/mijn-gegevens.md): persoonsgegevens uit de BRP |
| HaalCentraal HR | [Mijn gegevens](../functionaliteiten/mijn-gegevens.md): bedrijfsgegevens uit het Handelsregister |
| Taak | [Taken](../functionaliteiten/taken.md) |
| Berichten | [Berichten](../functionaliteiten/berichten.md) |
| Verificatie | [Verificatie](../functionaliteiten/integraties-en-bouwstenen/verificatie.md) van e-mailadressen en telefoonnummers |
| Form | [Formulieren](../functionaliteiten/formulieren.md) |
| OpenProduct | [Producten](../functionaliteiten/producten.md) uit Open Product |
| OpenVTB | [VTBAPI](../functionaliteiten/integraties-en-bouwstenen/vtb-api.md)Koppeling met OpenVTB API voor berichten, taken en verzoeken |
| Product | [Module Product (verouderd)](../functionaliteiten/producten.md#module-product-verouderd) |
| DMN | [Module Product (verouderd)](../functionaliteiten/producten.md#module-product-verouderd): beslissingen |
| Prefill | [Module Product (verouderd)](../functionaliteiten/producten.md#module-product-verouderd): voorinvullen van formulieren |
| Payment Direct | [Betalingen](../functionaliteiten/integraties-en-bouwstenen/betalingen.md) via Worldline Direct |
| Virusscan ClamAV | [Virusscan](../functionaliteiten/integraties-en-bouwstenen/virusscan.md) van uploads |
| Portaalinterface | [Frontend-features](frontend-features.md) |

Niet in te stellen via het Configuration Panel: [Keycloak](keycloak.md), de
[Machtigingsdienst](../functionaliteiten/integraties-en-bouwstenen/machtigingsdienst.md), de [database](database.md) en
de [beveiliging](beveiliging/README.md).

### Theming

Het Configuration Panel biedt ook theming-opties:

* **Logo** — upload een eigen logo voor de header
* **Design tokens** — pas kleuren, typografie en andere stijlen aan via een CSS-editor

Zie [Eigen vormgeving](eigen-vormgeving.md) voor meer informatie over design tokens.

## Uitproberen via de demo-omgeving

Het Configuration Panel heeft een eigen docker-compose omgeving in de [Configuration Panel repository](https://github.com/nl-portal/nl-portal-configuration-panel). Start die eerst. Haal daarna in `docker-compose/imports/backend.env` van de monorepo het commentaar weg bij de regels onder **Configuration Panel** (en voor notify bij `NLPORTAL_SECURITY_ACTUATOR_JWKSETURI`), en start de docker-compose omgeving van de monorepo met `NETWORK=configuration-panel`, zodat NL Portal bij het opstarten zijn configuratie uit het Configuration Panel haalt. Zie "Side by side with the Configuration Panel" in [`docker-compose/README.md`](https://github.com/nl-portal/nl-portal/blob/main/docker-compose/README.md#side-by-side-with-the-configuration-panel) voor de stappen.

Het Configuration Panel is daarna bereikbaar op `http://localhost:3001` met gebruikersnaam **admin** en wachtwoord **admin**.

## NL Portal aansluiten op het Configuration Panel

De NL Portal backend libraries hebben ingebouwde ondersteuning voor het Configuration Panel.

**Beveiliging:** het Configuration Panel bevat gevoelige configuratie zoals API-tokens en secrets. Maak het Configuration Panel nooit publiek toegankelijk. Zowel de webapp als de config server endpoints mogen alleen bereikbaar zijn via interne netwerken (bijv. Kubernetes cluster-netwerk, localhost) of via een beveiligde gateway met authenticatie.

Configureer de volgende environment variabelen op de **NL Portal backend**:

| Variabele | Beschrijving |
|-----------|--------------|
| `CONFIGURATION_PANEL_ENABLED` | Zet op `true` om de integratie te activeren (default: `false`) |
| `CONFIGURATION_PANEL_URI` | URL van het Configuration Panel, bijv. `http://config-panel:8090/configuration` |
| `CONFIGURATION_PANEL_TOKEN` | Token voor authenticatie (moet overeenkomen met `CONFIG_SERVER_TOKEN` op het Configuration Panel) |
| `CONFIGURATION_PANEL_APPLICATION_NAME` | Naam van de applicatie, bijv. `nl-portal-app` |

Voorbeeld:

```shell
CONFIGURATION_PANEL_ENABLED=true
CONFIGURATION_PANEL_URI=http://configuration-panel:8090/configuration
CONFIGURATION_PANEL_TOKEN=VerySecretToken
CONFIGURATION_PANEL_APPLICATION_NAME=nl-portal-app
CONFIGURATION_PANEL_ENCRYPTION_KEY=<CONFIG_ENCRYPTION_KEY van het Configuration Panel>
```

De NL Portal backend haalt bij opstarten de configuratie op uit het Configuration Panel. Waarden uit het Configuration Panel hebben voorrang op environment variabelen.

* [Versleuteling](configuration-panel-versleuteling.md): het Configuration Panel levert waarden versleuteld aan; NL Portal heeft dezelfde sleutel nodig (`CONFIGURATION_PANEL_ENCRYPTION_KEY`).
* Notify: de backend laadt de configuratie altijd bij het opstarten. Wil je dat wijzigingen direct doorkomen, dan roept het Configuration Panel na een wijziging `refresh` of `restart` aan. Daarvoor moet [actuator-toegang](beveiliging/actuator.md) aan staan voor de client van het Configuration Panel. Zonder actuator-toegang werkt het Configuration Panel ook; wijzigingen gelden dan vanaf de volgende herstart.
* De instellingen van het Configuration Panel zelf staan in de documentatie van het Configuration Panel voor de versie die je gebruikt.

## Helm charts

Voor Kubernetes-omgevingen zijn er Helm charts beschikbaar (`nl-portal-configpanel-backend` en `nl-portal-configpanel-frontend`). Zie de [helm-charts repository](https://github.com/nl-portal/helm-charts) voor installatie-instructies.
