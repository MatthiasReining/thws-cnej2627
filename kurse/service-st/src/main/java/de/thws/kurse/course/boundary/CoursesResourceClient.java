package de.thws.kurse.course.boundary;

import jakarta.json.JsonObject;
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
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/courses")
@RegisterRestClient(configKey = "base_uri")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface CoursesResourceClient {

    @POST
    Response createCourse(JsonObject course);

    @GET
    Response listCourses();

    @GET
    @Path("{code}")
    Response getCourse(@PathParam("code") String code);

    @PUT
    @Path("{code}")
    Response updateCourse(@PathParam("code") String code, JsonObject course);

    @DELETE
    @Path("{code}")
    Response deleteCourse(@PathParam("code") String code);

    @POST
    @Path("{code}/participants")
    Response enrollStudent(@PathParam("code") String code, JsonObject participant);

    @DELETE
    @Path("{code}/participants/{matriculationNumber}")
    Response withdrawStudent(@PathParam("code") String code, @PathParam("matriculationNumber") String matriculationNumber);

    @GET
    @Path("{code}/participants")
    Response listParticipants(@PathParam("code") String code);
}
