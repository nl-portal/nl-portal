# Betalingen

Met Betalingen kan een inwoner of ondernemer een betaaltaak afrekenen via
[Worldline Direct](https://docs.direct.worldline-solutions.com/) (hosted checkout). Een zaakafhandelcomponent zet een
taak van het soort `ogonebetaling` klaar; NL Portal stuurt de gebruiker naar de betaalpagina van Worldline en rondt de
taak af zodra de betaling is gelukt.

## Werking

1. De gebruiker opent een betaaltaak bij [Taken](../taken.md) en kiest **Betalen**.
2. NL Portal maakt bij Worldline een hosted checkout aan voor het bedrag en het betaalkenmerk uit de taak, met het
   betaalprofiel waarvan de `psp-id` gelijk is aan `ogonebetaling.pspid` van de taak. De ordernummer (merchant
   reference) is de UUID van de taak.
3. De gebruiker betaalt op de pagina van Worldline en komt terug in NL Portal, die de status van de betaling toont.
4. Worldline meldt de geslaagde betaling via de webhook. NL Portal controleert de handtekening, het profiel en het
   bedrag, en zet de taak op `afgerond`.

Na de betaling komt de gebruiker terug op de pagina waar hij begon, als die dezelfde origin heeft als de `return-url` van
het betaalprofiel. Anders gaat hij naar de `return-url`.

Bedragen worden exact in centen omgerekend; een bedrag met meer dan twee decimalen wordt geweigerd.

## Configuratie

Alle properties staan onder `nl-portal.config.payment.direct`.

| Property | Env-variabele | Standaard | Beschrijving |
|---|---|---|---|
| `enabled` | `NLPORTAL_CONFIG_PAYMENT_DIRECT_ENABLED` | `false` | Zet betalingen aan. Vereist ook [Taken](../taken.md). |
| `properties.url` | `NLPORTAL_CONFIG_PAYMENT_DIRECT_PROPERTIES_URL` | | Basis-URL van Worldline Direct, bijvoorbeeld `https://payment.preprod.direct.worldline-solutions.com`. |
| `properties.webhook-url` | `NLPORTAL_CONFIG_PAYMENT_DIRECT_PROPERTIES_WEBHOOKURL` | | Webhook-URL die bij de checkout wordt meegegeven. Zie [Webhook](#webhook). |
| `properties.custom-template-url` | `NLPORTAL_CONFIG_PAYMENT_DIRECT_PROPERTIES_CUSTOMTEMPLATEURL` | | Eigen template (variant) voor de betaalpagina. |
| `properties.show-result-page` | `NLPORTAL_CONFIG_PAYMENT_DIRECT_PROPERTIES_SHOWRESULTPAGE` | `false` | Toont de resultaatpagina van Worldline na de betaling. |
| `properties.accept-legacy-amount-rounding` | `NLPORTAL_CONFIG_PAYMENT_DIRECT_PROPERTIES_ACCEPTLEGACYAMOUNTROUNDING` | `false` | Accepteert in de webhook ook bedragen die naar beneden zijn afgerond zoals in NL Portal 3.x. Tijdelijk, voor betalingen die tijdens een upgrade lopen. |
| `properties.ssl` | | | Optioneel client-certificaat en `trusted-certificate`. |
| `properties.configurations.<profiel>.psp-id` | `..._CONFIGURATIONS_<PROFIEL>_PSPID` | | PSPID van het Worldline-account. |
| `properties.configurations.<profiel>.api-key` | `..._CONFIGURATIONS_<PROFIEL>_APIKEY` | | API-key van het account. |
| `properties.configurations.<profiel>.api-secret` | `..._CONFIGURATIONS_<PROFIEL>_APISECRET` | | API-secret van het account. |
| `properties.configurations.<profiel>.webhook-api-key` | `..._CONFIGURATIONS_<PROFIEL>_WEBHOOKAPIKEY` | | Key-id waarmee Worldline webhooks ondertekent. |
| `properties.configurations.<profiel>.webhook-api-secret` | `..._CONFIGURATIONS_<PROFIEL>_WEBHOOKAPISECRET` | | Secret waarmee Worldline webhooks ondertekent. |
| `properties.configurations.<profiel>.return-url` | `..._CONFIGURATIONS_<PROFIEL>_RETURNURL` | | Pagina waar de gebruiker na de betaling terugkomt, als de pagina waar hij begon een andere origin heeft. |
| `properties.configurations.<profiel>.language` | `..._CONFIGURATIONS_<PROFIEL>_LANGUAGE` | `nl_NL` | Taal van de betaalpagina als de frontend er geen meegeeft. |
| `properties.configurations.<profiel>.currency` | `..._CONFIGURATIONS_<PROFIEL>_CURRENCY` | `EUR` | Valuta. |
| `properties.configurations.<profiel>.creditcard-enabled` | `..._CONFIGURATIONS_<PROFIEL>_CREDITCARDENABLED` | `false` | Staat betalen met creditcard toe. |
| `properties.configurations.<profiel>.allowed-number-of-payments` | `..._CONFIGURATIONS_<PROFIEL>_ALLOWEDNUMBEROFPAYMENTS` | `1` | Aantal toegestane betaalpogingen per checkout. |

`...` staat voor `NLPORTAL_CONFIG_PAYMENT_DIRECT_PROPERTIES`. Per Worldline-account (PSPID) maak je een profiel aan.

```shell
NLPORTAL_CONFIG_PAYMENT_DIRECT_ENABLED=true
NLPORTAL_CONFIG_PAYMENT_DIRECT_PROPERTIES_URL=https://payment.preprod.direct.worldline-solutions.com
NLPORTAL_CONFIG_PAYMENT_DIRECT_PROPERTIES_CONFIGURATIONS_BELASTINGZAKEN_PSPID=<pspid>
NLPORTAL_CONFIG_PAYMENT_DIRECT_PROPERTIES_CONFIGURATIONS_BELASTINGZAKEN_APIKEY=<api-key>
NLPORTAL_CONFIG_PAYMENT_DIRECT_PROPERTIES_CONFIGURATIONS_BELASTINGZAKEN_APISECRET=<api-secret>
NLPORTAL_CONFIG_PAYMENT_DIRECT_PROPERTIES_CONFIGURATIONS_BELASTINGZAKEN_WEBHOOKAPIKEY=<webhook-key-id>
NLPORTAL_CONFIG_PAYMENT_DIRECT_PROPERTIES_CONFIGURATIONS_BELASTINGZAKEN_WEBHOOKAPISECRET=<webhook-secret>
NLPORTAL_CONFIG_PAYMENT_DIRECT_PROPERTIES_CONFIGURATIONS_BELASTINGZAKEN_RETURNURL=https://mijn.example.nl
```

In te stellen via het [Configuration Panel](../../configuratie/configuration-panel.md), op de pagina **Payment Direct**.

### Webhook

Stel in Worldline de webhook in op `https://<backend>/api/public/payment/direct/postsale`, of geef die URL mee met
`properties.webhook-url`. Het endpoint valt onder `/api/public/**` en is dus zonder login bereikbaar; NL Portal
controleert de handtekening (`X-GCS-Signature`, `X-GCS-KeyId`) met de webhook-key en -secret van het profiel. Alleen
geslaagde betalingen (status 9) ronden een taak af.

## Voor broncode-ontwikkelaars en maatwerkimplementaties

**Modules:** `payment-direct` is de servicelaag voor Worldline Direct (afhankelijk van `core` en `graphql`). De GraphQL
en de webhook voor betaaltaken staan in `zgw:taak`, zie [Taken](../taken.md).

**GraphQL** (in `zgw:taak`, alleen als betalingen aan staan):

| Operatie | Beschrijving |
|---|---|
| `doTaakPayment(paymentRequest: {identifier, taakId, langId, returnUrl}): DirectPaymentResponse` (mutation) | Start een betaling voor een open betaaltaak en geeft de `redirectUrl` naar Worldline. `identifier` is de PSPID. |
| `getTaakPaymentStatus(identifier, hostedCheckoutId): DirectPaymentStatus!` | Status van de checkout: `SUCCESSFUL`, `REJECTED` of `STATUS_UNKNOWN`. |

**REST:** `POST /api/public/payment/direct/postsale` (webhook).

**Uitbreidingspunten** (`@ConditionalOnMissingBean`): `DirectPaymentClient`, `DirectPaymentService` (open klasse) en
`DirectPaymentWebhookService`.
