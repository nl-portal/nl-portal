# Overzicht

NL Portal heeft veel functionaliteiten out of the box en is modulair uitbreidbaar. Alle functionaliteiten zijn optioneel
en worden per module aan- of uitgezet. Welke modules een functionaliteit nodig heeft, staat bij
[Module afhankelijkheden](../configuratie/module-dependency-guide.md).

## Functionaliteiten

| Functionaliteit | Wat de inwoner of ondernemer ziet |
|---|---|
| [Zaken](zaken.md) | Lopende en afgeronde zaken, met status (track & trace), documenten en besluiten. |
| [Taken](taken.md) | Taken van de organisatie: formulieren invullen, documenten uploaden, betalen. |
| [Berichten](berichten.md) | Berichten van de organisatie, met bijlagen. |
| [Producten](producten.md) | Producten per thema, met acties zoals verlengen of opzeggen. |
| [Formulieren](formulieren.md) | Form.io-formulieren bij taken. |
| [Mijn gegevens](mijn-gegevens.md) | Gegevens uit de BRP of het Handelsregister. |
| [Contactgegevens](contactgegevens.md) | E-mailadres en telefoonnummer beheren, contactmomenten bij zaken. |

De koppelingen met de systemen in de datalaag staan bij [Integraties en bouwstenen](integraties-en-bouwstenen/README.md).

### Beveiligde omgeving

Bezoekers loggen in een beveiligde omgeving in om hun gegevens in te zien. NL Portal gebruikt Keycloak als access
management service, gekoppeld aan bijvoorbeeld DigiD, eHerkenning of ADFS. Zie
[Authenticatie en autorisatie](../over-nl-portal/architectuur/authentication-en-authorization.md) en
[Keycloak](../configuratie/keycloak.md).

### Profielpagina

De profielpagina toont de gegevens uit de basisregistraties via Haal Centraal. Zie [Mijn gegevens](mijn-gegevens.md).

![profiel.png](img/profiel.png)

### Zaakinformatie

Binnen NL Portal draait alles om zaken. NL Portal toont de zaakinformatie van een gebruiker realtime, met de status van de
zaak. Zo weet de gebruiker altijd waar hij aan toe is en hoeft hij niet te bellen. Zie [Zaken](zaken.md).

### Veilige bestandsuitwisseling

In NL Portal wisselt de organisatie veilig bestanden uit met de klant: documenten bij zaken, besluiten, berichten en
producten, en uploads in taakformulieren. Een upload wordt gekoppeld aan de juiste taak en voorzien van de nodige
metadata. Zie [Documenten API](integraties-en-bouwstenen/documenten-api.md) en
[Virusscan](integraties-en-bouwstenen/virusscan.md).

### Design system

NL Portal gebruikt NL Design System in de frontend. Daarin zijn de technische voorbereidingen voor de
toegankelijkheidsrichtlijnen (WCAG) al getroffen. De portal is eenvoudig in de eigen huisstijl te zetten met design
tokens; zie [Eigen vormgeving](../configuratie/eigen-vormgeving.md).

![dhams](img/dhams.png)

## Frontend-instellingen

De frontend haalt zijn instellingen op bij de backend, via `GET /api/public/frontend`. Ze worden gezet onder
`nl-portal.frontend` (env `NLPORTAL_FRONTEND_*`). Zie [Frontend-features](../configuratie/frontend-features.md).
