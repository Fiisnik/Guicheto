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
@Import(PostgresDeTest.class)
class DroitsBaseIT {

    @Autowired
    private JdbcTemplate application;

    @Autowired
    private Flyway flyway;

    @Test
    void l_application_utilise_le_role_limite() {
        assertThat(application.queryForObject("SELECT current_user", String.class))
                .isEqualTo("guicheto_app");
        assertThat(application.queryForObject(
                        "SELECT rolsuper OR rolbypassrls OR rolcreatedb OR rolcreaterole FROM pg_roles WHERE rolname = current_user",
                        Boolean.class))
                .isFalse();
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "boutiques",
                "catalogue",
                "creneaux",
                "commandes",
                "paiements",
                "notifications",
                "public",
                "pg_temp"
            })
    void l_application_ne_peut_pas_creer_de_table(String schema) {
        assertThatThrownBy(() -> application.execute("CREATE TABLE " + schema + ".interdite (id int)"))
                .isInstanceOf(PermissionDeniedDataAccessException.class);
    }

    @Test
    void l_application_ne_peut_pas_creer_de_schema() {
        assertThatThrownBy(() -> application.execute("CREATE SCHEMA interdit"))
                .isInstanceOf(PermissionDeniedDataAccessException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"boutiques", "catalogue", "creneaux", "commandes", "paiements", "notifications"})
    void l_application_peut_utiliser_une_table_creee_par_une_migration(String schema) {
        var proprietaire = new JdbcTemplate(flyway.getConfiguration().getDataSource());
        var table = schema + ".essai_droits";
        proprietaire.execute("CREATE TABLE " + table + " (valeur int)");
        try {
            application.update("INSERT INTO " + table + " VALUES (1)");
            application.update("UPDATE " + table + " SET valeur = 2");
            assertThat(application.queryForObject("SELECT valeur FROM " + table, Integer.class))
                    .isEqualTo(2);
            assertThat(application.update("DELETE FROM " + table)).isEqualTo(1);
            assertThatThrownBy(() -> application.execute("DROP TABLE " + table))
                    .isInstanceOf(PermissionDeniedDataAccessException.class);
        } finally {
            proprietaire.execute("DROP TABLE " + table);
        }
    }
}
