# Kurse (Frontend)
> Zeigt die Kurse der THWS im Browser an und lässt einen Nutzer Kurse und Teilnehmer über das Backend `kurse/service` verwalten.

## Components
- `course` ruft das Backend `kurse/service` (REST, Pfad `/courses`) auf. Das Backend ist die einzige Quelle der Kursdaten.

## Ubiquitous language
Die Begriffe Kurs, Kürzel, FWPM, Hauptfach, Kapazität, Teilnehmer, Matrikelnummer und Teilnehmerzahl haben die Bedeutung aus der Systemdoku des Backends (`service/src/main/java/de/thws/kurse/package-info.java`).
- Meldung des Backends — der Text, mit dem das Backend eine Anfrage ablehnt.

## Decisions
- D1 — Das Frontend speichert keine Kursdaten im Browser. _(why: das Backend ist die einzige Quelle der Kursdaten; rejected: localStorage-Persistenz aus dem Template)_
- D2 — Das Frontend läuft auf einem eigenen Server und ruft das Backend über CORS auf. _(why: Frontend und Backend bleiben getrennt auslieferbar; rejected: Auslieferung des Frontends durch Quarkus)_

## Stack
`web-components` (bce.design, lit-html, reduction.js), Wurzel `app/src`, Backend-Adresse in `app.config.js`.
