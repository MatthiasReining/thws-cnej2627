# Kurse — Design System

## Overview

**Kurse** verwaltet FWPM und Hauptfächer der THWS. Die Oberfläche soll wirken wie ein modernes Entwickler-Werkzeug: ruhig, präzise, schnell — und sie soll beweisen, dass dafür keine Frontend-Architektur nötig ist. Alles entsteht aus Web-Standards: Custom Elements, lit-html, ein Stylesheet auf Design Tokens.

Leitsatz: **Keep the architecture simple, not the user experience.**

Die Identität entsteht aus drei Dingen, nicht aus Dekoration:

1. **Typografie mit zwei Stimmen** — eine klare Grotesk für Sprache, eine Monospace für alles, was ein Rechner erzeugt oder prüft (Kürzel, Matrikelnummern, Zahlen).
2. **Ein Signalton** — ein warmes Orange, sparsam eingesetzt: Hauptaktion, Fokus, Auslastung, aktive Navigation.
3. **Daten als Gestaltung** — Kennzahlen, Auslastungsbalken und Typ-Markierungen tragen die Seite; Rahmen, Karten und Verläufe treten zurück.

## Colors

Alle Farben sind `oklch()`-Tokens auf `:root`. Das dunkle Schema ist eine zweite Belegung derselben Rollen unter `:root[data-theme="dark"]` — Komponenten kennen nur Rollen, nie Werte. `theme.js` setzt `data-theme` aus der Wahl des Nutzers (System, Hell, Dunkel) vor dem ersten Rendern; `light-dark()` wäre eleganter, ist aber erst Newly Available. Zustandsfarben (Hover, gedrückt, Flächen-Tönungen) werden mit `color-mix()` aus der Basisfarbe abgeleitet, nicht von Hand gewählt.

- **Canvas / Surface / Raised:** kühle, leicht bläuliche Neutraltöne. Light: fast weißer Canvas, weiße Flächen. Dark: tiefes Blau-Schwarz statt reinem Schwarz, Flächen eine Stufe heller.
- **Ink / Muted / Faint:** drei Textstufen für Hierarchie ohne zusätzliche Schriftgrößen.
- **Line:** Haarlinien (1px) trennen Bereiche; sie ersetzen Karten und Schatten.
- **Accent — „Signal“ (Orange, oklch 0.70 0.18 45):** Primärbutton, Fokusring, aktiver Navigationspunkt, Auslastung. Text auf Orange ist dunkle Tinte, nicht Weiß (WCAG AA).
- **Typfarben:** FWPM violett, Hauptfach petrol — nur als kleiner Punkt oder Text, nie als Fläche.
- **Status:** Erfolg grün, Warnung bernstein, Gefahr rot — jeweils als Text auf einer 12–16 % getönten Fläche.

## Typography

- **Instrument Sans** (variabel, 400–700) für die Oberfläche.
- **JetBrains Mono** (variabel) für Kürzel, Matrikelnummern, Kennzahlen und Tastaturkürzel — die Schrift, die Studierende aus ihrer IDE kennen.
- Beide Schriften liegen als je eine `woff2`-Datei in `app/src/fonts` (SIL Open Font License), aktualisiert mit `update-fonts.sh` — wie lit-html ein vendorter Baustein, kein Paketmanager.
- Skala: 12 / 13 / 14 / 16 / 20 / 28 px; die Seitenüberschrift skaliert fluide mit `clamp()`. Zahlen sind tabellarisch (`font-variant-numeric: tabular-nums`).
- Überschriften sind klein und kräftig, nicht groß und laut. Hierarchie entsteht über Gewicht, Farbe und Abstand.

## Layout

- **Desktop:** feste Seitenleiste (Marke, Navigation, Darstellung) und ein Inhaltsbereich mit maximal 72 rem Breite.
- **Tablet / Smartphone:** die Seitenleiste wird zur oberen Leiste; Tabellen werden zu zweizeiligen Zeilen. Umgeschaltet wird mit Container Queries auf dem `body`, nicht mit Media Queries.
- Abstände folgen einem 4-px-Raster (4, 8, 12, 16, 24, 32, 48, 64).
- Jede Ansicht hat denselben Kopf: Rücksprung oder Eyebrow, Überschrift, ein Satz Beschreibung, rechts die eine Hauptaktion.

## Elevation & Shapes

- Flach. Tiefe nur dort, wo etwas über dem Inhalt schwebt: Dialog und Toast bekommen einen weichen Schatten.
- Radien: 6 px für Controls, 10 px für Panels und Dialoge, Kreis nur für Avatare und Punkte. Keine Pillen.

## Motion

- Kurz und funktional: 120–220 ms, `ease-out`. Bewegung erklärt einen Zustandswechsel, sie dekoriert nicht.
- Routenwechsel per View Transitions API (Cross-Fade, Newly Available — ohne Unterstützung wechselt die Ansicht sofort). Dialog, Toast, Zeilen und Meldungen erscheinen mit kurzen `@keyframes`-Animationen (Widely Available).
- `prefers-reduced-motion: reduce` schaltet alle Animationen ab.

## Components

Native Elemente zuerst: `button`, `a`, `input`, `fieldset`, `dialog`, `meter`, `dl`.

- **Primärbutton:** Orange, dunkle Tinte, 36 px hoch. Eine Hauptaktion pro Ansicht.
- **Sekundärbutton:** Fläche, Haarlinie; **Gefahr-Button:** roter Text, rote Tönung bei Hover.
- **Segmented Control:** Radiobuttons in einem `fieldset` — für Typfilter, Typauswahl und Darstellung.
- **Kursliste:** Tabelle mit ARIA-Rollen auf einem CSS Grid, damit sie auf schmalen Bildschirmen umbrechen kann. Die ganze Zeile ist klickbar, der Link liegt auf dem Kürzel.
- **Auslastung:** natives `<meter>` mit `low`/`high`/`optimum` — der Browser wählt Farbe nach Füllstand (frei → Signal, fast voll → Warnung, voll → Gefahr).
- **Kennzahlen:** große Monospace-Zahl, kleine Beschriftung, durch Haarlinien getrennt.
- **Zustände:** Laden (Skeleton-Zeilen), Leer (Icon, Satz, Aktion), Fehler (`role="alert"`, Wiederholen), Erfolg (Toast, `role="status"`).
- **Icons:** eigene Inline-SVGs, 24er-Raster, 1.75 px Strich, `currentColor` — keine Icon-Font, keine Emojis.

## Do's and Don'ts

- Do: jede Farbe, jeder Abstand, jeder Radius kommt aus einem Token.
- Do: Orange nur für die eine Hauptaktion und Signale.
- Do: Monospace für alles Maschinelle, Grotesk für alles Sprachliche.
- Do: WCAG AA in beiden Schemata, sichtbarer `:focus-visible`-Ring.
- Don't: Verläufe, Glas-Effekte, verschachtelte Karten, Badges ohne Information, riesige Überschriften.
- Don't: Animationen ohne Zustandswechsel.
- Don't: ein CSS-Framework, einen Präprozessor oder einen Build-Schritt.
