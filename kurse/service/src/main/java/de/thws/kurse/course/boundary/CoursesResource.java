package de.thws.kurse.course.boundary;

import static de.thws.kurse.course.Requirement.Rn.*;

import java.net.URI;
import java.util.Objects;

import de.thws.kurse.course.Requirement;
import de.thws.kurse.course.control.Courses;
import de.thws.kurse.course.entity.Course;
import de.thws.kurse.course.entity.Participant;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("courses")
@RunOnVirtualThread
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CoursesResource {

    @Inject
    Courses courses;

    @POST
    @Requirement({ R1_1, R1_2, R1_3, R1_4, R1_5, R1_6, R1_7, R1_8, R1_9 })
    public Response createCourse(JsonObject json) {
        var course = this.courses.save(Course.fromJSON(orEmpty(json)));
        return Response.created(URI.create("courses/" + course.code()))
                .entity(course.toJSON())
                .build();
    }

    @GET
    @Requirement({ R2_1, R2_2 })
    public Response listCourses() {
        var courses = this.courses.all().stream()
                .map(Course::toJSON)
                .toList();
        return Response.ok(Json.createArrayBuilder(courses).build()).build();
    }

    @GET
    @Path("{code}")
    @Requirement({ R3_1, R3_2 })
    public Response getCourse(@PathParam("code") String code) {
        return Response.ok(this.courses.find(code).toJSON()).build();
    }

    @PUT
    @Path("{code}")
    @Requirement({ R4_1, R4_2, R4_3, R4_4, R4_5, R4_6, R4_7, R4_8 })
    public Response updateCourse(@PathParam("code") String code, JsonObject json) {
        var updated = this.courses.update(code, Course.fromJSON(orEmpty(json)));
        return Response.ok(updated.toJSON()).build();
    }

    @DELETE
    @Path("{code}")
    @Requirement({ R5_1, R5_2 })
    public Response deleteCourse(@PathParam("code") String code) {
        this.courses.delete(code);
        return Response.noContent().build();
    }

    @POST
    @Path("{code}/participants")
    @Requirement({ R6_1, R6_2, R6_3, R6_4, R6_5, R6_6, R6_7 })
    public Response enrollStudent(@PathParam("code") String code, JsonObject json) {
        var participant = this.courses.enroll(code, Participant.fromJSON(orEmpty(json)));
        return Response.created(URI.create("courses/%s/participants/%s".formatted(code, participant.matriculationNumber())))
                .entity(participant.toJSON())
                .build();
    }

    @DELETE
    @Path("{code}/participants/{matriculationNumber}")
    @Requirement({ R7_1, R7_2, R7_3 })
    public Response withdrawStudent(@PathParam("code") String code,
            @PathParam("matriculationNumber") String matriculationNumber) {
        this.courses.withdraw(code, matriculationNumber);
        return Response.noContent().build();
    }

    @GET
    @Path("{code}/participants")
    @Requirement({ R8_1, R8_2, R8_3 })
    public Response listParticipants(@PathParam("code") String code) {
        var participants = this.courses.participants(code);
        var list = participants.stream()
                .map(Participant::toJSON)
                .toList();
        var result = Json.createObjectBuilder()
                .add("count", participants.size())
                .add("participants", Json.createArrayBuilder(list))
                .build();
        return Response.ok(result).build();
    }

    static JsonObject orEmpty(JsonObject json) {
        return Objects.requireNonNullElse(json, JsonValue.EMPTY_JSON_OBJECT);
    }
}
