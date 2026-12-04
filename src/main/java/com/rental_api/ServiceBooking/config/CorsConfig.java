package com.rental_api.ServiceBooking.config;

import org.springframework.context.annotation.Configuration;

/**
 * CORS is centrally configured in SecurityConfiguration and WebConfig
 * to avoid duplicate bean overrides across environments.
 */
@Configuration
public class CorsConfig {
}
