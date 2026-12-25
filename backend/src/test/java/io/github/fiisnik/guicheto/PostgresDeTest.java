package io.github.fiisnik.guicheto;

import java.util.UUID;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

@TestConfiguration(proxyBeanMethods = false)
public class PostgresDeTest {

    private static final String MOT_DE_PASSE_PROPRIETAIRE = UUID.randomUUID().toString();
    private static final String MOT_DE_PASSE_APP = UUID.randomUUID().toString();

    @Bean
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer("postgres:18.7")
                .withDatabaseName("guicheto")
                .withEnv("GUICHETO_PROPRIETAIRE_MOT_DE_PASSE", MOT_DE_PASSE_PROPRIETAIRE)
                .withEnv("GUICHETO_APP_MOT_DE_PASSE", MOT_DE_PASSE_APP)
                .withCopyFileToContainer(
                        MountableFile.forHostPath("../docker/postgres/01-roles.sql"),
                        "/docker-entrypoint-initdb.d/01-roles.sql");
    }

    // Pas de @ServiceConnection : elle connecterait tout avec le superutilisateur du conteneur.
    @Bean
    DynamicPropertyRegistrar connexions(PostgreSQLContainer postgres) {
        return proprietes -> {
            proprietes.add("GUICHETO_BASE_URL", postgres::getJdbcUrl);
            proprietes.add("GUICHETO_APP_MOT_DE_PASSE", () -> MOT_DE_PASSE_APP);
            proprietes.add("GUICHETO_PROPRIETAIRE_MOT_DE_PASSE", () -> MOT_DE_PASSE_PROPRIETAIRE);
        };
    }
}
