# Verzoeken, Taken, Berichten

Met het VTB component een inwoner of ondernemer zijn verzoeken, taken of berichten.
De verzoeken, taken en berichten komen uit [Open VTB](https://github.com/maykinmedia/open-vtb).

## Werking

Taken worden getoond in de frontend bij zaken en op de overzicht pagina's
Berichten heeft een eigen menu item waar alle berichten van de gebruiker getoond worden


### Begrippen in VTB

#### Taken
Gaat het taken patroon uit Open Object vervangen

#### Berichten
Berichten worden aangemaakt door een backend systeem en zal het berichten patroon uit Open Object vervangen

##### Verzoeken
TBD

## Configuratie

### Open VTB

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.config.vtbapi.enabled` | `NLPORTAL_CONFIG_VTBAPI_ENABLED` | `false` | Zet VTB API aan. Vereist ook de [Documenten API](integraties-en-bouwstenen/documenten-api.md). |
| `nl-portal.config.vtbapi.properties.url` | `NLPORTAL_CONFIG_VTBAPIPROPERTIES_URL` | | URL van de VTB API, bijvoorbeeld `https://openvtb.example.com/`. |
| `nl-portal.config.vtbapi.properties.token` | `NLPORTAL_CONFIG_VTBAPIPROPERTIES_TOKEN` | | Token voor authorization. |

```shell
NLPORTAL_CONFIG_VTBAPI_ENABLED=true
NLPORTAL_CONFIG_VTBAPI_PROPERTIES_URL=https://openproduct.example.com/producten/api/v1
NLPORTAL_CONFIG_VTBAPI_PROPERTIES_TOKEN=<token>
```
