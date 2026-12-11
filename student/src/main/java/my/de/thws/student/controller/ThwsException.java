package my.de.thws.student.controller;

import jakarta.ws.rs.WebApplicationException;

public class ThwsException extends WebApplicationException {

    public ThwsException(String message) {
        super(message);
    }

}
