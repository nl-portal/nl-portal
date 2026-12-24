# Machtigingsdienst

Met de Machtigingsdienst bepaalt NL Portal wat een ondernemer ziet die met eHerkenning inlogt voor een specifieke dienst.
eHerkenning geeft in het token de dienst(en) mee waarvoor de gebruiker gemachtigd is. NL Portal koppelt elke dienst aan de
zaaktypen en taaktypen die daarbij horen, en toont alleen die zaken en taken.

## Werking

* De dienst komt uit de claim `urn:etoegang:core:ServiceUUID` van het token (één UUID of een lijst).
* NL Portal zoekt de diensten op in de configuratie en voegt hun zaaktypen en taaktypen samen.
* Een gebruiker ziet alleen zaken en taken van die typen. Een lege lijst betekent: geen beperking voor dat soort.
* Bevat de claim de `all-machtiging-uuid`, dan geldt er geen beperking.
* De beperking geldt alleen voor ondernemers (inloggen met KvK-nummer). Voor inwoners verandert er niets.
* Staat geen van de diensten uit het token in de configuratie, dan ziet de gebruiker geen zaken en taken. Gebruik
  `all-machtiging-uuid` voor een dienst die alles mag zien, of `allow-unknown-diensten` om onbekende diensten geen
  beperking te geven.
* Kan `resource-url` niet worden geladen, dan ziet elke gebruiker met een machtiging geen zaken en taken. De log bevat
  dan `Could not load json from`.
* Bij zaken van een product of thema ziet de gebruiker alleen de zaaktypen die zowel bij het product of thema horen als
  door de dienst zijn toegestaan.

{% hint style="info" %}
Beschikbaar in een toekomstige versie van NL Portal: een dienst kan ook producttypen beperken. De ondernemer ziet dan
alleen producten, thema's en hoofdthema's van die producttypen (zie [Producten](../producten.md)). Staat geen
van de diensten uit het token in de configuratie, dan ziet de ondernemer geen producten en thema's.
{% endhint %}

Het token komt van Keycloak; zie [Keycloak](../../configuratie/keycloak.md) voor het doorgeven van de claims.

## Configuratie

De properties staan onder `nl-portal.authentication.machtingsdienst` (met de schrijfwijze *machting*).

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `resource-url` | `NLPORTAL_AUTHENTICATION_MACHTINGSDIENST_RESOURCEURL` | | Locatie van een JSON-bestand met de diensten, bijvoorbeeld `file:/config/machtigingsdiensten.json` of `classpath:machtigingsdiensten.json`. |
| `all-machtiging-uuid` | `NLPORTAL_AUTHENTICATION_MACHTINGSDIENST_ALLMACHTIGINGUUID` | | UUID van de dienst die alles mag zien. |
| `allow-unknown-diensten` | `NLPORTAL_AUTHENTICATION_MACHTINGSDIENST_ALLOWUNKNOWNDIENSTEN` | `false` | Bij `true` geldt geen beperking voor een gebruiker van wie geen enkele dienst uit het token in de configuratie staat (het gedrag van vóór 4.0.2). Geldt niet als `resource-url` niet kan worden geladen. |
| `configurations` | `NLPORTAL_AUTHENTICATION_MACHTINGSDIENST_CONFIGURATIONS_<n>_...` | leeg | (toekomstige versie) Diensten direct in de configuratie, als alternatief voor `resource-url`. Worden samengevoegd met de diensten uit `resource-url`. |

Een dienst heeft de velden `uuid`, `naam`, `zaakTypes` (UUID's van zaaktypen) en `taakTypes` (waarden van het veld
`eigenaar` van een taak, zie [Taken](../taken.md)). In een toekomstige versie
komt daar `productTypes` (UUID's van producttypen) bij.

Het JSON-bestand voor `resource-url`:

```json
[
    {
        "uuid": "0781d1a1-0000-0000-0000-000000000001",
        "naam": "Vergunningen",
        "zaakTypes": ["744ca059-f412-49d4-8963-5800e4afd486"],
        "taakTypes": ["RMWA"]
    }
]
```

{% hint style="info" %}
Beschikbaar in een toekomstige versie van NL Portal: diensten direct in de configuratie.

```yaml
nl-portal:
    authentication:
        machtingsdienst:
            configurations:
                - uuid: 0781d1a1-0000-0000-0000-000000000001
                  naam: Vergunningen
                  zaak-types:
                      - 744ca059-f412-49d4-8963-5800e4afd486
                  product-types:
                      - dee273e9-0000-0000-0000-000000000001
```
{% endhint %}

Niet in te stellen via het [Configuration Panel](../../configuratie/configuration-panel.md).

## Voor broncode-ontwikkelaars en maatwerkimplementaties

**Module:** `zgw:common-ground-authentication`, afhankelijk van `core` en `portal-authentication`. Deze module zet het
token van de gebruiker om naar een authenticatie:

| Claim in het token | Authenticatie |
|---|---|
| `aanvrager.bsn` (of `bsn`) | Inwoner (`BurgerAuthentication`) |
| `aanvrager.kvk` (of `kvk`), eventueel met `vestigingsnummer` | Ondernemer (`BedrijfAuthentication`) |
| `aanvrager.sub` | Medewerker of andere Keycloak-gebruiker |
| `gemachtigde.bsn`, `gemachtigde.kvk` | Iemand die namens de aanvrager handelt |

Zie [Authenticatie en autorisatie](../../over-nl-portal/architectuur/authentication-en-authorization.md). De beslissing
zit in `AuthenticationMachtigingsDienstService`; zaken, taken en producten gebruiken die bij het ophalen.

De module `portal-authentication` levert de generieke omzetting van een token met alleen `sub`, en
`zgw:idtoken-authentication` maakt de JWT-tokens (HS256) waarmee NL Portal zich bij de ZGW API's aanmeldt.
