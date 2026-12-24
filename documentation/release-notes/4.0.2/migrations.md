# Migratie-instructies NL-Portal 4.0.2

Alleen nodig als `resource-url` is ingesteld en ondernemers met een dienst die niet in het JSON-bestand staat alles moeten kunnen zien:

* neem die dienst op in het JSON-bestand, of
* stel `all-machtiging-uuid` in op die dienst, of
* stel `allow-unknown-diensten` in op `true` om het oude gedrag te behouden.

Controleer na de upgrade de log op `Could not load json from`: dan kon het JSON-bestand niet worden geladen en ziet geen enkele ondernemer met een machtiging zaken of taken.
