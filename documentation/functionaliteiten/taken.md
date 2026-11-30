# Taken

In zaakafhandeling kan het nodig zijn om (aanvullende) informatie op te vragen bij de klant of ketenpartner. Dit kan met
een taak. Een taak kan zijn het invullen van een formulier, het aanleveren van documenten, het doen van een betaling of
het afhandelen van iets op een andere website. De taak wordt klaargezet door een component naar keuze, meestal een
zaakafhandelcomponent of taakapplicatie, als object in de [Objecten API](integraties-en-bouwstenen/objecten-api.md).

## Werking

**Takenoverzicht** (`/taken`): de openstaande taken van de gebruiker, met zoeken op titel. Taken die bij een zaak horen,
staan ook op de detailpagina van die zaak; de overzichtspagina en de themapagina's tonen een voorbeeld van de taken.

Een taak heeft een soort:

| Soort | Wat de gebruiker ziet |
|---|---|
| `portaalformulier` | Een knop naar de taakpagina met een Form.io-formulier (zie [Formulieren](formulieren.md)). Na het indienen is de taak `afgerond`. |
| `url` | Een link naar een externe website, die in een nieuw tabblad opent. |
| `ogonebetaling` | Een knop **Betalen** die naar de betaalpagina gaat. Na een geslaagde betaling is de taak `afgerond`. Zie [Betalingen](integraties-en-bouwstenen/betalingen.md). |

Een gebruiker ziet alleen taken waarvan de `identificatie` gelijk is aan zijn BSN of KvK-nummer. Is de
[Machtigingsdienst](integraties-en-bouwstenen/machtigingsdienst.md) ingesteld, dan beperkt die welke taken een
ondernemer ziet.

Het object van een taak heeft deze velden:

| Veld | Beschrijving |
|---|---|
| `titel` | Titel van de taak. Verplicht. |
| `status` | `open`, `afgerond`, `verwerkt` of `gesloten`. Verplicht. Alleen `open` taken zijn uit te voeren. |
| `soort` | `portaalformulier`, `url` of `ogonebetaling`. Verplicht. |
| `identificatie` | `{type, value}`: `bsn` of `kvk` en het nummer van de gebruiker. Verplicht. |
| `koppeling` | `{registratie, value}`: `zaak` of `product` en de UUID daarvan. |
| `verloopdatum` | Datum waarop de taak verloopt. |
| `portaalformulier` | `formulier` (`{soort, value}`: `id` met de UUID of `url` met de URL van de formulierdefinitie in de Objecten API), `data` (voorinvulling) en `verzonden_data` (ingevuld door NL Portal). |
| `url` | `{uri}`: de externe website. |
| `ogonebetaling` | `bedrag`, `betaalkenmerk` en `pspid` (het betaalprofiel). |
| `verwerker_taak_id` | Id van de taak in het systeem dat hem heeft klaargezet. Verplicht. |
| `eigenaar` | Systeem of dienst die eigenaar is van de taak. Verplicht. |

Bij het indienen van een formulier zet NL Portal de ingevulde gegevens in `portaalformulier.verzonden_data` en de status
op `afgerond`. Het zaakafhandelcomponent pakt de taak daarna op via een notificatie van de Objecten API (zie
[Patronen](../over-nl-portal/architectuur/patronen/README.md)).

### Documenten uploaden

Documenten die de klant in een taakformulier uploadt via het component `portalFileUpload`, worden opgeslagen als
enkelvoudig informatieobject in de [Documenten API](integraties-en-bouwstenen/documenten-api.md), na een controle door
de [Virusscan](integraties-en-bouwstenen/virusscan.md) als die aan staat.

{% hint style="info" %}
Beschikbaar in een toekomstige versie van NL Portal: met de eigenschap `documentapi` op het `portalFileUpload` component
kies je naar welke Documenten API-configuratie de bestanden gaan. Zonder `documentapi` gaan ze naar de
`default-document-api`.
{% endhint %}

#### Informatieobjecttype

Elk document dat de klant in een taakformulier uploadt via het `portalFileUpload` component, krijgt in de Documenten API een informatieobjecttype. Per upload-component kan worden ingesteld welk informatieobjecttype dat is.

Er zijn twee niveaus:

* **Standaard informatieobjecttype** (`document-type-url` in de configuratie van een Documenten API, verplicht): een algemeen type, bijvoorbeeld "Bijlage".
* **Specifiek informatieobjecttype** (`informatieobjecttype` op het upload-component, optioneel): een type voor dit soort document, bijvoorbeeld "Identiteitsbewijs".

