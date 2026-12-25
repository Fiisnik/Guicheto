package io.github.fiisnik.guicheto;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(PostgresDeTest.class)
class DemarrageIT {

    @LocalServerPort
    private int port;

    @Test
    void l_application_repond_qu_elle_est_en_bonne_sante() throws Exception {
        var reponse = lire("/actuator/health");

        assertThat(reponse.statusCode()).isEqualTo(200);
        assertThat(reponse.body()).contains("\"status\":\"UP\"");
    }

    @Test
    void la_description_de_l_api_est_publique() throws Exception {
        assertThat(lire("/v3/api-docs").statusCode()).isEqualTo(200);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/", "/actuator", "/actuator/env", "/une-adresse-inconnue"})
    void le_reste_est_refuse_sans_connexion(String adresse) throws Exception {
        assertThat(lire(adresse).statusCode()).isEqualTo(401);
    }

    private HttpResponse<String> lire(String adresse) throws IOException, InterruptedException {
        var demande = HttpRequest.newBuilder(URI.create("http://localhost:" + port + adresse))
                .build();
        try (var client = HttpClient.newHttpClient()) {
            return client.send(demande, BodyHandlers.ofString());
        }
    }
}
