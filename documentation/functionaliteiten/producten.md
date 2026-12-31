# Producten

Met Producten ziet een inwoner of ondernemer zijn producten, zoals een vergunning, een parkeervergunning of een
uitkering, ingedeeld in thema's. Bij een product ziet hij de zaken, taken en documenten die erbij horen, en de acties die
hij kan doen, zoals verlengen of opzeggen. De producten komen uit [Open Product](https://github.com/maykinmedia/open-product).

## Werking

De pagina's voor producten neem je op in een eigen frontend-app, zie
[Productpagina's in de frontend](#productpaginas-in-de-frontend).

* **Thema's in het menu**: het menu toont de hoofdthema's waarin de gebruiker producten heeft.
* **Themapagina**: per thema de producten, en een voorbeeld van de taken en zaken bij die producten.
* **Productpagina**: de gegevens van het product, de taken,
  de zaken, de documenten en de acties.
* **Acties**: per producttype kunnen acties zijn vastgelegd. 
* **DMN actie** Een actie met het type `dmn` kan een DMN-tabel wordt geëvalueerd met gegevens
  uit het product; de uitkomst bepaalt welke knoppen of links de gebruiker ziet, bijvoorbeeld een link naar een
  formulier om het product te verlengen.
  *example mapping*:
  ```
  mapping": {
        "static": [
          {
            "name": "formulieren",
            "value": "https://openformulieren-zgw.test.denhaag.nl",
            "classType": "String"
          }
        ],
        "product": [
          {
            "name": "pid",
            "regex": "$.uuid",
            "classType": "String"
          },
          {
            "name": "geldigheideinddatum",
            "regex": "$.eind_datum",
            "classType": "String"
          },
          {
            "name": "aantaluren",
            "regex": "$.verbruiksobject.uren",
            "classType": "String"
          }
        ]
      }
  ```

Een gebruiker ziet alleen producten waarvan hij eigenaar is (BSN, KvK-nummer of vestigingsnummer). NL Portal toont
alleen gepubliceerde thema's en producttypen.

{% hint style="info" %}
Beschikbaar in een toekomstige versie van NL Portal:

* **Prefill**: een actie met type `formulier` kan een formulier openen dat is voorgevuld met gegevens uit het product. NL Portal maakt
  daarvoor een prefill-object in de [Objecten API](integraties-en-bouwstenen/objecten-api.md) en stuurt de gebruiker
  naar de URL van de actie met `?initial_data_reference=<objectId>`. Het formulier (bijvoorbeeld Open Formulieren) haalt
  de gegevens daarna op.
  *example mapping*:
  ```
  "mapping": {
        "variabelen": {
          "product": {
            "pid": "$.uuid"
          }
        }
      }
  ```
* **Machtigingsdienst**: is de [Machtigingsdienst](integraties-en-bouwstenen/machtigingsdienst.md) ingesteld met
  producttypen, dan ziet een ondernemer alleen producten, thema's en hoofdthema's van die producttypen.
{% endhint %}

![product](img/product.png)

### Begrippen in Open Product

#### Thema
Een thema is een verzameling van producttypen. Producttypen vallen onder één of meerdere thema's. Thema's hebben een boomstructuur en kunnen onderdeel zijn van een ander thema.

* Een thema kan onderdeel zijn van een ander thema, via hoofd_thema kan het hoofd thema worden gedefinieerd.
* Een thema kan niet het hoofd thema van zichzelf zijn.
* Een thema moet gepubliceerd zijn voordat zijn sub thema's kunnen worden gepubliceerd.
* Een thema kan niet ongepubliceerd worden als het gepubliceerde sub thema's heeft.
* Een thema kan niet worden verwijderd als het sub thema's heeft of als er producttypen zijn die alleen gekoppeld zijn aan dit thema.

#### Producttype
Een Producttype is de definitie van een Product. Hierin wordt alle relevante data opgeslagen zoals informatie over de aanvraag.

Een product is een instantie van een producttype (zie Producttypen API), in een product worden onder andere de gegevens van de eigenaar, de benodigde data voor het product en bijvoorbeeld de status vastgelegd.

Een producttype kan worden gelinkt aan één of meerdere locaties, organisaties en/of contacten.

Daarnaast kunnen de volgende objecten per producttype worden aangemaakt:

* externe codes
* parameters
* zaaktypen
* verzoektypen
* processen
* content
* prijzen
* prijsopties
* prijsregels
* links
* bestanden
* acties
Via toegestane statussen kan worden aangegeven welke statussen een product van het producttype mag hebben.

##### Zaaktype, verzoektype & proces
Een zaaktype is een verwijzing naar een zaaktype uit de Catalogi API. Verzoektypen & processen zijn verwijzingen naar verzoektypen & processen uit externe API's. Een verwijzing kan als een URN en/of URL worden opgeslagen waarna via URN_MAPPING_CONFIG de missende urn/url automatisch wordt ingevuld.

##### Externe code
Externe codes zijn bedoeld voor de producttype code van hetzelfde soort product uit externe systemen.

##### Parameter
Parameters zijn bedoeld voor attributen voor een specifiek producttype (en alle bijbehorende producten).

#### Content & ContentLabel
Per producttype kunnen contentelementen worden aangemaakt. Dit zijn (markdown) content blokken waarin verschillende informatie kan worden ingevuld om te tonen op bijvoorbeeld de gemeente website. Aan een content element kunnen labels worden gelinkt om aan te geven wat het element bevat.

#### Prijs
Voor producttypen kunnen prijzen worden toegevoegd die op een bepaalde datum ingaan. Een prijs kan één of meerdere opties of één of meerdere regels hebben. Opties zijn bedoeld voor producten met bijvoorbeeld alleen een normale & spoed prijs. Prijs regels is bedoeld voor complexere logica en is een link naar een DMN tabel in een externe applicatie.

#### Schema
Jsonschema's zijn JSON objecten die worden gebruikt om andere JSON te valideren (zie jsonschema). Schema's kunnen worden gelinkt aan een producttype als dataobject_schema of verbruiksobject_schema om de velden dataobject & verbruiksobject van producten te valideren.

#### Link & Bestand
Aan een producttype kunnen handige links en bestanden worden gekoppeld waar meer informatie over het producttype te vinden is.
Wordt momenteel niet gebruikt in NL Portal

#### Actie
Aan een producttype kunnen meerdere acties worden gekoppeld. Dit is een directe verwijzing naar een url van een formulier of naar een DMN tabel uit een externe applicatie om een product bijvoorbeeld op te zeggen of te verlengen.

#### Locatie
Een locatie kan aan een producttype worden gelinkt om bijvoorbeeld aan te geven waar het product is aan te vragen. 
Wordt momenteel niet gebruikt in NL Portal

#### Organisatie & Contact
Een organisatie kan aan een producttype worden gelinkt om aan te geven welke organisaties & instanties betrokken zijn bij het producttype. Daarnaast kan ook een contact (persoon) van een organisaties aan een producttype worden gelinkt.
Wordt momenteel niet gebruikt in NL Portal

#### Product
Een product is een instantie van een producttype (zie producttypen API), in een product worden onder andere de gegevens van de eigenaar, de benodigde data voor het product en bijvoorbeeld de status vastgelegd. Specifieke product data kan worden opgeslagen in de JSON velden dataobject en verbruiksobject. Deze velden worden gevalideerd door de verbruiksobject_schema & dataobject_schema velden van het producttype (zie jsonschema). De status van een product kan alleen worden veranderd naar een van de toegestane statussen gedefinieerd op het producttype.

##### Eigenaar
Aan een product kunnen één of meerdere eigenaren worden gelinkt. Een eigenaar kan een Klant/Partij (Klantinteracties API), natuurlijk of niet natuurlijke persoon zijn.

##### Document, Zaak, Taak
Een document is een verwijzing naar een EnkelvoudigInformatieObject uit de documenten API. Een zaak is een verwijzing naar een Zaak uit de zaken API. Taken is een verwijzingen naar taken uit externe API's. Een verwijzing kan als een URN en/of URL worden opgeslagen waarna via URN_MAPPING_CONFIG de missende urn/url automatisch wordt ingevuld.

## Configuratie

### Open Product

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.config.openproduct.enabled` | `NLPORTAL_CONFIG_OPENPRODUCT_ENABLED` | `false` | Zet Producten aan. Vereist ook de [Objecten API](integraties-en-bouwstenen/objecten-api.md), [Taken](taken.md), de [Zaken API](integraties-en-bouwstenen/zaken-api.md) en de [Documenten API](integraties-en-bouwstenen/documenten-api.md). |
| `nl-portal.config.openproduct.properties.product-api-url` | `NLPORTAL_CONFIG_OPENPRODUCT_PROPERTIES_PRODUCTAPIURL` | | URL van de Producten API, bijvoorbeeld `https://openproduct.example.com/producten/api/v1`. |
| `nl-portal.config.openproduct.properties.product-type-api-url` | `NLPORTAL_CONFIG_OPENPRODUCT_PROPERTIES_PRODUCTTYPEAPIURL` | | URL van de Producttypen API, bijvoorbeeld `https://openproduct.example.com/producttypen/api/v1`. |
| `nl-portal.config.openproduct.properties.token` | `NLPORTAL_CONFIG_OPENPRODUCT_PROPERTIES_TOKEN` | | Token van NL Portal in Open Product, meegestuurd als `Authorization: Token <token>`. |
| `nl-portal.config.openproduct.properties.dmn.client-id` | `NLPORTAL_CONFIG_OPENPRODUCT_PROPERTIES_DMN_CLIENTID` | | Client-id voor een JWT-token naar de DMN-engine. |
| `nl-portal.config.openproduct.properties.dmn.secret` | `NLPORTAL_CONFIG_OPENPRODUCT_PROPERTIES_DMN_SECRET` | | Secret voor dat token. |
| `nl-portal.config.openproduct.properties.dmn.username` | `NLPORTAL_CONFIG_OPENPRODUCT_PROPERTIES_DMN_USERNAME` | | Gebruikersnaam voor basic authentication naar de DMN-engine. |
| `nl-portal.config.openproduct.properties.dmn.password` | `NLPORTAL_CONFIG_OPENPRODUCT_PROPERTIES_DMN_PASSWORD` | | Wachtwoord voor basic authentication. |
| `nl-portal.config.openproduct.properties.dmn.ssl` | | | Optioneel client-certificaat en `trusted-certificate`. |
| `nl-portal.config.openproduct.properties.prefill.type-url` | `NLPORTAL_CONFIG_OPENPRODUCT_PROPERTIES_PREFILL_TYPEURL` | | (toekomstige versie) URL van het objecttype voor prefill-objecten. |
| `nl-portal.config.openproduct.properties.prefill.prefill-sha-version` | `NLPORTAL_CONFIG_OPENPRODUCT_PROPERTIES_PREFILL_PREFILLSHAVERSION` | `SHA1` | (toekomstige versie) Hash-algoritme voor de controle van het prefill-object. |
| `nl-portal.frontend.toggles.open-product-enabled` | `NLPORTAL_FRONTEND_TOGGLES_OPENPRODUCTENABLED` | `false` | Toont de thema's in het menu en de productpagina's. |

De URL van de DMN-engine staat per actie in Open Product. NL Portal roept `POST <actie-url>/evaluate` aan, in de vorm van
de REST API van Camunda en Operaton.

```shell
NLPORTAL_CONFIG_OPENPRODUCT_ENABLED=true
NLPORTAL_CONFIG_OPENPRODUCT_PROPERTIES_PRODUCTAPIURL=https://openproduct.example.com/producten/api/v1
NLPORTAL_CONFIG_OPENPRODUCT_PROPERTIES_PRODUCTTYPEAPIURL=https://openproduct.example.com/producttypen/api/v1
NLPORTAL_CONFIG_OPENPRODUCT_PROPERTIES_TOKEN=<token>
NLPORTAL_FRONTEND_TOGGLES_OPENPRODUCTENABLED=true
```

In te stellen via het [Configuration Panel](../configuratie/configuration-panel.md), op de pagina **OpenProduct**. De
prefill-instellingen zijn niet in te stellen via het Configuration Panel.

### Productpagina's in de frontend

De gepubliceerde frontend-image bevat geen routes naar thema- en productpagina's. De pagina's staan in
`@nl-portal/nl-portal-user-interface` (`ThemeOverviewPage`, `ThemeListPage`, `ThemeDetailsPage`, `ProductsPage`); je
neemt ze op in een eigen frontend-app. Per thema en producttype stel je daar in welke producttypen bij een thema horen
en welke gegevens een productlijst toont (`productSettings`, met `dataMapping`). Een voorbeeld staat in
`frontend/packages/app-dev/src/constants/routes.tsx`. Zie [Ontwikkelomgeving](../configuratie/ontwikkelomgeving.md).

### Module Product (verouderd)

De module `product` toont producten die als objecten in de [Objecten API](integraties-en-bouwstenen/objecten-api.md)
staan. Hij is verouderd; gebruik Open Product.

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.config.product.enabled` | `NLPORTAL_CONFIG_PRODUCT_ENABLED` | `false` | Zet de module aan. Vereist de Objecten API en de Zaken API. |
| `nl-portal.config.product.properties.product-type-url` | `NLPORTAL_CONFIG_PRODUCT_PROPERTIES_PRODUCTTYPEURL` | | Objecttype voor producttypen. |
| `nl-portal.config.product.properties.product-instantie-type-url` | `NLPORTAL_CONFIG_PRODUCT_PROPERTIES_PRODUCTINSTANTIETYPEURL` | | Objecttype voor producten. |
| `nl-portal.config.product.properties.product-verbruiks-object-type-url` | `NLPORTAL_CONFIG_PRODUCT_PROPERTIES_PRODUCTVERBRUIKSOBJECTTYPEURL` | | Objecttype voor verbruiksobjecten. |
| `nl-portal.config.product.properties.product-details-type-url` | `NLPORTAL_CONFIG_PRODUCT_PROPERTIES_PRODUCTDETAILSTYPEURL` | | Objecttype voor productdetails. |
| `nl-portal.config.dmn.enabled` | `NLPORTAL_CONFIG_DMN_ENABLED` | `false` | Zet DMN-beslissingen aan. |
| `nl-portal.config.dmn.properties.url` | `NLPORTAL_CONFIG_DMN_PROPERTIES_URL` | | URL van de REST API van de DMN-engine. NL Portal roept `POST <url>/decision-definition/key/{key}/evaluate` aan. |
| `nl-portal.config.dmn.properties.client-id`, `.secret` | `NLPORTAL_CONFIG_DMN_PROPERTIES_CLIENTID`, `..._SECRET` | | JWT-token naar de DMN-engine. |
| `nl-portal.config.dmn.properties.username`, `.password` | `NLPORTAL_CONFIG_DMN_PROPERTIES_USERNAME`, `..._PASSWORD` | | Basic authentication naar de DMN-engine. |
| `nl-portal.config.dmn.properties.ssl` | | | Optioneel client-certificaat en `trusted-certificate`. |
| `nl-portal.config.prefill.enabled` | `NLPORTAL_CONFIG_PREFILL_ENABLED` | `false` | Zet prefill aan. |
| `nl-portal.config.prefill.properties.type-url` | `NLPORTAL_CONFIG_PREFILL_PROPERTIES_TYPEURL` | | Objecttype voor prefill-objecten. |
| `nl-portal.config.prefill.properties.prefill-sha-version` | `NLPORTAL_CONFIG_PREFILL_PROPERTIES_PREFILLSHAVERSION` | `SHA1` | Hash-algoritme voor de controle van het prefill-object. |

De GraphQL-queries van deze module zijn er alleen als `product`, `dmn` en `prefill` alle drie aan staan. In te stellen
via het Configuration Panel, op de pagina's **Product**, **DMN** en **Prefill**.

## Voor broncode-ontwikkelaars en maatwerkimplementaties

**Module:** `zgw:openproduct`, afhankelijk van `graphql`, `portal-authentication`, `zgw:common-ground-authentication`,
`zgw:zaken-api`, `zgw:taak` en `zgw:documenten-api`. De verouderde module `product` hangt af van `core`, `graphql`,
`zgw:zaken-api` en `zgw:taak`.

**GraphQL** (`zgw:openproduct`), de belangrijkste operaties:

| Operatie | Beschrijving |
|---|---|
| `getOpenProductHoofdThemasByProducten` | Hoofdthema's waarin de gebruiker producten heeft (menu). |
| `getOpenProductThema(id)`, `getOpenProductThemaHierarchy(id)`, `getOpenProductThemas`, `getOpenProductThemasHierarchy`, `getOpenProductHoofdThemas` | Thema's. |
| `getOpenProductThemaTaken(id, language, pageSize)`, `getOpenProductThemaZaken(id, language, isOpen, pageSize)` | Taken en zaken bij de producten van een thema. |
| `getOpenProducten(...)`, `getOpenProductenByThema(themaId)`, `getOpenProduct(id)` | Producten van de gebruiker. Op `OpenProductProduct` worden `zaken`, `taken`, `acties`, `decisions` en `documenten` apart opgehaald. |
| `getOpenProductType(id, language)`, `getOpenProductTypes` | Producttypen. |
| `getOpenProductActie(id)`, `getOpenProductActies`, `getOpenProductActieDecision(productId, naam)` | Acties en de DMN-uitkomst van een actie. |
| `getOpenProductActiePrefill(productId, naam): OpenProductPrefillResponse` | (toekomstige versie) Maakt een prefill-object en geeft `objectId`, `hash` en `formulierUrl`. |
| `updateProduct(productUpdateRequest)` (mutation) | Wijzigt `dataobject` of `verbruiksobject` van een product van de gebruiker. |

Daarnaast zijn er queries voor bestanden, contacten, locaties, links, organisaties en prijzen van producttypen.

**REST:** `GET /api/product/{productId}/document/{documentId}/content` downloadt een document bij een product.

**Uitbreidingspunten** (`@ConditionalOnMissingBean`): `OpenProductClient`, `OpenProductTypeClient`, `OpenProductService`,
`ProductDocumentResource`, `ProductDocumentResourceHttpSecurityConfigurer` en alle GraphQL-controllers van de module.
