package my.de.thws;

import java.io.IOException;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

@Provider
public class EdgeBlockerAndTimeMeasurementRestFilter implements ContainerRequestFilter, ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext requestContext) {
        String userAgent = requestContext.getHeaderString("User-Agent");

        long startTime = System.nanoTime();
        requestContext.setProperty("startTime", startTime);

        if (userAgent != null && userAgent.contains("Edg/")) {
            requestContext.abortWith(jakarta.ws.rs.core.Response.status(jakarta.ws.rs.core.Response.Status.FORBIDDEN)
                    .entity("Access denied for Microsoft Edge browser").build());
        }
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext)
            throws IOException {
        long startTime = (Long) requestContext.getProperty("startTime");

        long endTime = System.nanoTime();
        long duration = endTime - startTime;
        responseContext.getHeaders().add("X-Response-Time", duration + "ns");
    }

}
