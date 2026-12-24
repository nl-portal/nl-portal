# Documentatie schrijven

De documentatie staat in `documentation/` in de monorepo en wordt via GitBook gepubliceerd. Elke major versie heeft een
eigen GitBook-ruimte die synchroniseert met de `release/<major>.x` branch. `main` is de ruimte voor de volgende versie.

Schrijf in het Nederlands. Documenteer functionaliteit in dezelfde pull request als de code.

## Indeling

| Sectie | Map | Inhoud |
|---|---|---|
| Over NL Portal | `over-nl-portal/` | Wat NL Portal is, architectuur, open source, impressies. |
| Functionaliteiten | `functionaliteiten/` | Eén pagina per functionaliteit. Bouwstenen en koppelingen staan in `functionaliteiten/integraties-en-bouwstenen/`. |
| Configuratie | `configuratie/` | Opzetten, deployen en de basisconfiguratie die nodig is om NL Portal te draaien. |
| Release notes | `release-notes/` | Een map per versie, `release-notes/<versie>/`, op basis van `release-notes/template/`: de release notes in `README.md` en de migratie-instructies in `migrations.md`. |
| Support | `support/` | Community, support en best practices. |
| Product management | `product-management/` | Governance en roadmap. |
| Bijdragen | `bijdragen/` | Werkwijze voor bijdragers. |

Afbeeldingen staan in een map `img/` naast de pagina die ze gebruikt.

## Paginatemplates

### Functionaliteit of bouwsteen

```markdown
# <Naam>

<Wat het is en voor wie, in 2–4 zinnen>

## Werking

<Wat de inwoner of ondernemer ziet, welke systemen betrokken zijn, schermafbeeldingen waar aanwezig>

## Configuratie

<Tabel: property | env-variabele | standaard | beschrijving, met een YAML- en een env-voorbeeld>
<Configuration Panel: naam van de pagina, of "niet in te stellen via het Configuration Panel">

## Voor broncode-ontwikkelaars en maatwerkimplementaties

<Gradle-module(s) en afhankelijkheden, met een link naar Module afhankelijkheden>
<GraphQL-queries en -mutaties, REST-endpoints>
<Uitbreidingspunten: beans met @ConditionalOnMissingBean, interfaces>
<Contract met externe systemen waar relevant>
```

De sectie **Configuratie** beschrijft wat een beheerder van de Docker-images nodig heeft. Alles wat alleen nodig is als je
NL Portal vanuit de broncode bouwt of uitbreidt, staat onder **Voor broncode-ontwikkelaars en maatwerkimplementaties**.

### Configuratiepagina

Een configuratiepagina is taakgericht en heeft, waar van toepassing, de secties **Instellingen**, **Configureren**,
**Controleren** en **Problemen oplossen**. Zie [Actuator](../configuratie/beveiliging/actuator.md) als voorbeeld.

### Properties en environment variabelen

Noem altijd de volledige property (`nl-portal.config.zakenapi.properties.url`) en de environment variabele volgens de
relaxed binding van Spring Boot (`NLPORTAL_CONFIG_ZAKENAPI_PROPERTIES_URL`). Zie de
[Deployment guide](../configuratie/deployment-guide.md) voor de schrijfwijze bij koppeltekens.

## Versie-aanduiding

De documentatie van een major versie beschrijft de laatst uitgebrachte versie binnen die major. Inhoud zonder
aanduiding werkt in die versie.

Functionaliteit die nog niet is uitgebracht, krijgt een aanduiding:

* Een pagina of sectie die nog niet in een uitgebrachte versie zit, begint met:

  ```
  {% hint style="info" %}
  Beschikbaar in een toekomstige versie van NL Portal.
  {% endhint %}
  ```

* Een property die nog niet in een uitgebrachte versie zit, krijgt `(toekomstige versie)` aan het begin van de
  beschrijving in de tabel.

Noem in deze aanduidingen geen versienummer: welke minor de wijziging bevat, staat pas vast bij de release.

Bij een release vervang je elke aanduiding van functionaliteit in die release door `Beschikbaar vanaf NL Portal <versie>.`
De checklist in het release-notes template herinnert hieraan.

## Release notes

Elk punt in de release notes begint met een korte kop in vet, die zegt wat er is veranderd. Is er meer uitleg nodig,
zet die dan op de volgende regel: sluit de kop af met twee spaties en laat de toelichting met twee spaties inspringen.
Laat de toelichting weg als de kop genoeg zegt.

```markdown
* **Productstatus `in_aanvraag` werkt weer.**  
  De toegestane status `in_aanvraag` van een product ging mis bij het serialiseren en deserialiseren.
* **Den Haag-componenten bijgewerkt naar de laatste versie.**
```

Migratie-instructies volgen hetzelfde patroon, als alinea zonder inspringing.

Begin een nieuwe versie met een kopie van `release-notes/template/` naar `release-notes/<versie>/`. Zet de versie in
`SUMMARY.md` onder de groep Release notes, met de migratie-instructies als subpagina:

```markdown
* [<versie>](release-notes/<versie>/README.md)
    * [Migratie-instructies](release-notes/<versie>/migrations.md)
```

De URL's worden dan `/release-notes/<versie>` en `/release-notes/<versie>/migrations`.

Zijn er bij de release geen migratie-instructies, verwijder dan `migrations.md` en de regel in `SUMMARY.md`, en zet
onder Migratie-instructies in `README.md`: "Er is geen migratie nodig."

## Inhoudsopgave

Elke pagina staat in `SUMMARY.md`. Controleer dit met:

```shell
cd documentation
bash check_summary.sh
```

Het script meldt pagina's die niet in `SUMMARY.md` staan, met een regel die je kunt overnemen. Een groep in de
inhoudsopgave heeft altijd een eigen pagina (bijvoorbeeld een `README.md` in de map).

Gebruik relatieve links tussen pagina's (`../configuratie/keycloak.md`), zodat ze in elke GitBook-ruimte werken.