Zo heeft elke upload altijd een informatieobjecttype, zoals de Documenten API-standaard verwacht.

Hiervoor heeft het `portalFileUpload` component de eigenschap `informatieobjecttype`: de URL van een informatieobjecttype in de Catalogi API. Deze eigenschap staat niet in de form builder en wordt direct in de JSON van de formulierdefinitie gezet.

Werking:

* Is `informatieobjecttype` ingesteld, dan stuurt de portal de waarde bij elke upload mee.
* Is `informatieobjecttype` niet ingesteld of leeg, dan gebruikt de backend het standaard informatieobjecttype (`document-type-url`) uit de configuratie van de Documenten API.
* De waarde mag placeholders bevatten in de vorm `{{pad}}`. Op het moment van uploaden vervangt de portal elke placeholder door de waarde op dat pad in de data van de component. Het pad begint zonder `data.`, en voor een component in een container is het relatief ten opzichte van die container. Een placeholder waarvoor geen waarde wordt gevonden, blijft ongewijzigd in de URL staan.
* Deze placeholders worden door de portal zelf als tekst vervangen, niet via de template-interpolatie van Form.io. Ze werken daarom ook binnen een strikte Content Security Policy.

Een vast informatieobjecttype:

```json
{
    "key": "bestanden.partnerID",
    "type": "portalFileUpload",
    "input": true,
    "label": "Een kopie van het identiteitsbewijs van uw partner",
    "informatieobjecttype": "http://localhost:8001/catalogi/api/v1/informatieobjecttypen/36e40d95-e411-4884-b08f-e5864ec8167f"
}
```

Een informatieobjecttype url dat door het zaakafhandelcomponent in de taakdata wordt meegegeven, bijvoorbeeld in het veld `informatieobjecttypeUrl`:

```json
{
    "key": "bestanden.partnerID",
    "type": "portalFileUpload",
    "input": true,
    "label": "Een kopie van het identiteitsbewijs van uw partner",
    "informatieobjecttype": "{{informatieobjecttypeUrl}}"
}
```

#### Beschrijving

Documenten die de klant in een taakformulier uploadt via het `portalFileUpload` component, worden opgeslagen als enkelvoudig informatieobject in de Documenten API. Per upload-component kan een beschrijving worden meegegeven die bij elk geüpload document wordt opgeslagen in het veld `beschrijving`.

Hiervoor heeft het `portalFileUpload` component de eigenschap `beschrijvingPath`. Dit is een pad met punten (bijvoorbeeld `bestanden.beschrijvingPartnerID`) naar een waarde in de formulierdata.

Werking:

* Op het moment van uploaden leest de portal de waarde op `beschrijvingPath` uit de formulierdata. Staat het upload-component in een `datagrid`, dan wordt het pad eerst gezocht in de rij waarin het bestand wordt geüpload; levert dat geen waarde op, dan wordt het pad gezocht vanaf de root van de formulierdata.
* Alleen als die waarde een niet-lege tekst is, wordt deze als `beschrijving` meegestuurd. Is `beschrijvingPath` niet ingesteld, of is de waarde leeg, alleen spaties of geen tekst, dan wordt er geen beschrijving opgeslagen.
* De beschrijving wordt niet via template-interpolatie (zoals `{{data.veld}}`) bepaald, zodat dit werkt binnen een strikte Content Security Policy. 

Voor een vaste beschrijving voeg je een verborgen veld (`hidden`) toe met een `defaultValue`, en laat je `beschrijvingPath` naar dat veld wijzen. Wil je de beschrijving vanuit het zaakafhandelcomponent (bijvoorbeeld GZAC) laten bepalen, vul dan dat verborgen veld via de taakdata.

```json
{
    "key": "bestanden.beschrijvingPartnerID",
    "type": "hidden",
    "input": true,
    "label": "Beschrijving identiteitsbewijs partner",
    "defaultValue": "Kopie identiteitsbewijs partner",
    "tableView": false
}
```
```json
{
    "key": "bestanden.partnerID",
    "type": "portalFileUpload",
    "input": true,
    "label": "Een kopie van het identiteitsbewijs van uw partner",
    "beschrijvingPath": "bestanden.beschrijvingPartnerID",
    "multipleFiles": true
}
```

