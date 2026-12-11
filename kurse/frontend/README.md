# Kurse – Frontend

Single-Page-Application für die Kursverwaltung: Kursliste mit Filter, Kurs anlegen, Detailansicht mit Teilnehmern, Ändern, Löschen, Ein- und Austragen.

Angelegt aus Adam Biens Template [bce.design](https://github.com/AdamBien/bce.design): Web Components, lit-html, `reduction.js` als Store, Routing mit Navigation API und URLPattern. Kein Build-System, keine Frameworks.

Die Spezifikation der Business Component `course` liegt in [`app/src/course/package-info.md`](app/src/course/package-info.md).

## Starten

Das Backend muss laufen (`cd ../service && ./mvnw quarkus:dev`, Port 8080; CORS ist für `http://localhost:3000` und `http://127.0.0.1:3000` freigeschaltet). Dann `app/src` mit einem statischen Server mit `index.html`-Fallback auf Port 3000 ausliefern:

```bash
cd app/src
zws --single        # oder: npx serve --single --listen 3000 .
```

Die Adresse des Backends steht in `app/src/app.config.js`.

## Design

Das Designkonzept steht in [DESIGN.md](DESIGN.md), die Tokens in [`app/src/tokens.css`](app/src/tokens.css), alle Styles in einer Datei [`app/src/style.css`](app/src/style.css) (Cascade Layers, Nesting, Container Queries, `:has()`). Schriften: Instrument Sans und JetBrains Mono (SIL OFL), vendort mit `./update-fonts.sh`. Icons sind eigene Inline-SVGs in [`Icons.js`](app/src/course/boundary/Icons.js). Hell, Dunkel oder System wählt der Schalter in der Seitenleiste (`theme.js`); Tastenkürzel <kbd>N</kbd> öffnet „Neuer Kurs“.

## Testen

```bash
cd ../service && ./mvnw package   # einmalig: Backend-Jar für die Tests bauen
cd ../frontend/tests
npm install
npx playwright install
npm test                           # startet Backend (Jar) und Frontend (jwebserver aus dem JDK), falls sie nicht laufen
npm run report                     # HTML-Report: tests/playwright-report/index.html
```

Die Tests löschen die Kurse, die sie anlegen. WebKit läuft mit `prefers-reduced-motion`, weil Playwrights WebKit-Build für Windows bei View Transitions abstürzt.
