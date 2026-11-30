# Verificatie

Met de module Verificatie controleert NL Portal of een inwoner of ondernemer echt toegang heeft tot het telefoonnummer
of e-mailadres dat hij als contactgegeven opgeeft. Bij het toevoegen van een digitaal adres stuurt een
externe verificatieservice een code naar dat adres. Pas als de gebruiker de juiste code invult, slaat NL Portal het
adres op in OpenKlant 2, met de datum van verificatie (`verificatieDatum`).

De module werkt samen met [Contactgegevens](../contactgegevens.md) (digitale adressen in OpenKlant 2). Zonder OpenKlant 2
heeft verificatie geen effect.

## Werking

1. De gebruiker voegt op de pagina Mijn gegevens een telefoonnummer of e-mailadres toe.
2. Valt het type onder `types-need-verification`, dan vraagt de backend bij de verificatieservice een code aan voor dat
   adres. Het adres wordt nog niet opgeslagen; de frontend toont een invulveld voor de code.
3. De gebruiker vult de code in. De backend laat de code controleren door de verificatieservice.
4. Is de code juist, dan wordt het adres opgeslagen in OpenKlant 2 met als `verificatieDatum` de datum van vandaag. Is de
   code onjuist, dan wordt het adres niet opgeslagen en toont de frontend een foutmelding; de gebruiker kan een nieuwe
   code aanvragen.

De `verificatieDatum` wordt altijd door de backend gezet en kan niet door de frontend worden meegestuurd.

Heeft een opgeslagen e-mailadres nog geen `verificatieDatum` terwijl verificatie voor e-mail aan staat, dan toont de
overzichtspagina een melding met een link om het adres te verifiëren.

## Configuratie

De module staat standaard uit. Alle properties staan onder `nl-portal.config.verificatie`. Environment variabelen
volgen de Spring Boot relaxed binding, zie de [Deployment guide](../../configuratie/deployment-guide.md).

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `enabled` | `NLPORTAL_CONFIG_VERIFICATIE_ENABLED` | `false` | Zet de module aan. |
| `properties.url` | `NLPORTAL_CONFIG_VERIFICATIE_PROPERTIES_URL` | geen | Basis-URL van de verificatieservice. Verplicht als de module aan staat. |
| `properties.client-id` | `NLPORTAL_CONFIG_VERIFICATIE_PROPERTIES_CLIENTID` | geen | Client-id voor het JWT-token naar de verificatieservice. |
| `properties.secret` | `NLPORTAL_CONFIG_VERIFICATIE_PROPERTIES_SECRET` | geen | Secret voor het JWT-token naar de verificatieservice. |
| `properties.api-key` | `NLPORTAL_CONFIG_VERIFICATIE_PROPERTIES_APIKEY` | geen | API-key die bij het aanvragen van een code wordt meegestuurd. |
| `properties.template-id-phone-number` | `NLPORTAL_CONFIG_VERIFICATIE_PROPERTIES_TEMPLATEIDPHONENUMBER` | geen | Template voor het bericht met de code naar een telefoonnummer. |
| `properties.template-id-email` | `NLPORTAL_CONFIG_VERIFICATIE_PROPERTIES_TEMPLATEIDEMAIL` | geen | Template voor het bericht met de code naar een e-mailadres. |
| `properties.types-need-verification` | `NLPORTAL_CONFIG_VERIFICATIE_PROPERTIES_TYPESNEEDVERIFICATION` | leeg | Typen digitaal adres die geverifieerd moeten worden: `TELEFOONNUMMER`, `EMAIL`. Kommagescheiden als env-variabele. |
| `properties.ssl` | | geen | Optioneel client-certificaat (`key.cert-chain`, `key.key`, `key.key-password`) en `trusted-certificate` voor de verbinding met de verificatieservice. |

Zijn `client-id` en `secret` allebei gezet, dan stuurt NL Portal een JWT-token mee in de `Authorization`-header, op
dezelfde manier als bij de ZGW API's. Laat je ze leeg, dan gaat er geen `Authorization`-header mee.

