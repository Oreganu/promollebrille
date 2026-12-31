# Pegel

Lokale Android-App (Kotlin, Jetpack Compose, Material 3, Room & DataStore) zum Eintragen von Drinks und Abschätzen des Promilleverlaufs — komplett offline und ohne Anmeldung.

## Funktionen

- **Live-Promillewert & Peak-Prognose:** Erweiterte Watson-Formel (Gewicht, Größe, Geschlecht, Alter) mit zeitabhängiger Resorptionskinetik nach Magenfüllung (`Leer`, `Normal`, `Voll`).
- **Interaktiver Promille-Graph:** Kurvenverlauf mit gestrichelter `0,5 ‰`-Grenze, „Jetzt“-Linie, Peak-Markierung, Drink-Punkten und Touch-Scrubbing zum Ablesen jeder Uhrzeit.
- **Meilensteine:** Zeigt rechnerische Zeiten für `0,5 ‰` und `0,0 ‰` inklusive Restdauer.
- **Schnellauswahl & Favoriten:** Voreinstellungen für *Bier, Wein, Shot, Longdrink* sowie eigene speicherbare Favoriten.
- **Verlauf, Statistik & Kosten:** Automatische Abend-Gruppierung, 7-Tage-Balkendiagramm (*Drinks*, *Kosten*, *Peak*) und Abendkosten.
- **Lokale Benachrichtigungen:** Optionale Hinweise bei rechnerisch ca. `0,5 ‰` und `0,0 ‰`, die nach einem Handy-Neustart per `BOOT_COMPLETED` neu eingeplant werden.

## Wichtiger Hinweis

Alle Werte sind ausschließlich **unverbindliche Schätzungen** (Standard-Abbaurate konservativ `0,10 ‰/h`, einstellbar `0,08–0,15 ‰/h`) und ersetzen **keinen Atemalkoholtest**. Führe unter Alkoholeinfluss niemals ein Fahrzeug.

## APK über GitHub Actions bauen

1. Unter **Actions → Build APK** läuft automatisch `./gradlew :app:testDebugUnitTest` und anschließend `:app:assembleDebug`.
2. Die fertige Datei liegt unter **Artifacts → Pegel-APK** (`app-debug.apk`).
3. **Stabile Updates ohne Datenverlust:** Lege optional den Base64-codierten `debug.keystore` als GitHub Secret `DEBUG_KEYSTORE_BASE64` an (der Workflow nutzt ihn vorrangig vor `debug.keystore.base64` im Repo).
