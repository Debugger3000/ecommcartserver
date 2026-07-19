package com.ecommerce.ecommcart.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

import javax.sql.DataSource;

/**
 * Central database wiring.
 *
 * <p>The {@link DataSource} injected here is the one Spring Boot auto-configures
 * from {@code spring.datasource.*} in application.properties, which in turn
 * resolves {@code DB_URL} / {@code DB_USERNAME} / {@code DB_PASSWORD} from the
 * {@code .env} file (via spring-dotenv). In other words, this JdbcClient is
 * bound to the Supabase Postgres connection.
 *
 * <p>Exposing it as an explicit bean gives every service a single, shared
 * handle to Supabase — inject {@link JdbcClient} and run SQL:
 *
 * <pre>{@code
 * @RequiredArgsConstructor
 * class SomeService {
 *     private final JdbcClient db;   // same shared Supabase connection
 * }
 * }</pre>
 */
@Configuration
public class DatabaseConfig {

    @Bean
    public JdbcClient jdbcClient(DataSource dataSource) {
        return JdbcClient.create(dataSource);
    }
}
