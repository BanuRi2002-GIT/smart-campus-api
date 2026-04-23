package com.smartcampus.exception.mappers;

import com.smartcampus.exception.SensorUnavailableException;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;

@Provider
public class SensorUnavailableMapper 
    implements ExceptionMapper<SensorUnavailableException> {
    @Override
    public Response toResponse(SensorUnavailableException e) {
        Map<String, String> error = new HashMap<>();
        error.put("error", "Forbidden");
        error.put("message", e.getMessage());
        return Response.status(403).entity(error).build();
    }
}