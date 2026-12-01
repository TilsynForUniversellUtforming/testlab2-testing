package no.uutilsynet.testlab2testing.config

import org.springframework.context.annotation.Configuration
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.transaction.annotation.EnableTransactionManagement

/**
 * JPA Configuration for the application
 *
 * This configuration class:
 * - Enables Spring Data JPA repositories
 * - Enables transaction management
 * - Configures repository scanning
 *
 * Alternative: If using default component scanning, this configuration
 * is not strictly necessary as Spring Boot auto-configures JPA.
 */
@Configuration
@EnableJpaRepositories(
    basePackages = ["no.uutilsynet.testlab2testing.repositories"]
)
@EnableTransactionManagement
class JpaConfiguration

