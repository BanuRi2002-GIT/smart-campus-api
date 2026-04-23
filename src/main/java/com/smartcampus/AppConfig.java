package com.smartcampus;

import com.smartcampus.exception.mappers.GlobalExceptionMapper;
import com.smartcampus.exception.mappers.LinkedResourceNotFoundMapper;
import com.smartcampus.exception.mappers.RoomNotEmptyMapper;
import com.smartcampus.exception.mappers.SensorUnavailableMapper;
import com.smartcampus.filter.LoggingFilter;
import com.smartcampus.resource.DiscoveryResource;
import com.smartcampus.resource.RoomResource;
import com.smartcampus.resource.SensorResource;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

// NO @ApplicationPath here - we set the path in Main.java URI
public class AppConfig extends ResourceConfig {
    public AppConfig() {
        register(DiscoveryResource.class);
        register(RoomResource.class);
        register(SensorResource.class);
        register(GlobalExceptionMapper.class);
        register(RoomNotEmptyMapper.class);
        register(LinkedResourceNotFoundMapper.class);
        register(SensorUnavailableMapper.class);
        register(LoggingFilter.class);
        register(JacksonFeature.class);
        System.out.println("=== AppConfig loaded ===");
    }
}