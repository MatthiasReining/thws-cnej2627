package de.thws.kurse.course;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// Generated from the capability spec in [de.thws.kurse.course] — do not edit.
/// Marks the boundary method or test that realizes the given requirement statements.
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Requirement {

    /// One constant per statement id in the spec's `## Requirements`.
    enum Rn {
        /// Wenn ein Nutzer ein Hauptfach mit gültigem Kürzel und Titel anlegt, soll die BC den Kurs ohne Kapazität speichern.
        R1_1("R1.1", "Wenn ein Nutzer ein Hauptfach mit gültigem Kürzel und Titel anlegt, soll die BC den Kurs ohne Kapazität speichern."),
        /// Wenn ein Nutzer ein FWPM mit gültigem Kürzel, Titel und Kapazität anlegt, soll die BC den Kurs mit dieser Kapazität speichern.
        R1_2("R1.2", "Wenn ein Nutzer ein FWPM mit gültigem Kürzel, Titel und Kapazität anlegt, soll die BC den Kurs mit dieser Kapazität speichern."),
        /// Falls das Kürzel nicht aus 2 bis 10 Großbuchstaben oder Ziffern besteht, dann soll die BC den Kurs ablehnen.
        R1_3("R1.3", "Falls das Kürzel nicht aus 2 bis 10 Großbuchstaben oder Ziffern besteht, dann soll die BC den Kurs ablehnen."),
        /// Falls der Titel fehlt oder leer ist, dann soll die BC den Kurs ablehnen.
        R1_4("R1.4", "Falls der Titel fehlt oder leer ist, dann soll die BC den Kurs ablehnen."),
        /// Falls der Typ fehlt oder weder FWPM noch Hauptfach ist, dann soll die BC den Kurs ablehnen.
        R1_5("R1.5", "Falls der Typ fehlt oder weder FWPM noch Hauptfach ist, dann soll die BC den Kurs ablehnen."),
        /// Falls ein FWPM keine Kapazität von mindestens 1 hat, dann soll die BC den Kurs ablehnen.
        R1_6("R1.6", "Falls ein FWPM keine Kapazität von mindestens 1 hat, dann soll die BC den Kurs ablehnen."),
        /// Falls ein Hauptfach eine Kapazität angibt, dann soll die BC den Kurs ablehnen.
        R1_7("R1.7", "Falls ein Hauptfach eine Kapazität angibt, dann soll die BC den Kurs ablehnen."),
        /// Falls ein Kurs mit demselben Kürzel bereits existiert, dann soll die BC den Kurs als Konflikt ablehnen.
        R1_8("R1.8", "Falls ein Kurs mit demselben Kürzel bereits existiert, dann soll die BC den Kurs als Konflikt ablehnen."),
        /// Falls mehrere Angaben ungültig sind, dann soll die BC in der Ablehnung jede ungültige Angabe nennen.
        R1_9("R1.9", "Falls mehrere Angaben ungültig sind, dann soll die BC in der Ablehnung jede ungültige Angabe nennen."),
        /// Wenn ein Nutzer die Kurse abfragt, soll die BC jeden Kurs mit Kürzel, Titel, Typ, Kapazität und Teilnehmerzahl liefern.
        R2_1("R2.1", "Wenn ein Nutzer die Kurse abfragt, soll die BC jeden Kurs mit Kürzel, Titel, Typ, Kapazität und Teilnehmerzahl liefern."),
        /// Während kein Kurs existiert, soll die BC eine leere Liste liefern.
        R2_2("R2.2", "Während kein Kurs existiert, soll die BC eine leere Liste liefern."),
        /// Wenn ein Nutzer einen Kurs über sein Kürzel abfragt, soll die BC den Kurs mit Kürzel, Titel, Typ, Kapazität und Teilnehmerzahl liefern.
        R3_1("R3.1", "Wenn ein Nutzer einen Kurs über sein Kürzel abfragt, soll die BC den Kurs mit Kürzel, Titel, Typ, Kapazität und Teilnehmerzahl liefern."),
        /// Falls kein Kurs mit diesem Kürzel existiert, dann soll die BC die Anfrage als nicht gefunden ablehnen.
        R3_2("R3.2", "Falls kein Kurs mit diesem Kürzel existiert, dann soll die BC die Anfrage als nicht gefunden ablehnen."),
        /// Wenn ein Nutzer Titel oder Kapazität eines Kurses ändert, soll die BC die neuen Werte speichern.
        R4_1("R4.1", "Wenn ein Nutzer Titel oder Kapazität eines Kurses ändert, soll die BC die neuen Werte speichern."),
        /// Falls die Änderung einen anderen Typ angibt, dann soll die BC die Änderung ablehnen.
        R4_2("R4.2", "Falls die Änderung einen anderen Typ angibt, dann soll die BC die Änderung ablehnen."),
        /// Falls die Änderung ein anderes Kürzel angibt, dann soll die BC die Änderung ablehnen.
        R4_3("R4.3", "Falls die Änderung ein anderes Kürzel angibt, dann soll die BC die Änderung ablehnen."),
        /// Falls die neue Kapazität kleiner als die Teilnehmerzahl ist, dann soll die BC die Änderung ablehnen.
        R4_4("R4.4", "Falls die neue Kapazität kleiner als die Teilnehmerzahl ist, dann soll die BC die Änderung ablehnen."),
        /// Falls der neue Titel fehlt oder leer ist, dann soll die BC die Änderung ablehnen.
        R4_5("R4.5", "Falls der neue Titel fehlt oder leer ist, dann soll die BC die Änderung ablehnen."),
        /// Falls ein FWPM keine Kapazität von mindestens 1 erhält, dann soll die BC die Änderung ablehnen.
        R4_6("R4.6", "Falls ein FWPM keine Kapazität von mindestens 1 erhält, dann soll die BC die Änderung ablehnen."),
        /// Falls ein Hauptfach eine Kapazität erhält, dann soll die BC die Änderung ablehnen.
        R4_7("R4.7", "Falls ein Hauptfach eine Kapazität erhält, dann soll die BC die Änderung ablehnen."),
        /// Falls kein Kurs mit diesem Kürzel existiert, dann soll die BC die Änderung als nicht gefunden ablehnen.
        R4_8("R4.8", "Falls kein Kurs mit diesem Kürzel existiert, dann soll die BC die Änderung als nicht gefunden ablehnen."),
        /// Wenn ein Nutzer einen Kurs löscht, soll die BC den Kurs mit seiner Teilnehmerliste entfernen.
        R5_1("R5.1", "Wenn ein Nutzer einen Kurs löscht, soll die BC den Kurs mit seiner Teilnehmerliste entfernen."),
        /// Falls kein Kurs mit diesem Kürzel existiert, dann soll die BC das Löschen als nicht gefunden ablehnen.
        R5_2("R5.2", "Falls kein Kurs mit diesem Kürzel existiert, dann soll die BC das Löschen als nicht gefunden ablehnen."),
        /// Wenn ein Nutzer einen Studenten mit Matrikelnummer und Name in einen Kurs einschreibt, soll die BC den Studenten als Teilnehmer aufnehmen.
        R6_1("R6.1", "Wenn ein Nutzer einen Studenten mit Matrikelnummer und Name in einen Kurs einschreibt, soll die BC den Studenten als Teilnehmer aufnehmen."),
        /// Wenn ein Nutzer einen Teilnehmer eines Kurses in einen weiteren Kurs einschreibt, soll die BC ihn auch dort aufnehmen.
        R6_2("R6.2", "Wenn ein Nutzer einen Teilnehmer eines Kurses in einen weiteren Kurs einschreibt, soll die BC ihn auch dort aufnehmen."),
        /// Falls die Matrikelnummer nicht aus genau 7 Ziffern besteht, dann soll die BC die Einschreibung ablehnen.
        R6_3("R6.3", "Falls die Matrikelnummer nicht aus genau 7 Ziffern besteht, dann soll die BC die Einschreibung ablehnen."),
        /// Falls der Name fehlt oder leer ist, dann soll die BC die Einschreibung ablehnen.
        R6_4("R6.4", "Falls der Name fehlt oder leer ist, dann soll die BC die Einschreibung ablehnen."),
        /// Falls der Student in diesem Kurs bereits eingeschrieben ist, dann soll die BC die Einschreibung als Konflikt ablehnen.
        R6_5("R6.5", "Falls der Student in diesem Kurs bereits eingeschrieben ist, dann soll die BC die Einschreibung als Konflikt ablehnen."),
        /// Während die Teilnehmerzahl eines FWPM seine Kapazität erreicht, wenn ein Nutzer einen weiteren Studenten einschreibt, soll die BC die Einschreibung ablehnen.
        R6_6("R6.6", "Während die Teilnehmerzahl eines FWPM seine Kapazität erreicht, wenn ein Nutzer einen weiteren Studenten einschreibt, soll die BC die Einschreibung ablehnen."),
        /// Falls kein Kurs mit diesem Kürzel existiert, dann soll die BC die Einschreibung als nicht gefunden ablehnen.
        R6_7("R6.7", "Falls kein Kurs mit diesem Kürzel existiert, dann soll die BC die Einschreibung als nicht gefunden ablehnen."),
        /// Wenn ein Nutzer einen Teilnehmer aus einem Kurs austrägt, soll die BC ihn aus der Teilnehmerliste entfernen.
        R7_1("R7.1", "Wenn ein Nutzer einen Teilnehmer aus einem Kurs austrägt, soll die BC ihn aus der Teilnehmerliste entfernen."),
        /// Falls der Student in diesem Kurs nicht eingeschrieben ist, dann soll die BC das Austragen als nicht gefunden ablehnen.
        R7_2("R7.2", "Falls der Student in diesem Kurs nicht eingeschrieben ist, dann soll die BC das Austragen als nicht gefunden ablehnen."),
        /// Falls kein Kurs mit diesem Kürzel existiert, dann soll die BC das Austragen als nicht gefunden ablehnen.
        R7_3("R7.3", "Falls kein Kurs mit diesem Kürzel existiert, dann soll die BC das Austragen als nicht gefunden ablehnen."),
        /// Wenn ein Nutzer die Teilnehmer eines Kurses abfragt, soll die BC jeden Teilnehmer mit Matrikelnummer und Name liefern.
        R8_1("R8.1", "Wenn ein Nutzer die Teilnehmer eines Kurses abfragt, soll die BC jeden Teilnehmer mit Matrikelnummer und Name liefern."),
        /// Wenn ein Nutzer die Teilnehmer eines Kurses abfragt, soll die BC die Teilnehmerzahl liefern.
        R8_2("R8.2", "Wenn ein Nutzer die Teilnehmer eines Kurses abfragt, soll die BC die Teilnehmerzahl liefern."),
        /// Falls kein Kurs mit diesem Kürzel existiert, dann soll die BC die Anfrage als nicht gefunden ablehnen.
        R8_3("R8.3", "Falls kein Kurs mit diesem Kürzel existiert, dann soll die BC die Anfrage als nicht gefunden ablehnen.");

        private final String id;
        private final String statement;

        Rn(String id, String statement) {
            this.id = id;
            this.statement = statement;
        }

        public String statement() {
            return this.statement;
        }

        @Override
        public String toString() {
            return this.id;
        }
    }

    Rn[] value();
}
