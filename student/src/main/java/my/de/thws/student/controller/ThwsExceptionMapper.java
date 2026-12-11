package my.de.thws.student.controller;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ThwsExceptionMapper implements ExceptionMapper<WebApplicationException> {

    @Override
    public jakarta.ws.rs.core.Response toResponse(WebApplicationException exception) {

        String exceptionMessage = "{\"error\": \"" + exception.getMessage() + "\", \"data\": null}";

        return jakarta.ws.rs.core.Response.status(jakarta.ws.rs.core.Response.Status.INTERNAL_SERVER_ERROR)
                .entity(exceptionMessage)
                .type(jakarta.ws.rs.core.MediaType.APPLICATION_JSON).build();

    }

}
