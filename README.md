# Phantom's Minigames 0.1.0 (Fabric 1.21.11)

## Sestavení
Potřeba: JDK 21 a Gradle 9.2.1. Ve složce projektu spusť `gradle build`.
Mod bude v `build/libs/` (soubor bez `-sources`). Vlož ho do `mods/` spolu s Fabric API.

Bez instalace: nahraj obsah složky (i skrytou `.github`) do repozitáře na GitHubu,
otevři Actions -> build a stáhni artefakt `mod`.

## Ovládání
Pravý Shift otevře menu. Vyber hru, spusť lobby, v záložce Hráči a boti přidej boty.
"Test chat" napodobuje zprávu diváka (`!join Jmeno`).

## Stav
- Herní logika otestovaná (test/CoreTest.java).
- Minecraft část zatím NEBYLA zkompilovaná ani vyzkoušená ve hře.
- TikTok, Twitch a YouTube zatím nejsou připojené; diváci ze streamu se nepřihlásí.
- Arény jsou 2D pohled shora v menu, ne 3D svět.
