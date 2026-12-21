# Module afhankelijkheden

Overzicht van welke NL Portal modules geconfigureerd moeten zijn per feature.

> **Let op:** Dit overzicht is gebaseerd op de laatst beschikbare major/minor release en geldt voor de standaard NL Portal app-configuratie. Eigen implementaties kunnen andere frontend-vereisten hebben, maar backend module-afhankelijkheden (zoals taak → objectenapi) blijven van toepassing.

## Afhankelijkheidsgrafiek

```mermaid
flowchart TB
    subgraph features["Features"]
        zaken["Zaken"]
        taken["Taken"]
        berichten["Berichten"]
        account["Account"]
        producten["Producten"]
        betalingen["Betalingen"]
    end

    subgraph modules["Modules"]
        zakenapi["zakenapi"]
        catalogiapi["catalogiapi"]
        documentenapis["documentenapis"]
        objectenapi["objectenapi"]
        taak["taak"]
        berichtenmod["berichten"]
        vtbapi["openvtb"]
        openklant2["openklant2"]
        haalcentraal2["haalcentraal2"]
        openproduct["openproduct"]
        paymentdirect["payment.direct"]
    end

    zaken --> zakenapi
    zaken --> catalogiapi
    zaken --> documentenapis
    zaken --> objectenapi
    zaken --> taak
    zaken -.->|"cases-contact-moments-enabled"| openklant2
    
    taken --> objectenapi
    taken --> taak
    taken --> documentenapis
    
    berichten --> objectenapi
    berichten --> berichtenmod
    berichten --> vtbapi
    berichten --> documentenapis
    
    account --> haalcentraal2
    account --> openklant2

    producten --> openproduct
    producten --> objectenapi
    producten --> taak
    producten --> zakenapi
    producten --> documentenapis

    betalingen --> taak
    betalingen --> paymentdirect
```

## Afhankelijkheidsmatrix

| Feature | zakenapi | catalogiapi | documentenapis | objectenapi | taak | berichten | openklant2 | haalcentraal2 | openproduct | payment.direct |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| Zaken | ✓ | ✓ | ✓ | ✓ | ✓ | | ¹ | | | |
| Taken | | | ✓ | ✓ | ✓ | | | | | |
| Berichten | | | ✓ | ✓ | | ✓ | | | | |
| Account | | | | | | | ✓ | ✓ | | |
| Producten | ✓ | | ✓ | ✓ | ✓ | | | | ✓ | |
| Betalingen | | | | ✓ | ✓ | | | | | ✓ |

¹ Alleen vereist als `nl-portal.frontend.toggles.cases-contact-moments-enabled` aan staat

Account is de pagina [Mijn gegevens](../functionaliteiten/mijn-gegevens.md). Een ondernemer heeft daarvoor `haalcentraal.hr` nodig in plaats van `haalcentraal2`.
