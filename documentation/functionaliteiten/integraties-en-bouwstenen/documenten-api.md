# Documenten API

De bouwsteen Documenten API koppelt NL Portal aan een of meer
[ZGW Documenten API's](https://vng-realisatie.github.io/gemma-zaken/standaard/documenten/), bijvoorbeeld Open Zaak of
een ander DMS. Inwoners en ondernemers downloaden hier de documenten bij hun zaken, besluiten, berichten en producten, en
uploaden documenten in taakformulieren.

## Werking

**Downloaden.** NL Portal toont bij een zaak, besluit, bericht of product de bijbehorende documenten. Welke documenten
de gebruiker ziet, bepaal je met twee whitelists, zie [Document filtering](#document-filtering). Bij het downloaden
gebruikt NL Portal de configuratie waarvan de `url` in de URL van het document staat.

**Uploaden.** In een taakformulier uploadt de gebruiker documenten met het component `portalFileUpload` (zie
[Taken](../taken.md#documenten-uploaden)). NL Portal:

1. controleert het bestandstype als `allowed-mime-types` is ingesteld;
2. scant het bestand op virussen als de [Virusscan](virusscan.md) aan staat;
3. slaat het bestand op als enkelvoudig informatieobject, met als `bronorganisatie` de `rsin` van de configuratie, status
   `definitief` en taal `nld`, en als informatieobjecttype de waarde van het formulier of anders de `document-type-url`
   van de configuratie.

Het document komt in de Documenten API van de configuratie `default-document-api`.

{% hint style="info" %}
Beschikbaar in een toekomstige versie van NL Portal: het upload-component kiest met de eigenschap `documentapi` naar
welke Documenten API een document gaat. Zonder `documentapi` gaat het naar `default-document-api`. In de huidige versie
kiest NL Portal de configuratie waarvan de `document-type-url` gelijk is aan het informatieobjecttype van de upload,
en anders `default-document-api`.
{% endhint %}

### Document filtering

Een document wordt alleen getoond als zowel de status als de vertrouwelijkheidaanduiding in de whitelist staan. De
opties komen uit de specificatie van het
[enkelvoudiginformatieobject](https://vng-realisatie.github.io/gemma-zaken/standaard/documenten/).

| Status | Standaard |
|---|:---:|
| `ter_vaststelling` | |
| `in_bewerking` | |
| `definitief` | X |
| `gearchiveerd` | X |

| Vertrouwelijkheidaanduiding | Standaard |
|---|:---:|
| `openbaar` | X |
| `beperkt_openbaar` | X |
| `intern` | X |
| `zaakvertrouwelijk` | X |
| `vertrouwelijk` | |
| `confidentieel` | |
| `geheim` | |
| `zeer_geheim` | |

Het filter geldt voor de documenten bij zaken, besluiten, berichten en producten.

## Configuratie

Alle properties behalve `enabled` staan onder `nl-portal.config.documentenapis.properties`.

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.config.documentenapis.enabled` | `NLPORTAL_CONFIG_DOCUMENTENAPIS_ENABLED` | `false` | Zet de bouwsteen aan. |
| `default-document-api` | `NLPORTAL_CONFIG_DOCUMENTENAPIS_PROPERTIES_DEFAULTDOCUMENTAPI` | | Naam van de configuratie voor uploads. |
| `allowed-mime-types` | `NLPORTAL_CONFIG_DOCUMENTENAPIS_PROPERTIES_ALLOWEDMIMETYPES` | leeg | Toegestane bestandstypen bij uploaden, bijvoorbeeld `application/pdf`. Leeg is alles toegestaan. |
| `status-whitelist` | `NLPORTAL_CONFIG_DOCUMENTENAPIS_PROPERTIES_STATUSWHITELIST` | `definitief`, `gearchiveerd` | Statussen van documenten die worden getoond. |
| `vertrouwelijkheidsaanduiding-whitelist` | `NLPORTAL_CONFIG_DOCUMENTENAPIS_PROPERTIES_VERTROUWELIJKHEIDSAANDUIDINGWHITELIST` | `openbaar` t/m `zaakvertrouwelijk` | Vertrouwelijkheidaanduidingen van documenten die worden getoond. |
| `configurations.<naam>.url` | `NLPORTAL_CONFIG_DOCUMENTENAPIS_PROPERTIES_CONFIGURATIONS_<NAAM>_URL` | | Basis-URL van de Documenten API. |
| `configurations.<naam>.client-id` | `..._CONFIGURATIONS_<NAAM>_CLIENTID` | | Client-id. Zonder client-id en secret gaat er geen `Authorization`-header mee. |
| `configurations.<naam>.secret` | `..._CONFIGURATIONS_<NAAM>_SECRET` | | Secret, minimaal 32 tekens. |
| `configurations.<naam>.rsin` | `..._CONFIGURATIONS_<NAAM>_RSIN` | | Verplicht. RSIN van de bronorganisatie bij uploads. |
| `configurations.<naam>.document-type-url` | `..._CONFIGURATIONS_<NAAM>_DOCUMENTTYPEURL` | | Verplicht. Standaard informatieobjecttype (bijvoorbeeld "Bijlage") voor uploads zonder eigen type. |
| `configurations.<naam>.ssl` | | | Optioneel client-certificaat (`key.cert-chain`, `key.key`, `key.key-password`) en `trusted-certificate`. |

Lijsten geef je als env-variabele kommagescheiden op.

```yaml
nl-portal:
    config:
        documentenapis:
            enabled: true
            properties:
                default-document-api: openzaak
                status-whitelist:
                    - definitief
                    - gearchiveerd
                vertrouwelijkheidsaanduiding-whitelist:
                    - openbaar
                    - beperkt_openbaar
                    - intern
                    - zaakvertrouwelijk
                configurations:
                    openzaak:
                        url: https://openzaak.example.com
                        client-id: nl-portal
                        secret: <secret>
                        rsin: "002564440"
                        document-type-url: https://openzaak.example.com/catalogi/api/v1/informatieobjecttypen/<uuid>
```

```shell
NLPORTAL_CONFIG_DOCUMENTENAPIS_ENABLED=true
NLPORTAL_CONFIG_DOCUMENTENAPIS_PROPERTIES_DEFAULTDOCUMENTAPI=openzaak
NLPORTAL_CONFIG_DOCUMENTENAPIS_PROPERTIES_CONFIGURATIONS_OPENZAAK_URL=https://openzaak.example.com
NLPORTAL_CONFIG_DOCUMENTENAPIS_PROPERTIES_CONFIGURATIONS_OPENZAAK_CLIENTID=nl-portal
NLPORTAL_CONFIG_DOCUMENTENAPIS_PROPERTIES_CONFIGURATIONS_OPENZAAK_SECRET=<secret>
NLPORTAL_CONFIG_DOCUMENTENAPIS_PROPERTIES_CONFIGURATIONS_OPENZAAK_RSIN=002564440
NLPORTAL_CONFIG_DOCUMENTENAPIS_PROPERTIES_CONFIGURATIONS_OPENZAAK_DOCUMENTTYPEURL=https://openzaak.example.com/catalogi/api/v1/informatieobjecttypen/<uuid>
```

In te stellen via het [Configuration Panel](../../configuratie/configuration-panel.md), op de pagina **Documenten APIs**
(meerdere configuraties mogelijk).

## Voor broncode-ontwikkelaars en maatwerkimplementaties

**Module:** `zgw:documenten-api`, een servicelaag met de virusscan. Wordt gebruikt door `zgw:zaken`, `zgw:besluiten`,
`zgw:berichten`, `zgw:taak` en `zgw:openproduct`.

**GraphQL:** geen eigen queries. De module levert het type `Document` (`bestandsnaam`, `bestandsomvang`, `creatiedatum`,
`documentapi`, `formaat`, `identificatie`, `titel`, `uuid`), dat de andere modules als `documenten` teruggeven.

**REST:**

| Endpoint | Module |
|---|---|
| `POST /api/taak/{taakId}/document/content` (multipart: `file`, optioneel `informatieobjecttype`, `beschrijving` (max. 1000 tekens)) | `zgw:taak` |
| `GET /api/zakenapi/zaakdocument/{zaakDocumentId}/content` | `zgw:zaken` |
| `GET /api/besluiten/{besluitId}/document/{documentId}/content` | `zgw:besluiten` |
| `GET /api/berichten/{berichtId}/document/{documentId}/content` | `zgw:berichten` |
| `GET /api/product/{productId}/document/{documentId}/content` | `zgw:openproduct` |

{% hint style="info" %}
Beschikbaar in een toekomstige versie van NL Portal: het upload-endpoint accepteert het optionele multipart-deel
`documentapi`, de naam van een configuratie.
{% endhint %}

Alle endpoints vereisen een ingelogde gebruiker die toegang heeft tot de zaak, het besluit, het bericht of het product.
