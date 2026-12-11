/// # Kurse
/// > Verwaltet die Kurse der THWS (FWPM und Hauptfächer) und die Studenten, die in einem Kurs eingeschrieben sind.
///
/// ## Ubiquitous language
/// - Kurs — eine Lehrveranstaltung, die das Kürzel eindeutig identifiziert; ein Kurs ist ein FWPM oder ein Hauptfach.
/// - Kürzel — die unveränderliche Kennung eines Kurses aus 2 bis 10 Großbuchstaben oder Ziffern, z. B. `CNEJ`.
/// - FWPM — fachwissenschaftliches Wahlpflichtmodul; ein Kurs mit einer Kapazität.
/// - Hauptfach — ein Pflichtkurs ohne Teilnehmerbegrenzung.
/// - Kapazität — die maximale Teilnehmerzahl eines FWPM, mindestens 1.
/// - Teilnehmer — ein Student, der in einem Kurs eingeschrieben ist, mit Matrikelnummer und Name.
/// - Matrikelnummer — die Kennung eines Studenten aus genau 7 Ziffern.
/// - Teilnehmerzahl — die Anzahl der Teilnehmer eines Kurses.
///
/// ## Stack
/// `microprofile-server` (Quarkus 4, Java 25), Paketbasis `de.thws.kurse`, Persistenz `memory-persistence`.
package de.thws.kurse;
