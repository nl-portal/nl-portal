# Zaken

Met Zaken ziet een inwoner of ondernemer zijn lopende en afgeronde zaken, met de status, de documenten en de besluiten.
De informatie komt rechtstreeks uit de Zaken API (bijvoorbeeld Open Zaak). Voor natuurlijke personen gebeurt dit op
basis van het BSN, voor organisaties op basis van het KvK-nummer.

De architectuur gaat uit van één Zaken API binnen de organisatie. Alle interne zaak- en taakapplicaties registreren de
zaakgegevens daarin, waardoor ze inzichtelijk worden voor de klant.

## Werking

**Zakenoverzicht** (`/zaken`): de zaken waarbij de gebruiker `initiator` is, verdeeld over de tabbladen *Lopend* en
*Afgerond*. De gebruiker kan zoeken op zaakidentificatie.

**Zaakdetails** (`/zaken/zaak/<id>`): van een zaak wordt de meta-informatie getoond, zoals zaaktype, aanvraagdatum,
status en resultaat. Daarnaast:

* openstaande taken bij de zaak (zie [Taken](taken.md));
* de statusgeschiedenis en de nog te volgen statussen (track & trace, zie hieronder);
* extra zaakdetails uit de Objecten API (zaakobjecten met `objectTypeOverige` = `portaalzaakdetails`);
* documenten, die de gebruiker kan downloaden (zie [Documenten API](integraties-en-bouwstenen/documenten-api.md));
* besluiten bij de zaak, met hun documenten (zie [Besluiten API](integraties-en-bouwstenen/besluiten-api.md));
* optioneel de toelichting bij het resultaat en de contactmomenten bij de zaak (zie [Contactgegevens](contactgegevens.md)).

De overzichtspagina en de themapagina's tonen een voorbeeld van de lopende zaken.

![zaak-meta-informatie](img/zaak-meta-informatie.png)

![zaakstatus](img/zaakstatus.png)

### Track & Trace

Organisaties worden veel gebeld en gemaild met vragen over lopende zaken. Met track & trace ziet de gebruiker wat de
huidige status is en welke statussen nog volgen. NL Portal toont de statussen van het zaaktype uit de Catalogi API (op
volgorde van volgnummer), de statusgeschiedenis van de zaak en de substatussen. Substatussen met doelgroep `INTERN`
worden niet getoond.

### Wie ziet welke zaak

* Een gebruiker ziet alleen zaken waarbij hij een rol heeft. Het overzicht toont zaken waarbij hij `initiator` is.
* Zaaktypen in `zaak-types-ids-excluded` worden niet getoond.
* Is de [Machtigingsdienst](integraties-en-bouwstenen/machtigingsdienst.md) ingesteld, dan bepaalt die voor een
  gemachtigde welke zaaktypen hij mag zien.

## Configuratie

Zaken gebruikt de bouwstenen [Zaken API](integraties-en-bouwstenen/zaken-api.md),
[Catalogi API](integraties-en-bouwstenen/catalogi-api.md) en [Objecten API](integraties-en-bouwstenen/objecten-api.md);
die drie moeten aan staan. Voor documenten is de [Documenten API](integraties-en-bouwstenen/documenten-api.md) nodig,
voor besluiten de [Besluiten API](integraties-en-bouwstenen/besluiten-api.md).

