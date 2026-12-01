# Contactgegevens

Met Contactgegevens beheert een inwoner of ondernemer zijn e-mailadres en telefoonnummer in NL Portal, en ziet hij de
contactmomenten die hij met de organisatie heeft gehad. De gegevens staan in
[OpenKlant 2](https://github.com/maykinmedia/open-klant) (Klantinteracties API).

## Werking

**Contactgegevens** op de pagina Mijn gegevens (zie [Mijn gegevens](mijn-gegevens.md)): de gebruiker ziet zijn
e-mailadres en telefoonnummer en kan ze toevoegen, wijzigen of verwijderen via **Wijzigen**
(`/account/wijzig/email`, `/account/wijzig/telefoonnummer`). NL Portal slaat ze op als digitale adressen bij de partij
van de gebruiker. Heeft de gebruiker nog geen partij, dan maakt NL Portal die aan: voor een inwoner met het BSN, voor een
ondernemer met het KvK-nummer (of het vestigingsnummer).

Staat [Verificatie](integraties-en-bouwstenen/verificatie.md) aan, dan moet de gebruiker een nieuw e-mailadres of
telefoonnummer eerst bevestigen met een code.

**Contactmomenten**: op de detailpagina van een zaak toont NL Portal de klantcontacten die bij die zaak horen, als
tijdlijn. Zie [Zaken](zaken.md).

## Configuratie

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `nl-portal.config.openklant2.enabled` | `NLPORTAL_CONFIG_OPENKLANT2_ENABLED` | `false` | Zet de koppeling met OpenKlant 2 aan. |
| `nl-portal.config.openklant2.properties.klantinteracties-api-url` | `NLPORTAL_CONFIG_OPENKLANT2_PROPERTIES_KLANTINTERACTIESAPIURL` | | URL van de Klantinteracties API, bijvoorbeeld `https://openklant.example.com/klantinteracties/api/v1`. |
| `nl-portal.config.openklant2.properties.token` | `NLPORTAL_CONFIG_OPENKLANT2_PROPERTIES_TOKEN` | | Token van NL Portal in OpenKlant 2, meegestuurd als `Authorization: Token <token>`. |
| `nl-portal.config.openklant2.properties.contactgegevens-api-url` | `NLPORTAL_CONFIG_OPENKLANT2_PROPERTIES_CONTACTGEGEVENSAPIURL` | | URL van de Contactgegevens API. Wordt nog niet gebruikt. |
| `nl-portal.config.openklant2.properties.digital-adressen-referentie` | `NLPORTAL_CONFIG_OPENKLANT2_PROPERTIES_DIGITALADRESSENREFERENTIE` | | Referentie die NL Portal op nieuwe digitale adressen zet. Is hij gezet, dan toont NL Portal alleen digitale adressen met deze referentie. |
| `nl-portal.config.openklant2.properties.klant-contact-code-register.zaak` | `NLPORTAL_CONFIG_OPENKLANT2_PROPERTIES_KLANTCONTACTCODEREGISTER_ZAAK` | | Beperkt de contactmomenten bij een zaak tot onderwerpobjecten met dit coderegister. |
| `nl-portal.config.openklant2.properties.klant-contact-code-register.product` | `NLPORTAL_CONFIG_OPENKLANT2_PROPERTIES_KLANTCONTACTCODEREGISTER_PRODUCT` | | Idem voor contactmomenten bij een product. |
| `nl-portal.frontend.toggles.cases-contact-moments-enabled` | `NLPORTAL_FRONTEND_TOGGLES_CASESCONTACTMOMENTSENABLED` | `false` | Toont de contactmomenten bij een zaak. |

```shell
NLPORTAL_CONFIG_OPENKLANT2_ENABLED=true
NLPORTAL_CONFIG_OPENKLANT2_PROPERTIES_KLANTINTERACTIESAPIURL=https://openklant.example.com/klantinteracties/api/v1
NLPORTAL_CONFIG_OPENKLANT2_PROPERTIES_TOKEN=<token>
```

In te stellen via het [Configuration Panel](../configuratie/configuration-panel.md), op de pagina **OpenKlant 2**.

## Voor broncode-ontwikkelaars en maatwerkimplementaties

**Module:** `zgw:openklant`, afhankelijk van `graphql`, `portal-authentication`, `zgw:common-ground-authentication`,
`zgw:idtoken-authentication` en `zgw:verificatie`.

**GraphQL** (alleen als `nl-portal.config.openklant2.enabled` `true` is):

| Operatie | Beschrijving |
|---|---|
| `getUserDigitaleAdressen(isStandaardAdres): [DigitaleAdresResponse!]` | Digitale adressen van de gebruiker. |
| `createUserDigitaleAdres(digitaleAdresRequest)` (mutation) | Voegt een digitaal adres toe (`type`: `EMAIL`, `TELEFOONNUMMER` of `OVERIG`). Met verificatie zie [Verificatie](integraties-en-bouwstenen/verificatie.md). |
| `updateUserDigitaleAdres(digitaleAdresRequest)` (mutation) | Wijzigt een digitaal adres. |
| `deleteUserDigitaleAdres(digitaleAdresId)` (mutation) | Verwijdert een digitaal adres. |
| `findUserPartij`, `getUserPartij(partijId)` | De partij van de gebruiker. |
| `createUserPartij`, `updateUserPartij` (mutations) | Maakt of wijzigt de partij van de gebruiker. |
| `getUserKlantContacten(identificatorType, identificatorId): [OpenKlant2Klantcontact!]!` | Contactmomenten van de gebruiker, optioneel bij een zaak (`ZAAK`) of product (`PRODUCT`). |
| `getUserKlantContact(klantContactId)` | Eén contactmoment van de gebruiker. |

**Uitbreidingspunten** (`@ConditionalOnMissingBean`): `OpenKlant2KlantinteractiesClient`, `OpenKlant2Service`,
`PartijQuery`, `PartijMutation`, `DigitaleAdresQuery`, `DigitaleAdresMutation` en `KlantContactQuery`.
