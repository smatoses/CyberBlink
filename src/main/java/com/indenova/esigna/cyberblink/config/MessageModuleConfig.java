package com.indenova.esigna.cyberblink.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * T017 – Module wiring and MVC configuration.
 */
@Configuration
public class MessageModuleConfig implements WebMvcConfigurer {
    // Spring auto-wires domain ports to adapters via @Repository and @Component annotations.
    // Additional MVC configuration (CORS, message converters) can be added here as needed.
}
