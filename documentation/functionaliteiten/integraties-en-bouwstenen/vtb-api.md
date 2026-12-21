# Open VTB

{% hint style="info" %}
Beschikbaar in een toekomstige versie van NL Portal.
{% endhint %}

{% hint style="warning" %}
De koppeling met Open VTB is opt-in en nog in ontwikkeling. Standaard komen berichten uit de
[Objecten API](objecten-api.md). Open VTB gaat in een toekomstige major versie de berichten en taken uit de Objecten API
vervangen, zodra Open VTB daar volwassen genoeg voor is.
{% endhint %}

[Open VTB](https://github.com/maykinmedia/open-vtb) is een register met API's voor verzoeken, taken en berichten.

## Werking

NL Portal haalt alleen berichten uit Open VTB, zie [Berichten uit Open VTB](../berichten.md#berichten-uit-open-vtb).
Taken en verzoeken uit Open VTB worden nog niet ondersteund.

Een bijlage van een bericht verwijst met een URN naar een document in een [Documenten API](documenten-api.md):

```
urn:<organisatie>:<bron>:<documenten-api>:drc:enkelvoudiginformatieobject:uuid:<uuid>
```

Het vierde deel is de naam van een configuratie onder `nl-portal.config.documentenapis.properties.configurations`. Een
URN met een andere vorm of een onbekende naam geeft een fout bij het ophalen van het bericht.

## Configuratie

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.config.vtbapi.enabled` | `NLPORTAL_CONFIG_VTBAPI_ENABLED` | `false` | (toekomstige versie) Zet de koppeling met Open VTB aan. Vereist ook de [Documenten API](documenten-api.md). |
| `nl-portal.config.vtbapi.properties.url` | `NLPORTAL_CONFIG_VTBAPI_PROPERTIES_URL` | | (toekomstige versie) URL van Open VTB, bijvoorbeeld `https://openvtb.example.com/`. |
| `nl-portal.config.vtbapi.properties.token` | `NLPORTAL_CONFIG_VTBAPI_PROPERTIES_TOKEN` | | (toekomstige versie) Token voor Open VTB. |

```shell
NLPORTAL_CONFIG_VTBAPI_ENABLED=true
NLPORTAL_CONFIG_VTBAPI_PROPERTIES_URL=https://openvtb.example.com/
NLPORTAL_CONFIG_VTBAPI_PROPERTIES_TOKEN=<token>
```
