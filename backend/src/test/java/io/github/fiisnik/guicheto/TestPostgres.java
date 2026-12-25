package io.github.fiisnik.guicheto;

import java.util.UUID;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

@TestConfiguration(proxyBeanMethods = false)
public class TestPostgres {

    private static final String OWNER_PASSWORD = UUID.randomUUID().toString();
    private static final String APP_PASSWORD = UUID.randomUUID().toString();
    private static final String JWT_SECRET = UUID.randomUUID().toString();

    @Bean
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer("postgres:18.7")
                .withDatabaseName("guicheto")
                .withEnv("GUICHETO_OWNER_PASSWORD", OWNER_PASSWORD)
                .withEnv("GUICHETO_APP_PASSWORD", APP_PASSWORD)
                .withCopyFileToContainer(
                        MountableFile.forHostPath("../docker/postgres/01-roles.sql"),
                        "/docker-entrypoint-initdb.d/01-roles.sql");
    }

    // No @ServiceConnection: it would connect everything with the container's superuser.
    @Bean
    DynamicPropertyRegistrar connectionProperties(PostgreSQLContainer postgres) {
        return properties -> {
            properties.add("GUICHETO_DB_URL", postgres::getJdbcUrl);
            properties.add("GUICHETO_APP_PASSWORD", () -> APP_PASSWORD);
            properties.add("GUICHETO_OWNER_PASSWORD", () -> OWNER_PASSWORD);
            properties.add("GUICHETO_JWT_SECRET", () -> JWT_SECRET);
        };
    }
}
