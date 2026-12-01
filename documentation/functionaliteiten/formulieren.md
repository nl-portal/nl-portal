# Formulieren

NL Portal toont formulieren met [Form.io](https://form.io/), in de vormgeving van NL Design System. Formulieren worden
gebruikt in taken: een zaakafhandelcomponent zet een taak klaar met een verwijzing naar een formulierdefinitie, en de
inwoner of ondernemer vult het formulier in NL Portal in.

## Werking

* De formulierdefinitie staat als object in de [Objecten API](integraties-en-bouwstenen/objecten-api.md), in het veld
  `formDefinition`. De taak verwijst ernaar via `portaalformulier.formulier` (zie [Taken](taken.md)).
* NL Portal vult het formulier voor met `portaalformulier.data` uit de taak. Sleutels met punten (`bestanden.partnerID`)
  worden als pad gelezen.
* Bij het indienen gaan de gegevens terug naar de taak in de Objecten API.

NL Portal levert eigen Form.io-componenten en templates:

* `portalFileUpload`: upload van documenten naar de Documenten API, met een eigen informatieobjecttype en beschrijving
  per component. Zie [Documenten uploaden](taken.md#documenten-uploaden).
* Een datumkiezer en templates in NL Design System-stijl. Labels en beschrijvingen worden niet dubbel getoond, en
  `hideLabel` geeft het veld een `aria-label`.

## Configuratie

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.config.form.properties.form-definition-object-type-url` | `NLPORTAL_CONFIG_FORM_PROPERTIES_FORMDEFINITIONOBJECTTYPEURL` | | URL van het objecttype voor formulierdefinities. Leeg: NL Portal controleert het objecttype niet. |

De module heeft geen eigen aan/uit-vlag; hij werkt als de [Objecten API](integraties-en-bouwstenen/objecten-api.md) aan
staat.

In te stellen via het [Configuration Panel](../configuratie/configuration-panel.md), op de pagina **Form**.

## Voor broncode-ontwikkelaars en maatwerkimplementaties

**Module:** `form`, afhankelijk van `core`, `data`, `graphql`, `zgw:objectenapi` en `zgw:common-ground-authentication`.

Naast de Objecten API kan de module formulierdefinities in de database van NL Portal opslaan (tabel
`form_io_form_definition`). Bij het opstarten laadt hij elk bestand `config/form/*.json` op het classpath; de naam is de
bestandsnaam zonder `.json`. De Liquibase-changelog is `config/liquibase/form-master.xml`. De standaard app neemt die
changelog niet op en de standaard frontend gebruikt deze definities niet.

**GraphQL:** `getFormDefinitionByName(name: String!): FormDefinition` geeft een formulierdefinitie uit de database. De
definitie bij een taak haal je op met `getFormDefinitionByTaskId` (zie [Taken](taken.md)).

**Uitbreidingspunten** (`@ConditionalOnMissingBean`): `FormApplicationReadyEventListener`, `FormIoFormDefinitionService`,
`ObjectsApiFormDefinitionService` en `FormDefinitionDeploymentService`.

In de frontend registreert `@nl-portal/nl-portal-user-interface` het component `portalFileUpload` (titel "Portal File
Upload" in de form builder).
