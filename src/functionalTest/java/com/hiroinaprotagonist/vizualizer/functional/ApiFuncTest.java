package com.hiroinaprotagonist.vizualizer.functional;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

public class ApiFuncTest {
    private static RunningApp app;
    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    @BeforeAll
    static void start() throws Exception { app = RunningApp.start(RunningApp.validEnv()); }

    @AfterAll
    static void stop() { app.close(); }

    private static HttpResponse<String> send(
            String method, String path, String... headers) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(
                URI.create("http://localhost:" + app.port + path))
                .method(method, HttpRequest.BodyPublishers.noBody());
        if (headers.length > 0) { request.headers(headers); }
        return HTTP_CLIENT.send(request.build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void invalidUsername_400_problemJson() throws Exception {
        HttpResponse<String> res = send("GET",
                "/api/github/calendar/invalid_username");

        assertThat(res.statusCode()).isEqualTo(400);
        assertThat(res.headers().firstValue("Content-Type"))
                .hasValue("application/problem+json");
        assertThat(JsonPath.<String>read(res.body(), "$.detail"))
                .isEqualTo("Invalid format provided for username");
    }

    @Test
    void unknownUsername_404() throws Exception {
        HttpResponse<String> res = send("GET",
                "/api/github/calendar/unknown-username");

        assertThat(res.statusCode()).isEqualTo(404);
        assertThat(res.headers().firstValue("Content-Type"))
                .hasValue("application/problem+json");
        assertThat(JsonPath.<String>read(res.body(), "$.detail"))
                .isEqualTo("Unsupported GitHub username provided");
    }

    @Test
    void knownUser_githubUnreachable_502_fast() throws Exception {
        long start = System.nanoTime();
        HttpResponse<String> res = send("GET",
                "/api/github/calendar/HiroinaProtagonist");

        assertThat(res.statusCode()).isEqualTo(502);
        assertThat(JsonPath.<String>read(res.body(), "$.detail"))
                .isEqualTo("Error retrieving commit data from upstream");
        assertThat(Duration.ofNanos(System.nanoTime() - start))
                .isLessThan(Duration.ofSeconds(10));
        assertThat(app.output()).contains("GitHub unreachable");
    }

    @Test
    void rawSemicolon_400_fromFilter() throws Exception {
        HttpResponse<String> res = send("GET",
                "/api/github/calendar/HiroinaProtagonist;included");

        assertThat(res.statusCode()).isEqualTo(400);
        assertThat(JsonPath.<String>read(res.body(), "$.detail"))
                .isEqualTo("Rejected for invalid format provided for username");
    }

    @Test
    //not caught by filter because of encoding
    //caught by ApiExceptionHandler handleHandlerMethodValidationException
    void encodedSemicolon_400() throws Exception {
        HttpResponse<String> res = send("GET",
                "/api/github/calendar/HiroinaProtagonist%3Bincluded");
        assertThat(res.statusCode()).isEqualTo(400);
        assertThat(JsonPath.<String>read(res.body(), "$.detail"))
                .isEqualTo("Invalid format provided for username");
    }

    @Test
    void encodedSlash_rejected_noServerFingerprint() throws Exception {
        HttpResponse<String> res = send("GET", "/api/github/calendar/a%2Fb");

        assertThat(res.statusCode()).isEqualTo(400);
        assertThat(res.body()).doesNotContainIgnoringCase("tomcat");
    }

    @Test
    void post_405_withAllowHeader() throws Exception {
        HttpResponse<String> res = send("POST",
                "/api/github/calendar/HiroinaProtagonist");

        assertThat(res.statusCode()).isEqualTo(405);
        assertThat(res.headers().firstValue("Allow")).hasValueSatisfying(
                allow -> assertThat(allow).contains("GET"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/github/calendar/invalid_username",
            "/api/github/calendar/HiroinaProtagonist"})
    void responses_nosniff_noServerHeader(String path) throws Exception {
        HttpResponse<String> res = send("GET", path);

        assertThat(res.headers().firstValue("X-Content-Type-Options"))
                .hasValue("nosniff");
        assertThat(res.headers().firstValue("Server")).isEmpty();
    }

    @Test
    void actuatorNotOnApiPort() throws Exception {
        assertThat(send("GET", "/actuator/health").statusCode())
                .isEqualTo(404);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/readyz", "/livez"})
    void probesOnApiPort_upEvenIfGitHubUnreachable_noDetails(String path) throws Exception {
        HttpResponse<String> res = send("GET", path);

        assertThat(res.statusCode()).isEqualTo(200);
        assertThat(res.body()).isEqualTo("{\"status\":\"UP\"}");
    }

    @ParameterizedTest
    @ValueSource(strings = {"https://frontend.example", "https://other.example"})
    void corsPreflight_bothConfiguredOrigins_allowed(String origin) throws Exception {
        HttpResponse<String> res = send("OPTIONS",
                "/api/github/calendar/HiroinaProtagonist",
                "Origin", origin, "Access-Control-Request-Method", "GET");

        assertThat(res.statusCode()).isEqualTo(200);
        assertThat(res.headers()
                .firstValue("Access-Control-Allow-Origin")).hasValue(origin);
    }

    @Test
    void corsPreflight_otherOrigin_403() throws Exception {
        HttpResponse<String> res = send("OPTIONS",
                "/api/github/calendar/HiroinaProtagonist",
                "Origin", "https://unconfigured.example",
                "Access-Control-Request-Method", "GET");

        assertThat(res.statusCode()).isEqualTo(403);
        assertThat(res.headers()
                .firstValue("Access-Control-Allow-Origin")).isEmpty();
    }

    @Test
    void output_neverContainsToken() throws Exception {
        send("GET", "/api/github/calendar/HiroinaProtagonist");
        assertThat(app.output())
                .doesNotContain(RunningApp.FAKE_TOKEN)
                .doesNotContain("Bearer ");
    }
}
