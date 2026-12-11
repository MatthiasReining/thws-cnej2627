/// # Course
/// > Verwaltet FWPM und Hauptfächer und führt für jeden Kurs die eingeschriebenen Teilnehmer.
///
/// ## Boundary
/// - `create-course` — einen Kurs anlegen
/// - `list-courses` — alle Kurse mit ihrer Teilnehmerzahl abfragen
/// - `get-course` — einen Kurs über sein Kürzel abfragen
/// - `update-course` — Titel oder Kapazität eines Kurses ändern
/// - `delete-course` — einen Kurs samt Teilnehmerliste löschen
/// - `enroll-student` — einen Studenten in einen Kurs einschreiben
/// - `withdraw-student` — einen Teilnehmer aus einem Kurs austragen
/// - `list-participants` — die Teilnehmer eines Kurses und ihre Anzahl abfragen
///
/// ## Requirements
/// ### R1: Kurs anlegen
/// - R1.1 — Wenn ein Nutzer ein Hauptfach mit gültigem Kürzel und Titel anlegt, soll die BC den Kurs ohne Kapazität speichern.
/// - R1.2 — Wenn ein Nutzer ein FWPM mit gültigem Kürzel, Titel und Kapazität anlegt, soll die BC den Kurs mit dieser Kapazität speichern.
/// - R1.3 — Falls das Kürzel nicht aus 2 bis 10 Großbuchstaben oder Ziffern besteht, dann soll die BC den Kurs ablehnen.
/// - R1.4 — Falls der Titel fehlt oder leer ist, dann soll die BC den Kurs ablehnen.
/// - R1.5 — Falls der Typ fehlt oder weder FWPM noch Hauptfach ist, dann soll die BC den Kurs ablehnen.
/// - R1.6 — Falls ein FWPM keine Kapazität von mindestens 1 hat, dann soll die BC den Kurs ablehnen.
/// - R1.7 — Falls ein Hauptfach eine Kapazität angibt, dann soll die BC den Kurs ablehnen. _(why: ein Hauptfach ist unbegrenzt)_
/// - R1.8 — Falls ein Kurs mit demselben Kürzel bereits existiert, dann soll die BC den Kurs als Konflikt ablehnen.
/// - R1.9 — Falls mehrere Angaben ungültig sind, dann soll die BC in der Ablehnung jede ungültige Angabe nennen.
///
/// ### R2: Kurse auflisten
/// - R2.1 — Wenn ein Nutzer die Kurse abfragt, soll die BC jeden Kurs mit Kürzel, Titel, Typ, Kapazität und Teilnehmerzahl liefern.
/// - R2.2 — Während kein Kurs existiert, soll die BC eine leere Liste liefern.
///
/// ### R3: Kurs abfragen
/// - R3.1 — Wenn ein Nutzer einen Kurs über sein Kürzel abfragt, soll die BC den Kurs mit Kürzel, Titel, Typ, Kapazität und Teilnehmerzahl liefern.
/// - R3.2 — Falls kein Kurs mit diesem Kürzel existiert, dann soll die BC die Anfrage als nicht gefunden ablehnen.
///
/// ### R4: Kurs ändern
/// - R4.1 — Wenn ein Nutzer Titel oder Kapazität eines Kurses ändert, soll die BC die neuen Werte speichern.
/// - R4.2 — Falls die Änderung einen anderen Typ angibt, dann soll die BC die Änderung ablehnen. _(why: der Typ eines Kurses ist unveränderlich)_
/// - R4.3 — Falls die Änderung ein anderes Kürzel angibt, dann soll die BC die Änderung ablehnen.
/// - R4.4 — Falls die neue Kapazität kleiner als die Teilnehmerzahl ist, dann soll die BC die Änderung ablehnen.
/// - R4.5 — Falls der neue Titel fehlt oder leer ist, dann soll die BC die Änderung ablehnen.
/// - R4.6 — Falls ein FWPM keine Kapazität von mindestens 1 erhält, dann soll die BC die Änderung ablehnen.
/// - R4.7 — Falls ein Hauptfach eine Kapazität erhält, dann soll die BC die Änderung ablehnen.
/// - R4.8 — Falls kein Kurs mit diesem Kürzel existiert, dann soll die BC die Änderung als nicht gefunden ablehnen.
///
/// ### R5: Kurs löschen
/// - R5.1 — Wenn ein Nutzer einen Kurs löscht, soll die BC den Kurs mit seiner Teilnehmerliste entfernen.
/// - R5.2 — Falls kein Kurs mit diesem Kürzel existiert, dann soll die BC das Löschen als nicht gefunden ablehnen.
///
/// ### R6: Student einschreiben
/// - R6.1 — Wenn ein Nutzer einen Studenten mit Matrikelnummer und Name in einen Kurs einschreibt, soll die BC den Studenten als Teilnehmer aufnehmen.
/// - R6.2 — Wenn ein Nutzer einen Teilnehmer eines Kurses in einen weiteren Kurs einschreibt, soll die BC ihn auch dort aufnehmen.
/// - R6.3 — Falls die Matrikelnummer nicht aus genau 7 Ziffern besteht, dann soll die BC die Einschreibung ablehnen.
/// - R6.4 — Falls der Name fehlt oder leer ist, dann soll die BC die Einschreibung ablehnen.
/// - R6.5 — Falls der Student in diesem Kurs bereits eingeschrieben ist, dann soll die BC die Einschreibung als Konflikt ablehnen.
/// - R6.6 — Während die Teilnehmerzahl eines FWPM seine Kapazität erreicht, wenn ein Nutzer einen weiteren Studenten einschreibt, soll die BC die Einschreibung ablehnen.
/// - R6.7 — Falls kein Kurs mit diesem Kürzel existiert, dann soll die BC die Einschreibung als nicht gefunden ablehnen.
///
/// ### R7: Student austragen
/// - R7.1 — Wenn ein Nutzer einen Teilnehmer aus einem Kurs austrägt, soll die BC ihn aus der Teilnehmerliste entfernen.
/// - R7.2 — Falls der Student in diesem Kurs nicht eingeschrieben ist, dann soll die BC das Austragen als nicht gefunden ablehnen.
/// - R7.3 — Falls kein Kurs mit diesem Kürzel existiert, dann soll die BC das Austragen als nicht gefunden ablehnen.
///
/// ### R8: Teilnehmer abfragen
/// - R8.1 — Wenn ein Nutzer die Teilnehmer eines Kurses abfragt, soll die BC jeden Teilnehmer mit Matrikelnummer und Name liefern.
/// - R8.2 — Wenn ein Nutzer die Teilnehmer eines Kurses abfragt, soll die BC die Teilnehmerzahl liefern.
/// - R8.3 — Falls kein Kurs mit diesem Kürzel existiert, dann soll die BC die Anfrage als nicht gefunden ablehnen.
///
/// ## Entities
/// - Course, CourseType, Participant
///
/// ## Decisions
/// - D1 — Das Löschen eines Kurses entfernt seine Teilnehmerliste mit. _(why: ein Kurs ohne Bestand braucht keine Teilnehmer; rejected: Löschen ablehnen, solange Teilnehmer eingeschrieben sind)_
/// - D2 — Der Typ eines Kurses ist nach dem Anlegen unveränderlich. _(why: FWPM und Hauptfach folgen verschiedenen Kapazitätsregeln; rejected: Typwechsel mit Regeln für die Kapazität)_
/// - D3 — Die BC speichert Matrikelnummer und Name der Teilnehmer selbst. _(why: die BC bleibt ohne Abhängigkeit von der `student`-Anwendung; rejected: nur die Matrikelnummer speichern; den Studenten in der `student`-Anwendung prüfen)_
///
/// ## Out of scope
/// - Abgleich mit der Studentenverwaltung (`student`-Anwendung) — die BC führt Matrikelnummer und Name selbst.
/// - Authentifizierung und Rollen.
/// - Wartelisten, Noten, ECTS und Semesterplanung.
/// - Änderung von Kürzel oder Typ eines bestehenden Kurses.
package de.thws.kurse.course;
