# Integraties en bouwstenen

Bouwstenen koppelen NL Portal aan de systemen in de datalaag en leveren diensten die meerdere functionaliteiten
gebruiken. Een bouwsteen heeft zelf meestal geen eigen scherm; de [functionaliteiten](../overzicht.md) gebruiken ze.

| Bouwsteen | Systeem | Gebruikt door |
|---|---|---|
| [Zaken API](zaken-api.md) | ZGW Zaken API (Open Zaak) | Zaken, Taken, Producten |
| [Catalogi API](catalogi-api.md) | ZGW Catalogi API (Open Zaak) | Zaken |
| [Documenten API](documenten-api.md) | ZGW Documenten API (Open Zaak, DMS) | Zaken, Taken, Berichten, Producten |
| [Besluiten API](besluiten-api.md) | ZGW Besluiten API (Open Zaak) | Zaken |
| [Objecten API](objecten-api.md) | Objecten API (Open Object) | Zaken, Taken, Berichten, Formulieren, Producten |
| [Open VTB](vtb-api.md) | Open VTB | Berichten (toekomstige versie) |
| [Betalingen](betalingen.md) | Worldline Direct | Taken |
| [Virusscan](virusscan.md) | ClamAV | Taken |
| [Verificatie](verificatie.md) | Verificatieservice | Contactgegevens |
| [Machtigingsdienst](machtigingsdienst.md) | eHerkenning (via Keycloak) | Zaken, Taken, Producten |

Zie [Connectiviteit](../../configuratie/connectiviteit.md) voor het aansluiten van een systeem en
[Module afhankelijkheden](../../configuratie/module-dependency-guide.md) voor welke bouwstenen een functionaliteit nodig
heeft.
