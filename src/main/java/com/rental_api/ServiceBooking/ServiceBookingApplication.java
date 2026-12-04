package com.rental_api.ServiceBooking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import java.net.InetAddress;
import java.net.UnknownHostException;

@SpringBootApplication
@EnableAsync
public class ServiceBookingApplication {

    private static final Logger logger = LoggerFactory.getLogger(ServiceBookingApplication.class);

    public static void main(String[] args) {
        var context = SpringApplication.run(ServiceBookingApplication.class, args);
        Environment env = context.getEnvironment();
        
        // Try to get the Render URL or fallback to localhost
        String protocol = "http";
        if (env.getProperty("server.ssl.key-store") != null) {
            protocol = "https";
        }
        
        String serverPort = env.getProperty("server.port");
        String contextPath = env.getProperty("server.servlet.context-path", "");
        String hostAddress = "localhost";
        
        try {
            hostAddress = InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            logger.warn("The host name could not be determined, using 'localhost' as fallback");
        }

        String externalUrl = env.getProperty("RENDER_EXTERNAL_URL", "https://toturhub-2.onrender.com");

        logger.info("\n----------------------------------------------------------\n\t" +
                "Application '{}' is running!\n\t" +
                "Local: \t\t{}://localhost:{}{}\n\t" +
                "External: \t{}{}\n\t" +
                "Swagger UI: \t{}/swagger-ui/index.html\n" +
                "----------------------------------------------------------",
                env.getProperty("spring.application.name"),
                protocol,
                serverPort,
                contextPath,
                externalUrl,
                contextPath,
                externalUrl);
    }
}