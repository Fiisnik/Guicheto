package io.github.fiisnik.guicheto.shops;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;

import com.jayway.jsonpath.JsonPath;
import com.zaxxer.hikari.HikariDataSource;
import io.github.fiisnik.guicheto.TestDatabase;
import io.github.fiisnik.guicheto.TestPostgres;
import io.github.fiisnik.guicheto.shared.ShopId;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import({TestPostgres.class, TestDatabase.class, MerchantLogInIT.ManagementPage.class})
@ExtendWith(OutputCaptureExtension.class)
class MerchantLogInIT {

    private static final String PASSWORD = "apple-tart";
    private static final String LOGIN = "/api/merchant/login";
    private static final String MANAGEMENT = "/api/merchant/test-page";
    private static final String MANAGEMENT_WITHOUT_SHOP = "/api/merchant/test-page-without-shop";

    @LocalServerPort
    private int port;

    @Autowired
    private TestDatabase database;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private HikariDataSource connectionPool;

    @MockitoSpyBean
    private PasswordEncoder passwordEncoder;

    private UUID shopId;
    private UUID accountId;
    private String email;

    @BeforeEach
    void create_an_account() {
        email = UUID.randomUUID() + "@bakery.example";
        shopId = database.createShop();
        accountId = database.createAccount(shopId, email, PASSWORD);
    }

    @Test
    void the_token_holds_the_account_and_its_shop_for_twelve_hours() throws Exception {
        var response = logIn(email, PASSWORD);

        assertThat(response.statusCode()).isEqualTo(200);
        var claims = claims(token(response));
        assertThat(JsonPath.<String>read(claims, "$.sub")).isEqualTo(accountId.toString());
        assertThat(JsonPath.<String>read(claims, "$.shop_id")).isEqualTo(shopId.toString());
        assertThat(JsonPath.<String>read(claims, "$.iss")).isEqualTo("guicheto");
        long issuedAt = JsonPath.<Number>read(claims, "$.iat").longValue();
        long expiresAt = JsonPath.<Number>read(claims, "$.exp").longValue();
        assertThat(Duration.ofSeconds(expiresAt - issuedAt)).isEqualTo(Duration.ofHours(12));
        assertThat(Instant.parse(JsonPath.<String>read(response.body(), "$.expiresAt")))
                .isEqualTo(Instant.ofEpochSecond(expiresAt));
    }

    @Test
    void the_token_opens_the_management_page_of_its_shop() throws Exception {
        var response = openManagement(token(logIn(email, PASSWORD)));

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEqualTo(shopId.toString());
    }

    @Test
    void the_case_of_the_email_does_not_matter() throws Exception {
        assertThat(logIn(email.toUpperCase(Locale.ROOT), PASSWORD).statusCode()).isEqualTo(200);
    }

    @Test
    void an_unknown_email_and_a_wrong_password_get_the_same_response() throws Exception {
        var wrongPassword = logIn(email, "wrong");
        var unknownEmail = logIn("unknown-" + email, "wrong-too");

        assertThat(wrongPassword.statusCode()).isEqualTo(401);
        assertThat(unknownEmail.statusCode()).isEqualTo(401);
        assertThat(unknownEmail.body()).isEqualTo(wrongPassword.body());
        assertThat(contentType(unknownEmail)).isEqualTo(contentType(wrongPassword));
        assertThat(JsonPath.<String>read(unknownEmail.body(), "$.detail")).isEqualTo("Incorrect email or password.");
        verify(passwordEncoder).matches(eq("wrong"), startsWith("{bcrypt}$2a$10$"));
        verify(passwordEncoder).matches(eq("wrong-too"), startsWith("{bcrypt}$2a$10$"));
    }

    @Test
    void no_database_connection_is_held_while_hashing() throws Exception {
        var held = new AtomicInteger(-1);
        doAnswer(call -> {
                    held.set(connectionPool.getHikariPoolMXBean().getActiveConnections());
                    return call.callRealMethod();
                })
                .when(passwordEncoder)
                .matches(any(), any());

        assertThat(logIn(email, PASSWORD).statusCode()).isEqualTo(200);
        assertThat(held).hasValue(0);
    }

