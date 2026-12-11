package de.thws.kurse.course.boundary;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.ThreadLocalRandom;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.ws.rs.core.Response;

/// Black-Box-Tests gegen den laufenden Service. Jeder Test legt Kurse mit eigenem Kürzel an,
/// damit Tests sich den Zustand des Service nicht teilen.
@QuarkusTest
class CoursesResourceIT {

    @Inject
    @RestClient
    CoursesResourceClient client;

    @Test
    @DisplayName("R1.2 R3.1 — FWPM anlegen und abfragen")
    void createAndGetFwpm() {
        var code = uniqueCode();
        try (var created = this.client.createCourse(fwpm(code, 25))) {
            assertThat(created.getStatus()).isEqualTo(201);
            assertThat(created.getLocation().getPath()).endsWith("/courses/" + code);
        }
        var course = this.json(this.client.getCourse(code), 200);
        assertThat(course.getString("type")).isEqualTo("FWPM");
        assertThat(course.getInt("capacity")).isEqualTo(25);
        assertThat(course.getInt("participantCount")).isZero();
    }

    @Test
    @DisplayName("R1.1 R2.1 — Hauptfach anlegen und in der Liste finden")
    void createAndListMainSubject() {
        var code = uniqueCode();
        this.json(this.client.createCourse(mainSubject(code)), 201);
        try (var response = this.client.listCourses()) {
            assertThat(response.getStatus()).isEqualTo(200);
            var courses = response.readEntity(JsonArray.class);
            assertThat(courses.getValuesAs(JsonObject.class))
                    .anySatisfy(course -> {
                        assertThat(course.getString("code")).isEqualTo(code);
                        assertThat(course.containsKey("capacity")).isFalse();
                    });
        }
    }

    @Test
    @DisplayName("R1.9 — die Ablehnung nennt jede ungültige Angabe")
    void rejectionNamesEveryViolation() {
        var reason = this.text(this.client.createCourse(Json.createObjectBuilder().build()), 400);
        assertThat(reason).contains("Kürzel", "Titel", "Typ");
    }

    @Test
    @DisplayName("R1.8 — doppeltes Kürzel ist ein Konflikt")
    void duplicateCodeConflicts() {
        var code = uniqueCode();
        this.json(this.client.createCourse(mainSubject(code)), 201);
        this.text(this.client.createCourse(mainSubject(code)), 409);
    }

    @Test
    @DisplayName("R3.2 — unbekannter Kurs wird nicht gefunden")
    void unknownCourseNotFound() {
        this.text(this.client.getCourse("NOPE" + ThreadLocalRandom.current().nextInt(100_000)), 404);
    }

    @Test
    @DisplayName("R4.1 R4.4 — Kapazität ändern, aber nicht unter die Teilnehmerzahl")
    void updateCapacity() {
        var code = uniqueCode();
        this.json(this.client.createCourse(fwpm(code, 3)), 201);
        this.json(this.client.enrollStudent(code, student("1234567", "Duke")), 201);
        this.json(this.client.enrollStudent(code, student("2345678", "Tux")), 201);

        var updated = this.json(this.client.updateCourse(code, Json.createObjectBuilder()
                .add("title", "Cloud Native Java").add("capacity", 2).build()), 200);
        assertThat(updated.getString("title")).isEqualTo("Cloud Native Java");
        assertThat(updated.getInt("capacity")).isEqualTo(2);

        this.text(this.client.updateCourse(code, Json.createObjectBuilder()
                .add("title", "Cloud Native Java").add("capacity", 1).build()), 409);
    }

    @Test
    @DisplayName("R6.1 R8.1 R8.2 — einschreiben und Teilnehmer abfragen")
    void enrollAndListParticipants() {
        var code = uniqueCode();
        this.json(this.client.createCourse(mainSubject(code)), 201);
        this.json(this.client.enrollStudent(code, student("1234567", "Duke")), 201);

        var participants = this.json(this.client.listParticipants(code), 200);
        assertThat(participants.getInt("count")).isEqualTo(1);
        assertThat(participants.getJsonArray("participants")).containsExactly(student("1234567", "Duke"));
    }

    @Test
    @DisplayName("R6.6 — ein volles FWPM lehnt die Einschreibung ab")
    void fullFwpmRejectsEnrollment() {
        var code = uniqueCode();
        this.json(this.client.createCourse(fwpm(code, 1)), 201);
        this.json(this.client.enrollStudent(code, student("1234567", "Duke")), 201);
        this.text(this.client.enrollStudent(code, student("2345678", "Tux")), 409);
    }

    @Test
    @DisplayName("R7.1 — Teilnehmer austragen")
    void withdrawParticipant() {
        var code = uniqueCode();
        this.json(this.client.createCourse(mainSubject(code)), 201);
        this.json(this.client.enrollStudent(code, student("1234567", "Duke")), 201);
        try (var response = this.client.withdrawStudent(code, "1234567")) {
            assertThat(response.getStatus()).isEqualTo(204);
        }
        assertThat(this.json(this.client.listParticipants(code), 200).getInt("count")).isZero();
    }

    @Test
    @DisplayName("R5.1 — Kurs mit Teilnehmern löschen")
    void deleteCourseWithParticipants() {
        var code = uniqueCode();
        this.json(this.client.createCourse(fwpm(code, 5)), 201);
        this.json(this.client.enrollStudent(code, student("1234567", "Duke")), 201);
        try (var response = this.client.deleteCourse(code)) {
            assertThat(response.getStatus()).isEqualTo(204);
        }
        this.text(this.client.getCourse(code), 404);
        this.text(this.client.listParticipants(code), 404);
    }

    JsonObject json(Response response, int status) {
        try (response) {
            assertThat(response.getStatus()).isEqualTo(status);
            return response.readEntity(JsonObject.class);
        }
    }

    String text(Response response, int status) {
        try (response) {
            var reason = response.readEntity(String.class);
            assertThat(response.getStatus()).as(reason).isEqualTo(status);
            return reason;
        }
    }

    static String uniqueCode() {
        return "ST" + ThreadLocalRandom.current().nextInt(10_000_000);
    }

    static JsonObject fwpm(String code, int capacity) {
        return Json.createObjectBuilder()
                .add("code", code).add("title", "Cloud Native Enterprise Java").add("type", "FWPM").add("capacity", capacity)
                .build();
    }

    static JsonObject mainSubject(String code) {
        return Json.createObjectBuilder()
                .add("code", code).add("title", "Webentwicklung").add("type", "HAUPTFACH")
                .build();
    }

    static JsonObject student(String matriculationNumber, String name) {
        return Json.createObjectBuilder()
                .add("matriculationNumber", matriculationNumber).add("name", name)
                .build();
    }
}
