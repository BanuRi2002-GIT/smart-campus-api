package com.smartcampus.exception.mappers;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {
    private static final Logger LOG = Logger.getLogger(
        GlobalExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable e) {
        // Let JAX-RS handle its own exceptions normally
        if (e instanceof javax.ws.rs.WebApplicationException) {
            return ((javax.ws.rs.WebApplicationException) e).getResponse();
        }
        
        LOG.severe("Unexpected error: " + e.getClass().getName() + 
                   " - " + e.getMessage());
        
        Map<String, String> error = new HashMap<>();
        error.put("error", "Internal Server Error");
        error.put("message", "An unexpected error occurred.");
        return Response.status(500).entity(error).build();
    }
}