# Mijn gegevens

Op de pagina Mijn gegevens ziet een inwoner zijn gegevens uit de Basisregistratie Personen (BRP) en ziet een ondernemer
de gegevens van zijn bedrijf uit het Handelsregister van de KvK. De gegevens worden live opgehaald via
[Haal Centraal BRP](https://vng.nl/projecten/haal-centraal-gegevens-ophalen-bij-basisregistraties) en de KvK API. Op
dezelfde pagina beheert de gebruiker zijn [contactgegevens](contactgegevens.md).

![mijn-gegevens](img/mijn-gegevens.png)_Schermafbeelding van klantportaal.denhaag.nl functionaliteit mijn gegevens_

## Werking

**Inwoner** (inloggen met BSN):

* Contactgegevens: e-mailadres en telefoonnummer, zie [Contactgegevens](contactgegevens.md).
* Persoonsgegevens: voornamen, achternaam (volgens de aanduiding naamgebruik, eventueel met de naam van de partner),
  geslacht, BSN, geboortedatum, geboorteland, nationaliteiten en geheimhouding.
* Adres: straat, postcode, woonplaats en de datum vanaf wanneer de inwoner daar woont. Optioneel het aantal bewoners op
  het adres, uit de Haal Centraal Bewoning API.
* Links naar de pagina's van de organisatie om gegevens te wijzigen of een adresonderzoek te doen, als die zijn
  ingesteld.

**Ondernemer** (inloggen met KvK-nummer):

* Contactgegevens.
* KvK-nummer, naam en rechtsvorm.
* Bezoekadres. Bevat het token een vestigingsnummer, dan het adres van die vestiging, anders dat van de hoofdvestiging.

{% hint style="info" %}
Beschikbaar in een toekomstige versie van NL Portal: een bedrijf waarvan het basisprofiel geen hoofdvestiging heeft,
krijgt ook zijn gegevens te zien. Zonder vestigingsnummer in het token blijft het bezoekadres dan leeg.
{% endhint %}

**Gemachtigde**: handelt iemand namens een ander (claim `gemachtigde` in het token), dan toont de header de naam van de
gemachtigde.

## Configuratie

### Haal Centraal BRP

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.config.haalcentraal2.enabled` | `NLPORTAL_CONFIG_HAALCENTRAAL2_ENABLED` | `false` | Zet de koppeling met de BRP aan. |
| `nl-portal.config.haalcentraal2.properties.brp-api-url` | `NLPORTAL_CONFIG_HAALCENTRAAL2_PROPERTIES_BRPAPIURL` | | URL van de Haal Centraal BRP Personen bevragen API (v2). NL Portal roept `POST <url>/personen` aan. |
| `nl-portal.config.haalcentraal2.properties.bewoning-api-url` | `NLPORTAL_CONFIG_HAALCENTRAAL2_PROPERTIES_BEWONINGAPIURL` | | URL van de Haal Centraal Bewoning API, voor het aantal bewoners. |
| `nl-portal.config.haalcentraal2.properties.api-key` | `NLPORTAL_CONFIG_HAALCENTRAAL2_PROPERTIES_APIKEY` | | API-key, meegestuurd in de header `X-API-KEY`. |
| `nl-portal.config.haalcentraal2.properties.additional-headers` | `NLPORTAL_CONFIG_HAALCENTRAAL2_PROPERTIES_ADDITIONALHEADERS_<NAAM>`, alleen voor headernamen zonder streepjes of hoofdletters | | Extra headers bij elk verzoek. Een env-variabele maakt van een `_` in de naam een `.` en zet de naam in kleine letters, dus `X-Doelbinding` lukt zo niet. Stel zulke headers in via het Configuration Panel of `SPRING_APPLICATION_JSON`, bijvoorbeeld `SPRING_APPLICATION_JSON={"nl-portal":{"config":{"haalcentraal2":{"properties":{"additional-headers":{"x-doelbinding":"BRPK0000"}}}}}}`. |
| `nl-portal.config.haalcentraal2.properties.allowed-cities-for-bewoning` | `NLPORTAL_CONFIG_HAALCENTRAAL2_PROPERTIES_ALLOWEDCITIESFORBEWONING` | leeg | Toont het aantal bewoners alleen voor deze woonplaatsen. Leeg: voor alle woonplaatsen. |
| `nl-portal.config.haalcentraal2.properties.brp-fields` | `NLPORTAL_CONFIG_HAALCENTRAAL2_PROPERTIES_BRPFIELDS` | velden voor de pagina | Velden die NL Portal opvraagt (`fields` in het verzoek). |
| `nl-portal.config.haalcentraal2.properties.ssl` | | | Optioneel client-certificaat en `trusted-certificate`. |

Zonder eigen `Authorization`-header stuurt NL Portal het token van de gebruiker mee naar de BRP-API.

### Handelsregister (KvK)

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.config.haalcentraal.hr.enabled` | `NLPORTAL_CONFIG_HAALCENTRAAL_HR_ENABLED` | `false` | Zet de koppeling met het Handelsregister aan. |
| `nl-portal.config.haalcentraal.hr.properties.url` | `NLPORTAL_CONFIG_HAALCENTRAAL_HR_PROPERTIES_URL` | | URL van de KvK API. NL Portal roept `GET <url>/basisprofielen/{kvkNummer}` en `GET <url>/vestigingsprofielen/{vestigingsnummer}` aan. |
| `nl-portal.config.haalcentraal.hr.properties.api-key` | `NLPORTAL_CONFIG_HAALCENTRAAL_HR_PROPERTIES_APIKEY` | | API-key, meegestuurd in de header `X-API-KEY`. |
| `nl-portal.config.haalcentraal.hr.properties.ssl` | `NLPORTAL_CONFIG_HAALCENTRAAL_HR_PROPERTIES_SSL_KEY_CERTCHAIN`, `..._SSL_KEY_KEY`, `..._SSL_KEY_KEYPASSWORD`, `..._SSL_TRUSTEDCERTIFICATE` | | Optioneel client-certificaat en `trusted-certificate`. |

### Frontend

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.frontend.toggles.my-inhabitant-count-enabled` | `NLPORTAL_FRONTEND_TOGGLES_MYINHABITANTCOUNTENABLED` | `false` | Toont het aantal bewoners op het adres. |
| `nl-portal.frontend.properties.my-name-change-url` | `NLPORTAL_FRONTEND_PROPERTIES_MYNAMECHANGEURL` | | Link om de naam te wijzigen. |
| `nl-portal.frontend.properties.my-gender-change-url` | `NLPORTAL_FRONTEND_PROPERTIES_MYGENDERCHANGEURL` | | Link om het geslacht te wijzigen. |
| `nl-portal.frontend.properties.my-address-change-url` | `NLPORTAL_FRONTEND_PROPERTIES_MYADDRESSCHANGEURL` | | Link om een verhuizing door te geven. |
| `nl-portal.frontend.properties.my-address-research-url` | `NLPORTAL_FRONTEND_PROPERTIES_MYADDRESSRESEARCHURL` | | Link om een adresonderzoek aan te vragen. |
| `nl-portal.frontend.properties.my-address-research-more-info-url` | `NLPORTAL_FRONTEND_PROPERTIES_MYADDRESSRESEARCHMOREINFOURL` | | Link naar meer informatie over adresonderzoek. |
| `nl-portal.frontend.properties.my-brp-change-url` | `NLPORTAL_FRONTEND_PROPERTIES_MYBRPCHANGEURL` | | Link om BRP-gegevens te laten corrigeren. |
| `nl-portal.frontend.properties.my-brp-confidentially-change-url` | `NLPORTAL_FRONTEND_PROPERTIES_MYBRPCONFIDENTIALLYCHANGEURL` | | Link om geheimhouding aan te vragen. |

```shell
NLPORTAL_CONFIG_HAALCENTRAAL2_ENABLED=true
NLPORTAL_CONFIG_HAALCENTRAAL2_PROPERTIES_BRPAPIURL=https://brp.example.com/haalcentraal/api/brp
NLPORTAL_CONFIG_HAALCENTRAAL2_PROPERTIES_BEWONINGAPIURL=https://brp.example.com/haalcentraal/api/bewoning
NLPORTAL_CONFIG_HAALCENTRAAL_HR_ENABLED=true
NLPORTAL_CONFIG_HAALCENTRAAL_HR_PROPERTIES_URL=https://api.kvk.nl/api/v1
NLPORTAL_CONFIG_HAALCENTRAAL_HR_PROPERTIES_APIKEY=<api-key>
```

In te stellen via het [Configuration Panel](../configuratie/configuration-panel.md), op de pagina's **HaalCentraal 2** en
**HaalCentraal HR**. De frontend-instellingen staan op de pagina **Portaalinterface**.

## Voor broncode-ontwikkelaars en maatwerkimplementaties

**Modules:**

* `haalcentraal2` (BRP en Bewoning), afhankelijk van `graphql`, `zgw:common-ground-authentication` en `haalcentraal-hr`.
* `haalcentraal-hr` (Handelsregister), afhankelijk van `graphql` en `zgw:common-ground-authentication`.

**GraphQL:**

| Operatie | Beschrijving |
|---|---|
| `getPersoonV2: BrpPersoon` | BRP-gegevens van de ingelogde inwoner. Het veld `bewonersAantal` haalt het aantal bewoners op. |
| `getBewonersAantalV2: Int` | Aantal bewoners op het adres van de inwoner. |
| `getGemachtigdeV2: GemachtigdeV2` | Persoon (BRP) of bedrijf (KvK) van de gemachtigde. |
| `getBedrijf: MaatschappelijkeActiviteit` | KvK-gegevens van de ingelogde ondernemer. |

**Uitbreidingspunten** (`@ConditionalOnMissingBean`): `HaalCentraal2BrpClient`, `HaalCentraal2BewoningClient`,
`HaalCentraal2Service`, `HaalCentraal2BrpQuery`, `HaalCentraal2BewoningQuery`, `HaalCentraal2GemachtigdeQuery`,
`HandelsregisterClient`, `HandelsregisterService`, `HandelsregisterQuery` en `ClientSslContextResolver`.
