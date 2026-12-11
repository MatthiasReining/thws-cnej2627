# Course
> Zeigt FWPM und Hauptfächer mit ihren Teilnehmern an und lässt einen Nutzer Kurse und Teilnehmer verwalten.

## Boundary
- `list-courses` — die Kursliste anzeigen
- `filter-courses` — die Kursliste nach Typ filtern
- `create-course` — einen Kurs über ein Formular anlegen
- `show-course` — die Detailansicht eines Kurses mit seinen Teilnehmern anzeigen
- `update-course` — Titel oder Kapazität eines Kurses ändern
- `delete-course` — einen Kurs nach Bestätigung löschen
- `enroll-student` — einen Studenten in einen Kurs einschreiben
- `withdraw-student` — einen Teilnehmer aus einem Kurs austragen

## Requirements
### R1: Kursliste anzeigen
- R1.1 — Wenn ein Nutzer die Kursliste öffnet, soll die BC jeden Kurs mit Kürzel, Titel, Typ, Kapazität und Teilnehmerzahl anzeigen.
- R1.2 — Während kein Kurs existiert, soll die BC den Hinweis „Keine Kurse vorhanden“ anzeigen.
- R1.3 — Falls das Backend nicht erreichbar ist, dann soll die BC eine Fehlermeldung anzeigen.

### R2: Kursliste filtern
- R2.1 — Wenn ein Nutzer den Filter „FWPM“ wählt, soll die BC nur die FWPM anzeigen.
- R2.2 — Wenn ein Nutzer den Filter „Hauptfach“ wählt, soll die BC nur die Hauptfächer anzeigen.
- R2.3 — Wenn ein Nutzer den Filter „Alle“ wählt, soll die BC jeden Kurs anzeigen.

### R3: Kurs anlegen
- R3.1 — Wenn ein Nutzer das Formular mit gültigen Angaben absendet, soll die BC die Detailansicht des neuen Kurses anzeigen.
- R3.2 — Falls ein Nutzer das Formular mit einer ungültigen Angabe absendet, dann soll die BC das Absenden verhindern. _(why: Kürzel, Titel und Kapazität haben feste Regeln)_
- R3.3 — Während ein Nutzer den Typ Hauptfach gewählt hat, soll die BC kein Feld für die Kapazität anzeigen.
- R3.4 — Falls das Backend den Kurs ablehnt, dann soll die BC die Meldung des Backends anzeigen.
- R3.5 — Falls das Backend den Kurs ablehnt, dann soll die BC die Eingaben im Formular behalten.

### R4: Kurs anzeigen
- R4.1 — Wenn ein Nutzer einen Kurs in der Kursliste wählt, soll die BC Kürzel, Titel, Typ, Kapazität und Teilnehmerzahl des Kurses anzeigen.
- R4.2 — Wenn ein Nutzer einen Kurs in der Kursliste wählt, soll die BC jeden Teilnehmer mit Matrikelnummer und Name anzeigen.
- R4.3 — Falls kein Kurs mit dem Kürzel existiert, dann soll die BC die Meldung des Backends anzeigen.

### R5: Kurs ändern
- R5.1 — Wenn ein Nutzer Titel oder Kapazität ändert und speichert, soll die BC die neuen Werte anzeigen.
- R5.2 — Falls das Backend die Änderung ablehnt, dann soll die BC die Meldung des Backends anzeigen.

### R6: Kurs löschen
- R6.1 — Wenn ein Nutzer das Löschen eines Kurses wählt, soll die BC einen Dialog zur Bestätigung anzeigen. _(why: das Löschen entfernt auch die Teilnehmerliste)_
- R6.2 — Wenn ein Nutzer das Löschen bestätigt, soll die BC die Kursliste ohne den gelöschten Kurs anzeigen.
- R6.3 — Wenn ein Nutzer das Löschen abbricht, soll die BC den Kurs behalten.

### R7: Student einschreiben
- R7.1 — Wenn ein Nutzer Matrikelnummer und Name eingibt und absendet, soll die BC den Studenten in der Teilnehmerliste anzeigen.
- R7.2 — Falls die Matrikelnummer nicht aus genau 7 Ziffern besteht, dann soll die BC das Absenden verhindern.
- R7.3 — Falls das Backend die Einschreibung ablehnt, dann soll die BC die Meldung des Backends anzeigen.

### R8: Student austragen
- R8.1 — Wenn ein Nutzer bei einem Teilnehmer das Austragen wählt, soll die BC den Teilnehmer ohne Rückfrage aus der Teilnehmerliste entfernen.

## Entities
- courses

## Out of scope
- Speichern von Kursdaten im Browser.
- Anmeldung und Rollen.
- Sortieren und Suchen in der Kursliste.