    @Test
    void a_shop_sent_in_the_request_is_ignored() throws Exception {
        var otherShop = database.createShop();
        var body = """
                {"email": "%s", "password": "%s", "shop": "%s", "shopId": "%s", "shop_id": "%s"}
                """.formatted(email, PASSWORD, otherShop, otherShop, otherShop);

        var response = post(LOGIN + "?shopId=" + otherShop, body);
        assertThat(response.statusCode()).isEqualTo(200);

        var page = get(MANAGEMENT + "?shopId=" + otherShop + "&value=" + otherShop, token(response));
        assertThat(page.body()).isEqualTo(shopId.toString());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "",
                "{",
                "{}",
                "{\"email\": \"\", \"password\": \"x\"}",
                "{\"email\": \"lea@bakery.example\"}",
                "{\"email\": \"not-an-email\", \"password\": \"x\"}"
            })
    void an_invalid_request_is_refused_without_technical_details(String body) throws Exception {
        var response = post(LOGIN, body);

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(contentType(response)).isEqualTo("application/problem+json");
        assertThat(JsonPath.<String>read(response.body(), "$.title")).isEqualTo("Invalid request");
        assertThat(JsonPath.<String>read(response.body(), "$.detail"))
                .isIn("The request is incomplete or malformed.", "The email address is not valid.");
    }

    @Test
    void an_invalid_request_says_which_field_to_fix() throws Exception {
        var response = post(LOGIN, "{\"email\": \"%s\"}".formatted(email));

        assertThat(JsonPath.<String>read(response.body(), "$.fields.password")).isEqualTo("The password is required.");
    }

    @Test
    void the_management_page_is_refused_without_a_token() throws Exception {
        assertTokenRefused(openManagement(null));
    }

    @Test
    void a_management_page_that_ignores_the_shop_also_requires_a_token() throws Exception {
        assertTokenRefused(get(MANAGEMENT_WITHOUT_SHOP, null));
        assertThat(get(MANAGEMENT_WITHOUT_SHOP, token(logIn(email, PASSWORD))).statusCode())
                .isEqualTo(200);
    }

    @Test
    void a_password_that_only_starts_like_a_long_one_is_refused() throws Exception {
        var longPassword = "é".repeat(36);
        var longEmail = "long-" + email;
        database.createAccount(shopId, longEmail, longPassword);

        assertThat(logIn(longEmail, longPassword).statusCode()).isEqualTo(200);
        assertPasswordInvalid(logIn(longEmail, longPassword + "WRONG"));
        assertPasswordInvalid(logIn("unknown-" + email, longPassword + "WRONG"));
    }

    @Test
    void a_password_repeated_after_a_null_character_is_refused() throws Exception {
        assertPasswordInvalid(logIn(email, PASSWORD + "\\u0000" + PASSWORD));
    }

    @Test
    void an_old_token_does_not_prevent_a_new_login() throws Exception {
        var past = Instant.now().minusSeconds(60);
        var expired = forge(jwtEncoder, claims -> claims.issuedAt(past).expiresAt(past.plusSeconds(1)));

        for (var oldToken : List.of(expired, "unreadable")) {
            assertThat(logIn(email, PASSWORD, oldToken).statusCode()).isEqualTo(200);
            assertTokenRefused(openManagement(oldToken));
            assertTokenRefused(get(LOGIN, oldToken));
        }
    }

    @Test
    void a_malformed_address_is_not_reported_as_a_missing_login() throws Exception {
        assertThat(get("/api//merchant/x", null).statusCode()).isEqualTo(400);
    }

    @Test
    void a_modified_token_is_refused() throws Exception {
        var token = token(logIn(email, PASSWORD));
        var parts = token.split("\\.");
        var otherShop =
                claims(token).replace(shopId.toString(), UUID.randomUUID().toString());

        assertTokenRefused(openManagement(parts[0] + "." + base64(otherShop) + "." + parts[2]));
    }

    @Test
    void an_unsigned_token_is_refused() throws Exception {
        var claims = claims(token(logIn(email, PASSWORD)));

        assertTokenRefused(openManagement(base64("{\"alg\":\"none\",\"typ\":\"JWT\"}") + "." + base64(claims) + "."));
    }

    @Test
    void a_token_forged_with_the_right_key_and_claims_is_accepted() throws Exception {
        assertThat(openManagement(forge(jwtEncoder, claims -> {})).statusCode()).isEqualTo(200);
    }

    @Test
    void a_token_signed_with_another_key_is_refused() throws Exception {
        var otherKey = new SecretKeySpec("y".repeat(32).getBytes(StandardCharsets.UTF_8), "HmacSHA256");

        assertTokenRefused(
                openManagement(forge(NimbusJwtEncoder.withSecretKey(otherKey).build(), claims -> {})));
    }

    @Test
    void an_expired_token_is_refused_without_delay() throws Exception {
        var now = Instant.now();

        assertTokenRefused(openManagement(forge(
                jwtEncoder, claims -> claims.issuedAt(now.minusSeconds(60)).expiresAt(now.minusSeconds(2)))));
    }

    @Test
    void a_token_without_an_expiry_is_refused() throws Exception {
        assertTokenRefused(openManagement(forge(jwtEncoder, claims -> claims.claims(values -> values.remove("exp")))));
    }

    @Test
    void a_token_from_another_issuer_is_refused() throws Exception {
        assertTokenRefused(openManagement(forge(jwtEncoder, claims -> claims.issuer("elsewhere"))));
    }

    @Test
    void a_token_without_a_valid_shop_is_refused() throws Exception {
        assertTokenRefused(
                openManagement(forge(jwtEncoder, claims -> claims.claims(values -> values.remove("shop_id")))));
        assertTokenRefused(openManagement(forge(jwtEncoder, claims -> claims.claim("shop_id", "bakery"))));
    }

    @Test
    void a_valid_token_does_not_open_an_unlisted_address() throws Exception {
        var token = token(logIn(email, PASSWORD));

        assertThat(get("/actuator/env", token).statusCode()).isEqualTo(403);
        assertThat(get("/api/merchant/unknown", token).statusCode()).isEqualTo(404);
    }

    @Test
    void the_logs_show_no_email_password_or_token(CapturedOutput logs) throws Exception {
        var token = token(logIn(email, PASSWORD));
        openManagement(token);
        openManagement(token + "x");
        logIn(email, "wrong-secret");
        logIn(email, "too-long".repeat(20));

        assertThat(logs.getAll()).doesNotContain(email, PASSWORD, token, "wrong-secret", "too-long");
    }

    private void assertTokenRefused(HttpResponse<String> response) {
        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(contentType(response)).isEqualTo("application/problem+json");
        assertThat(response.headers().firstValue("WWW-Authenticate")).hasValue("Bearer");
        assertThat(JsonPath.<String>read(response.body(), "$.detail"))
                .isEqualTo("This address requires a valid login.");
    }

    private void assertPasswordInvalid(HttpResponse<String> response) {
        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(JsonPath.<String>read(response.body(), "$.detail"))
                .isEqualTo("The password is too long or contains a forbidden character.");
    }

    private String forge(JwtEncoder encoder, Consumer<JwtClaimsSet.Builder> change) {
        var now = Instant.now();
        var claims = JwtClaimsSet.builder()
                .issuer("guicheto")
                .subject(accountId.toString())
                .claim("shop_id", shopId.toString())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(60));
        change.accept(claims);
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
    }

    private HttpResponse<String> logIn(String email, String password) throws Exception {
        return post(LOGIN, credentials(email, password));
    }

    private HttpResponse<String> logIn(String email, String password, String token) throws Exception {
        return send(postRequest(LOGIN, credentials(email, password)).header("Authorization", "Bearer " + token));
    }

    private static String credentials(String email, String password) {
        return "{\"email\": \"%s\", \"password\": \"%s\"}".formatted(email, password);
    }

    private HttpResponse<String> post(String path, String body) throws Exception {
        return send(postRequest(path, body));
    }

    private HttpRequest.Builder postRequest(String path, String body) {
        return HttpRequest.newBuilder(uri(path))
                .header("Content-Type", "application/json")
                .POST(BodyPublishers.ofString(body));
    }

    private HttpResponse<String> openManagement(String token) throws Exception {
        return get(MANAGEMENT, token);
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        var request = HttpRequest.newBuilder(uri(path));
        return send(token == null ? request : request.header("Authorization", "Bearer " + token));
    }

    private HttpResponse<String> send(HttpRequest.Builder request) throws IOException, InterruptedException {
        try (var client = HttpClient.newHttpClient()) {
            return client.send(request.build(), BodyHandlers.ofString());
        }
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }

    private static String token(HttpResponse<String> response) {
        return JsonPath.read(response.body(), "$.token");
    }

    private static String claims(String token) {
        return new String(Base64.getUrlDecoder().decode(token.split("\\.")[1]), StandardCharsets.UTF_8);
    }

    private static String base64(String text) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }

    private static String contentType(HttpResponse<String> response) {
        return response.headers().firstValue("Content-Type").orElse("");
    }

    // @TestComponent: without it, the other tests would pick up this address too.
    @TestComponent
    @RestController
    static class ManagementPage {

        @GetMapping(MANAGEMENT)
        String show(ShopId shopId) {
            return shopId.value().toString();
        }

        @GetMapping(MANAGEMENT_WITHOUT_SHOP)
        String show() {
            return "open";
        }
    }
}
