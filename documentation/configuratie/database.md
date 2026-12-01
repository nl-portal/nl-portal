# Database

De NL Portal backend gebruikt een PostgreSQL-database. Er staat weinig in: NL Portal haalt gegevens op bij de bron. De
database bevat alleen gegevens van modules die zelf iets opslaan, zoals de module `case`.

## Instellingen

| Env-variabele | Property | Beschrijving |
|---|---|---|
| `DATABASE_URL` | `spring.datasource.url` | JDBC-URL, bijvoorbeeld `jdbc:postgresql://postgres:5432/nl-portal`. |
| `DATABASE_USERNAME` | `spring.datasource.username` | Gebruiker. |
| `DATABASE_PASSWORD` | `spring.datasource.password` | Wachtwoord. |

De backend gebruikt de PostgreSQL-driver en HikariCP. Overige `spring.datasource.*`- en `spring.jpa.*`-instellingen van
Spring Boot kun je met relaxed binding zetten, bijvoorbeeld `SPRING_DATASOURCE_HIKARI_MAXIMUMPOOLSIZE=20`.

## Migraties

Het databaseschema wordt bij het opstarten bijgewerkt met Liquibase. NL Portal gebruikt hiervoor een eigen runner; de
Liquibase-integratie van Spring Boot staat uit (`spring.liquibase.enabled: false`). Elke module die tabellen heeft,
levert een eigen changelog:

| Module | Changelog | Tabellen |
|---|---|---|
| `case` | `config/liquibase/case-master.xml` | `case`, `case_definition` |
| `form` | `config/liquibase/form-master.xml` | `form_io_form_definition` |

De standaard app bevat alleen de changelog van `case`. Met `spring.liquibase.contexts` beperk je welke changesets worden
uitgevoerd.

De gebruiker uit `DATABASE_USERNAME` moet tabellen kunnen aanmaken en wijzigen.

## Controleren

Bij het opstarten logt de backend de uitgevoerde changelogs (logniveau `liquibase` staat op `WARN`; zet het op `INFO`
voor meer detail). De tabel `databasechangelog` bevat de uitgevoerde changesets.

## Voor broncode-ontwikkelaars en maatwerkimplementaties

De module `data` levert de basis voor JPA en de Liquibase-runner. Een eigen module voegt een changelog toe met een bean
van het type `LiquibaseMasterChangeLogLocation`, met een pad dat eindigt op `master.xml`.

In de [ontwikkelomgeving](ontwikkelomgeving.md) draait PostgreSQL op poort 5432.
