package de.thws.kurse.course.boundary;

import static de.thws.kurse.course.Requirement.Rn.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.io.StringReader;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

import de.thws.kurse.course.Requirement;
import de.thws.kurse.course.control.Courses;
import de.thws.kurse.course.entity.Course;
import de.thws.kurse.course.entity.Participant;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/// Fixture: `CNEJ` (FWPM, Kapazität 3, Duke und Tux), `WEB` (Hauptfach, leer),
/// `JAKARTA` (FWPM, Kapazität 1, voll mit Jakarta).
class CoursesResourceTest {

    static final JsonObject DUKE = json("{'matriculationNumber':'1234567','name':'Duke'}");
    static final JsonObject TUX = json("{'matriculationNumber':'2345678','name':'Tux'}");
    static final JsonObject JAKARTA = json("{'matriculationNumber':'3456789','name':'Jakarta'}");
    static final JsonObject ADA = json("{'matriculationNumber':'1111111','name':'Ada'}");

    CoursesResource resource;

    @BeforeEach
    void seed() {
        this.resource = new CoursesResource();
        this.resource.courses = new Courses();
        var courses = this.resource.courses;
        courses.save(Course.fromJSON(json("{'code':'CNEJ','title':'Cloud Native Enterprise Java','type':'FWPM','capacity':3}")));
        courses.save(Course.fromJSON(json("{'code':'WEB','title':'Webentwicklung','type':'HAUPTFACH'}")));
        courses.save(Course.fromJSON(json("{'code':'JAKARTA','title':'Jakarta EE','type':'FWPM','capacity':1}")));
        courses.enroll("CNEJ", Participant.fromJSON(DUKE));
        courses.enroll("CNEJ", Participant.fromJSON(TUX));
        courses.enroll("JAKARTA", Participant.fromJSON(JAKARTA));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("createCourseCases")
    void createCourse(Requirement.Rn requirement, JsonObject input, int status, Object expected) {
        var outcome = call(() -> this.resource.createCourse(input));
        verify(requirement, outcome, status, expected);
        if (status == 201) {
            var code = input.getString("code");
            assertEquals(expected, this.resource.getCourse(code).getEntity(), requirement + " — gespeichert");
        }
    }

    static Stream<Arguments> createCourseCases() {
        return Stream.of(
                arguments(R1_1, json("{'code':'WEB2','title':'Web 2','type':'HAUPTFACH'}"), 201,
                        json("{'code':'WEB2','title':'Web 2','type':'HAUPTFACH','participantCount':0}")),
                arguments(R1_2, json("{'code':'QUARKUS','title':'Quarkus','type':'FWPM','capacity':25}"), 201,
                        json("{'code':'QUARKUS','title':'Quarkus','type':'FWPM','capacity':25,'participantCount':0}")),
                arguments(R1_3, json("{'code':'cnej-2','title':'Quarkus','type':'HAUPTFACH'}"), 400,
                        List.of("Kürzel")),
                arguments(R1_4, json("{'code':'MP','title':'  ','type':'HAUPTFACH'}"), 400,
                        List.of("Titel")),
                arguments(R1_5, json("{'code':'MP','title':'MicroProfile','type':'SEMINAR'}"), 400,
                        List.of("Typ")),
                arguments(R1_6, json("{'code':'MP','title':'MicroProfile','type':'FWPM','capacity':0}"), 400,
                        List.of("mindestens 1")),
                arguments(R1_7, json("{'code':'MP','title':'MicroProfile','type':'HAUPTFACH','capacity':10}"), 400,
                        List.of("Hauptfach hat keine Kapazität")),
                arguments(R1_8, json("{'code':'CNEJ','title':'Duplikat','type':'HAUPTFACH'}"), 409,
                        List.of("existiert bereits")),
                arguments(R1_9, json("{}"), 400,
                        List.of("Kürzel", "Titel", "Typ")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("listCoursesCases")
    void listCourses(Requirement.Rn requirement, boolean withoutCourses, JsonArray expected) {
        if (withoutCourses) {
            this.resource.courses = new Courses();
        }
        var outcome = call(this.resource::listCourses);
        verify(requirement, outcome, 200, expected);
    }

    static Stream<Arguments> listCoursesCases() {
        return Stream.of(
                arguments(R2_1, false, Json.createReader(new StringReader("""
                        [{"code":"CNEJ","title":"Cloud Native Enterprise Java","type":"FWPM","capacity":3,"participantCount":2},
                         {"code":"JAKARTA","title":"Jakarta EE","type":"FWPM","capacity":1,"participantCount":1},
                         {"code":"WEB","title":"Webentwicklung","type":"HAUPTFACH","participantCount":0}]
                        """)).readArray()),
                arguments(R2_2, true, JsonValue.EMPTY_JSON_ARRAY));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("getCourseCases")
    void getCourse(Requirement.Rn requirement, String code, int status, Object expected) {
        var outcome = call(() -> this.resource.getCourse(code));
        verify(requirement, outcome, status, expected);
    }

    static Stream<Arguments> getCourseCases() {
        return Stream.of(
                arguments(R3_1, "CNEJ", 200,
                        json("{'code':'CNEJ','title':'Cloud Native Enterprise Java','type':'FWPM','capacity':3,'participantCount':2}")),
                arguments(R3_2, "NOPE", 404, List.of("keinen Kurs")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("updateCourseCases")
    void updateCourse(Requirement.Rn requirement, String code, JsonObject input, int status, Object expected) {
        var before = call(() -> this.resource.getCourse(code));
        var outcome = call(() -> this.resource.updateCourse(code, input));
        verify(requirement, outcome, status, expected);
        var after = call(() -> this.resource.getCourse(code));
        var stored = status == 200 ? outcome.entity() : before.entity();
        assertEquals(stored, after.entity(), requirement + " — gespeicherter Stand");
    }

    static Stream<Arguments> updateCourseCases() {
        return Stream.of(
                arguments(R4_1, "CNEJ", json("{'title':'Cloud Native Java','capacity':5}"), 200,
                        json("{'code':'CNEJ','title':'Cloud Native Java','type':'FWPM','capacity':5,'participantCount':2}")),
                arguments(R4_2, "CNEJ", json("{'title':'Cloud Native Java','type':'HAUPTFACH','capacity':3}"), 400,
                        List.of("Typ eines Kurses ist unveränderlich")),
                arguments(R4_3, "CNEJ", json("{'code':'OTHER','title':'Cloud Native Java','capacity':3}"), 400,
                        List.of("Kürzel eines Kurses ist unveränderlich")),
                arguments(R4_4, "CNEJ", json("{'title':'Cloud Native Java','capacity':1}"), 409,
                        List.of("kleiner als die Teilnehmerzahl")),
                arguments(R4_5, "CNEJ", json("{'title':'','capacity':3}"), 400,
                        List.of("Titel")),
                arguments(R4_6, "CNEJ", json("{'title':'Cloud Native Java'}"), 400,
                        List.of("mindestens 1")),
                arguments(R4_7, "WEB", json("{'title':'Webentwicklung','capacity':10}"), 400,
                        List.of("Hauptfach hat keine Kapazität")),
                arguments(R4_8, "NOPE", json("{'title':'Nichts'}"), 404,
                        List.of("keinen Kurs")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("deleteCourseCases")
    void deleteCourse(Requirement.Rn requirement, String code, int status, Object expected) {
        var outcome = call(() -> this.resource.deleteCourse(code));
        verify(requirement, outcome, status, expected);
        assertEquals(404, call(() -> this.resource.getCourse(code)).status(), requirement + " — Kurs entfernt");
        assertEquals(404, call(() -> this.resource.listParticipants(code)).status(), requirement + " — Teilnehmerliste entfernt");
    }

    static Stream<Arguments> deleteCourseCases() {
        return Stream.of(
                arguments(R5_1, "CNEJ", 204, null),
                arguments(R5_2, "NOPE", 404, List.of("keinen Kurs")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("enrollStudentCases")
    void enrollStudent(Requirement.Rn requirement, String code, JsonObject input, int status, Object expected) {
        var outcome = call(() -> this.resource.enrollStudent(code, input));
        verify(requirement, outcome, status, expected);
        if (status == 201) {
            assertTrue(participants(code).contains(input), requirement + " — in der Teilnehmerliste");
        }
    }

    static Stream<Arguments> enrollStudentCases() {
        return Stream.of(
                arguments(R6_1, "WEB", ADA, 201, ADA),
                arguments(R6_2, "WEB", DUKE, 201, DUKE),
                arguments(R6_3, "WEB", json("{'matriculationNumber':'123','name':'Ada'}"), 400,
                        List.of("7 Ziffern")),
                arguments(R6_4, "WEB", json("{'matriculationNumber':'1111111','name':' '}"), 400,
                        List.of("Name")),
                arguments(R6_5, "CNEJ", DUKE, 409, List.of("bereits eingeschrieben")),
                arguments(R6_6, "JAKARTA", ADA, 409, List.of("Kapazität von 1 erreicht")),
                arguments(R6_7, "NOPE", ADA, 404, List.of("keinen Kurs")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("withdrawStudentCases")
    void withdrawStudent(Requirement.Rn requirement, String code, String matriculationNumber, int status, Object expected) {
        var outcome = call(() -> this.resource.withdrawStudent(code, matriculationNumber));
        verify(requirement, outcome, status, expected);
        if (status == 204) {
            assertEquals(List.of(TUX), participants(code), requirement + " — aus der Teilnehmerliste entfernt");
        }
    }

    static Stream<Arguments> withdrawStudentCases() {
        return Stream.of(
                arguments(R7_1, "CNEJ", "1234567", 204, null),
                arguments(R7_2, "WEB", "1234567", 404, List.of("nicht eingeschrieben")),
                arguments(R7_3, "NOPE", "1234567", 404, List.of("keinen Kurs")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("listParticipantsCases")
    void listParticipants(Requirement.Rn requirement, String code, String field, int status, Object expected) {
        var outcome = call(() -> this.resource.listParticipants(code));
        if (field == null) {
            verify(requirement, outcome, status, expected);
            return;
        }
        verify(requirement, outcome, status, null);
        assertEquals(expected, ((JsonObject) outcome.entity()).get(field), requirement + " — " + requirement.statement());
    }

    static Stream<Arguments> listParticipantsCases() {
        return Stream.of(
                arguments(R8_1, "CNEJ", "participants", 200, Json.createArrayBuilder(List.of(DUKE, TUX)).build()),
                arguments(R8_2, "CNEJ", "count", 200, Json.createValue(2)),
                arguments(R8_3, "NOPE", null, 404, List.of("keinen Kurs")));
    }

    List<JsonValue> participants(String code) {
        return ((JsonObject) this.resource.listParticipants(code).getEntity()).getJsonArray("participants");
    }

    record Outcome(int status, Object entity) {
    }

    static Outcome call(Supplier<Response> action) {
        try {
            var response = action.get();
            return new Outcome(response.getStatus(), response.getEntity());
        } catch (WebApplicationException rejection) {
            var response = rejection.getResponse();
            return new Outcome(response.getStatus(), response.getEntity());
        }
    }

    static void verify(Requirement.Rn requirement, Outcome outcome, int status, Object expected) {
        var message = requirement + " — " + requirement.statement();
        assertEquals(status, outcome.status(), message + " — Antwort: " + outcome.entity());
        switch (expected) {
            case null -> {
            }
            case JsonValue json -> assertEquals(json, outcome.entity(), message);
            case List<?> fragments -> fragments.forEach(fragment -> assertTrue(
                    String.valueOf(outcome.entity()).contains((String) fragment),
                    message + " — erwartet '" + fragment + "' in: " + outcome.entity()));
            default -> fail("unbekannte Erwartung " + expected);
        }
    }

    static JsonObject json(String text) {
        return Json.createReader(new StringReader(text.replace('\'', '"'))).readObject();
    }
}
