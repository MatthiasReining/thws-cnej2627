# Kurse

Beispielprojekt für die THWS (Cloud Native Enterprise Java, WS 2026/2027): verwaltet FWPM und Hauptfächer und die Studenten, die in einem Kurs eingeschrieben sind.

Angelegt aus Adam Biens Template [quarkus-microprofile](https://github.com/AdamBien/quarkus-microprofile) und spec-driven nach [/sbce](https://sbce.space) aufgebaut: Die Spezifikation der Business Component `course` liegt in [`package-info.java`](service/src/main/java/de/thws/kurse/course/package-info.java).

## Was wir gemacht haben

1. **Backend angelegt** — Template `quarkus-microprofile` geklont, Paket `de.thws.kurse`, Beispiel `greetings` entfernt.
2. **Spec geschrieben** (`/sbce new course`) — 8 Operationen, 36 EARS-Anforderungen, Entscheidungen D1–D3 (Löschen nimmt Teilnehmer mit, Typ unveränderlich, Teilnehmer lokal gespeichert).
3. **Backend umgesetzt** (`/sbce apply course`) — BCE mit `CoursesResource` (JAX-RS, JSON-P), `Courses` (In-Memory-Control), Entities `Course`, `CourseType`, `Participant`. 36 Unit-Tests (je eine Zeile pro `Rn.m`) und 10 Systemtests per MicroProfile REST Client, alle grün; HTML-Testreports bei `./mvnw verify`.
4. **Frontend angelegt** — Template [bce.design](https://github.com/AdamBien/bce.design): Web Components, lit-html, `reduction.js`, Routing mit Navigation API; eigene Spec mit 23 Anforderungen, 69 Playwright-Tests (Chromium, Firefox, WebKit) gegen das echte Backend. CORS im Backend für Port 3000 freigeschaltet.
5. **UI-Redesign** — eigenes Designsystem ([DESIGN.md](frontend/DESIGN.md)): Tokens, Dark/Light-Mode, Instrument Sans + JetBrains Mono, Inline-SVG-Icons, Kennzahlen, `<meter>` für die Auslastung, Live-Vorschau, Lade-/Leer-/Fehler-/Erfolgszustände, responsive per Container Queries — ohne neue Frameworks oder Build-Schritt.

Leitsatz: *Keep the architecture simple, not the user experience.*

## Starten

```bash
cd service && ./mvnw quarkus:dev          # Backend auf http://localhost:8080
cd frontend/app/src && zws --single       # Frontend auf http://localhost:3000
```

## Conventions

- Kürzel (Kursidentität) ist unveränderlich; Matrikelnummer hat genau 7 Ziffern.
- Persistenz zunächst in-memory.

## Getting Started

See [AGENTS.md](AGENTS.md#build--test) for build, dev mode, and system test instructions.

## Modules

- [service](service/README.md) - Quarkus application module with BCE structure
- [service-st](service-st/README.md) - System tests for the service module
- [frontend](frontend/README.md) - Web-Components-Frontend (bce.design) mit Playwright-Tests

## [/sbce](https://sbce.space) Quickstart

Spec-driven BCE 👉 [sbce.space](https://sbce.space): one capability spec ≡ one business component. The spec lives in the BC's `package-info.java` and is the boundary contract; a green test run is the only definition of done. The `/sbce` skill and its companions are installed from 👉 [airails.dev](https://airails.dev).

```
/sbce new "let a customer check out a cart"         # intent-level (PM/BA or dev): proposes the BC carving, confirm first
/sbce new checkout                                  # structure-level (dev): the BC is already decided — authors the spec, scaffolds boundary/control/entity
/sbce apply checkout                                # converge: close the spec-vs-code gap until the test loop is green
```

- `new` writes the spec (boundary ops + [EARS](https://alistairmavin.com/ears/) requirements) — no business code yet.
- `apply` is idempotent: each boundary op becomes a boundary method, each requirement id (`R1.1`, …) a traceable test; code drift without a spec counterpart is surfaced, never absorbed.
