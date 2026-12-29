package ma.enset.demandes.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

// CORRECTION V2 : active les annotations @PreAuthorize.
@Configuration
@EnableMethodSecurity
public class MethodSecurityConfig {
}