Een type dat niet in `types-need-verification` staat, wordt zonder verificatie opgeslagen, ook als de module aan staat.

### Voorbeeld

```yaml
nl-portal:
    config:
        verificatie:
            enabled: true
            properties:
                url: https://verificatie.example.com
                client-id: nl-portal
                secret: <secret>
                api-key: <api-key>
                template-id-phone-number: <template-id-sms>
                template-id-email: <template-id-email>
                types-need-verification:
                    - EMAIL
                    - TELEFOONNUMMER
```

Of met environment variabelen:

```shell
NLPORTAL_CONFIG_VERIFICATIE_ENABLED=true
NLPORTAL_CONFIG_VERIFICATIE_PROPERTIES_URL=https://verificatie.example.com
NLPORTAL_CONFIG_VERIFICATIE_PROPERTIES_CLIENTID=nl-portal
NLPORTAL_CONFIG_VERIFICATIE_PROPERTIES_SECRET=<secret>
NLPORTAL_CONFIG_VERIFICATIE_PROPERTIES_APIKEY=<api-key>
NLPORTAL_CONFIG_VERIFICATIE_PROPERTIES_TEMPLATEIDPHONENUMBER=<template-id-sms>
NLPORTAL_CONFIG_VERIFICATIE_PROPERTIES_TEMPLATEIDEMAIL=<template-id-email>
NLPORTAL_CONFIG_VERIFICATIE_PROPERTIES_TYPESNEEDVERIFICATION=EMAIL,TELEFOONNUMMER
```

In te stellen via het [Configuration Panel](../../configuratie/configuration-panel.md), op de pagina **Verificatie**.
Waarden uit het Configuration Panel hebben voorrang op environment variabelen.

## Voor broncode-ontwikkelaars en maatwerkimplementaties

**Module:** `zgw:verificatie`, afhankelijk van `graphql`, `portal-authentication`, `zgw:common-ground-authentication`
en `zgw:idtoken-authentication`. De module `zgw:openklant` gebruikt hem bij het opslaan van digitale adressen.

**Uitbreidingspunten** (`@ConditionalOnMissingBean`, alleen als de module aan staat): `VerificatieClient` en
`VerificatieService`.

### Verificatieservice

NL Portal verstuurt zelf geen codes. De verificatieservice maakt de code aan, verstuurt die via het ingestelde template
en controleert de code. NL Portal roept twee endpoints aan, relatief aan `properties.url`:

**Code aanvragen:** `POST /api/verification-requests`

```json
{
    "email": "inwoner@example.com",
    "phoneNumber": null,
    "reference": "<uuid van het digitaal adres>",
    "apiKey": "<api-key>",
    "templateId": "<template-id-email>"
}
```

Antwoord: `{ "success": true }`

**Code controleren:** `POST /api/verification-requests/verify`

```json
{
    "code": "123456",
    "email": "inwoner@example.com",
    "phoneNumber": null,
    "reference": "<uuid van het digitaal adres>"
}
```

Antwoord: `{ "verified": true, "verifiedOn": "2026-11-30T12:00:00+01:00" }`

Velden zonder waarde worden niet meegestuurd. Afhankelijk van het type wordt `email` of `phoneNumber` gevuld.

### GraphQL

| Operatie | Beschikbaar | Beschrijving |
|---|---|---|
| `verificatieConfig` (query) | altijd | Geeft `enabled` en `typesNeedVerification` terug. |
| `createVerificatie` (mutation) | als de module aan staat | Vraagt een code aan voor een adres. |
| `verifyVerificatie` (mutation) | als de module aan staat | Controleert een code voor een adres. |

Bij digitale adressen geeft OpenKlant 2 daarnaast `verificatieDatum`, `verificatieNeeded` en `verificatieCodeVerified`
terug in `DigitaleAdresResponse`, en accepteert `DigitaleAdresRequestInput` een `verificatieCode`.