In de frontend:

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.frontend.modules-whitelist` | `NLPORTAL_FRONTEND_MODULESWHITELIST` | | Bevat `zakenapi` om het menu-item Zaken te tonen. |
| `nl-portal.frontend.toggles.cases-partial-search-enabled` | `NLPORTAL_FRONTEND_TOGGLES_CASESPARTIALSEARCHENABLED` | `false` | Zoeken op een deel van de zaakidentificatie. Vereist Open Zaak 1.18.0 of hoger. |
| `nl-portal.frontend.toggles.cases-result-explanation-enabled` | `NLPORTAL_FRONTEND_TOGGLES_CASESRESULTEXPLANATIONENABLED` | `false` | Toont de toelichting bij het resultaat van een zaak. |
| `nl-portal.frontend.toggles.cases-contact-moments-enabled` | `NLPORTAL_FRONTEND_TOGGLES_CASESCONTACTMOMENTSENABLED` | `false` | Toont de contactmomenten bij een zaak. Vereist OpenKlant 2. |
| `nl-portal.frontend.properties.overview-current-cases-preview-length` | `NLPORTAL_FRONTEND_PROPERTIES_OVERVIEWCURRENTCASESPREVIEWLENGTH` | `4` | Aantal zaken in het voorbeeld op de overzichtspagina. |

Zie [Frontend-features](../configuratie/frontend-features.md) voor alle frontend-instellingen.

{% hint style="info" %}
Beschikbaar in een toekomstige versie van NL Portal: de themapagina's gebruiken ook
`overview-current-cases-preview-length` voor het aantal zaken in het voorbeeld.
{% endhint %}

De Zaken API, Catalogi API en Besluiten API zijn in te stellen via het
[Configuration Panel](../configuratie/configuration-panel.md), op de pagina's met dezelfde naam.

## Voor broncode-ontwikkelaars en maatwerkimplementaties

**Modules:** `zgw:zaken` (GraphQL en REST) bovenop de servicelaag `zgw:zaken-api`. `zgw:zaken` hangt af van `graphql`,
`zgw:zaken-api`, `zgw:common-ground-authentication`, `zgw:documenten-api`, `zgw:idtoken-authentication`,
`zgw:objectenapi` en `zgw:besluiten`. Zie [Module afhankelijkheden](../configuratie/module-dependency-guide.md).

De autoconfiguratie laadt alleen als `nl-portal.config.zakenapi.enabled`, `nl-portal.config.catalogiapi.enabled` en
`nl-portal.config.objectenapi.enabled` alle drie `true` zijn.

**GraphQL:**

| Operatie | Beschrijving |
|---|---|
| `getZaken(page, pageSize, zaakTypeUrl, isOpen, identificatie, omschrijving, identificatieContains): ZaakPage!` | Zaken waarbij de gebruiker `initiator` is. `isOpen` filtert op wel of geen einddatum. `omschrijving` en `identificatieContains` vereisen Open Zaak 1.18.0 of hoger. Standaard 20 per pagina. |
| `getZaak(id: UUID!): Zaak!` | Eén zaak. Geeft een fout als de gebruiker geen rol heeft bij de zaak. |

Velden op `Zaak` die apart worden opgehaald: `status`, `statusGeschiedenis`, `statussen`, `zaaktype`, `zaakdetails`,
`documenten`, `besluiten` en `resultaat`.

**REST:** `GET /api/zakenapi/zaakdocument/{zaakDocumentId}/content` downloadt een document bij een zaak. Vereist een
ingelogde gebruiker met een rol bij de zaak.

**Uitbreidingspunten** (`@ConditionalOnMissingBean`): `ZaakQuery` (open klasse, `getZaken` en `getZaak` zijn te
overschrijven), `ZaakDocumentResource` en `ZaakDocumentResourceHttpSecurityConfigurer`.

### Module `case`

De module `case` slaat eigen zaken (*cases*) op in de database van NL Portal, los van de Zaken API. Een case-definitie
bestaat uit een JSON-schema en een `status.json` in `config/case/definition/<naam>/` op het classpath; die worden bij het
opstarten geladen. De module heeft geen properties en staat altijd aan. De standaard frontend gebruikt deze module niet.

| Operatie | Beschrijving |
|---|---|
| `allCaseInstances(orderBy): [CaseInstance]` | Cases van de gebruiker, gesorteerd op aanmaakdatum. |
| `getCaseInstance(id: UUID!): CaseInstance` | Eén case van de gebruiker. |
| `allCaseDefinitions: [CaseDefinition]!` | Alle geladen case-definities. |
| `processSubmission(submission, caseDefinitionId, initialStatus): CaseCreated` (mutation) | Valideert de inzending tegen het JSON-schema en maakt een case aan. |

Uitbreidingspunten (`@ConditionalOnMissingBean`): `CaseDefinitionService`, `CaseService`,
`CaseDefinitionApplicationReadyEventListener`, `CreateCaseMutation`, `CaseDefinitionQuery` en `CaseInstanceQuery`.