Het verborgen veld is een gewoon formulierveld en wordt dus ook meegestuurd bij het indienen van het formulier.

##### Beschrijving per rij in een datagrid

Staat het `portalFileUpload` component in een `datagrid`, dan kan iedere rij een eigen beschrijving hebben. Laat `beschrijvingPath` dan wijzen naar een veld in dezelfde rij, relatief ten opzichte van die rij. Wordt er een bestand geüpload in rij 2, dan wordt de beschrijving uit rij 2 gebruikt.

```json
{
    "key": "bestanden.opTeVragenInformatie",
    "type": "datagrid",
    "input": true,
    "components": [
        {
            "key": "informatieverzoekItem.omschrijvingAanvrager",
            "type": "hidden",
            "input": true,
            "defaultValue": "Kopie identiteitsbewijs partner"
        },
        {
            "key": "documentUpload",
            "type": "portalFileUpload",
            "input": true,
            "beschrijvingPath": "informatieverzoekItem.omschrijvingAanvrager",
            "multipleFiles": true
        }
    ]
}
```

## Configuratie

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.config.taak.enabled` | `NLPORTAL_CONFIG_TAAK_ENABLED` | `false` | Zet taken aan. Vereist de [Objecten API](integraties-en-bouwstenen/objecten-api.md). |
| `nl-portal.config.taak.properties.object-type-url` | `NLPORTAL_CONFIG_TAAK_PROPERTIES_OBJECTTYPEURL` | | URL van het objecttype voor taken in de Objecttypen API. |
| `nl-portal.frontend.properties.overview-current-tasks-preview-length` | `NLPORTAL_FRONTEND_PROPERTIES_OVERVIEWCURRENTTASKSPREVIEWLENGTH` | `5` | (toekomstige versie) Aantal taken in het voorbeeld op de overzichtspagina en de themapagina's. |

Voor documenten in formulieren is de [Documenten API](integraties-en-bouwstenen/documenten-api.md) nodig, voor
betaaltaken [Betalingen](integraties-en-bouwstenen/betalingen.md).

```shell
NLPORTAL_CONFIG_TAAK_ENABLED=true
NLPORTAL_CONFIG_TAAK_PROPERTIES_OBJECTTYPEURL=https://objecten.example.com/api/v2/objecttypes/<uuid>
```

In te stellen via het [Configuration Panel](../configuratie/configuration-panel.md), op de pagina **Taak**.

## Voor broncode-ontwikkelaars en maatwerkimplementaties

**Module:** `zgw:taak`, afhankelijk van `graphql`, `zgw:common-ground-authentication`, `zgw:objectenapi`,
`zgw:documenten-api`, `form` en `payment-direct`. De autoconfiguratie laadt als `nl-portal.config.objectenapi.enabled`
en `nl-portal.config.taak.enabled` `true` zijn.

**GraphQL:**

| Operatie | Beschrijving |
|---|---|
| `getTakenV2(pageNumber, pageSize, zaakUUID, status, title): TaakPageV2!` | Taken van de gebruiker, standaard alleen `open`, nieuwste eerst. Standaard 20 per pagina. |
| `getTaakByIdV2(id: UUID!): TaakV2` | Eén taak van de gebruiker. |
| `getFormDefinitionByTaskId(taskId: UUID!): FormDefinition` | De formulierdefinitie van een `portaalformulier`-taak. |
| `submitTaakV2(id: UUID!, submission: JSON!): TaakV2!` (mutation) | Dient een formulier in en zet de taak op `afgerond`. |
| `doTaakPayment(...)` (mutation), `getTaakPaymentStatus(...)` | Betaaltaken, zie [Betalingen](integraties-en-bouwstenen/betalingen.md). |

**REST:**

* `POST /api/taak/{taakId}/document/content`: upload van een document (multipart `file`, optioneel
  `informatieobjecttype` en `beschrijving`). Vereist ook de Documenten API.
* `POST /api/public/payment/direct/postsale`: webhook voor betalingen. Vereist ook Betalingen.

**Uitbreidingspunten** (`@ConditionalOnMissingBean`): `TaakService` (open klasse), `TaakQueryV2`, `TaakMutationV2`,
`TaakFormQuery`, `TaakDocumentResource`, `TaakDocumentResourceHttpSecurityConfigurer`, en voor betalingen
`TaakPaymentService`, `TaakPaymentMutation`, `TaakPaymentQuery` en `TaakPaymentWebhookResource`.
