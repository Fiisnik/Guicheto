package io.github.fiisnik.guicheto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.PermissionDeniedDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
@Import(TestPostgres.class)
class DatabaseGrantsIT {

    @Autowired
    private JdbcTemplate app;

    @Autowired
    private Flyway flyway;

    @Test
    void the_application_uses_the_restricted_role() {
        assertThat(app.queryForObject("SELECT current_user", String.class)).isEqualTo("guicheto_app");
        assertThat(app.queryForObject(
                        "SELECT rolsuper OR rolbypassrls OR rolcreatedb OR rolcreaterole FROM pg_roles WHERE rolname = current_user",
                        Boolean.class))
                .isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"shops", "catalog", "slots", "orders", "payments", "notifications", "public", "pg_temp"})
    void the_application_cannot_create_a_table(String schema) {
        assertThatThrownBy(() -> app.execute("CREATE TABLE " + schema + ".forbidden (id int)"))
                .isInstanceOf(PermissionDeniedDataAccessException.class);
    }

    @Test
    void the_application_cannot_create_a_schema() {
        assertThatThrownBy(() -> app.execute("CREATE SCHEMA forbidden"))
                .isInstanceOf(PermissionDeniedDataAccessException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"shops", "catalog", "slots", "orders", "payments", "notifications"})
    void the_application_can_use_a_table_created_by_a_migration(String schema) {
        var owner = new JdbcTemplate(flyway.getConfiguration().getDataSource());
        var table = schema + ".grants_check";
        owner.execute("CREATE TABLE " + table + " (amount int)");
        try {
            app.update("INSERT INTO " + table + " VALUES (1)");
            app.update("UPDATE " + table + " SET amount = 2");
            assertThat(app.queryForObject("SELECT amount FROM " + table, Integer.class))
                    .isEqualTo(2);
            assertThat(app.update("DELETE FROM " + table)).isEqualTo(1);
            assertThatThrownBy(() -> app.execute("DROP TABLE " + table))
                    .isInstanceOf(PermissionDeniedDataAccessException.class);
        } finally {
            owner.execute("DROP TABLE " + table);
        }
    }
}
