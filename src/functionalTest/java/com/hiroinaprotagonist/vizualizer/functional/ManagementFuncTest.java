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

import static org.assertj.core.api.Assertions.assertThat;

public class ManagementFuncTest {
    private static RunningApp app;
    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    @BeforeAll
    static void start() throws Exception { app = RunningApp.start(RunningApp.validEnv()); }

    @AfterAll
    static void stop() { app.close(); }

    private static HttpResponse<String> send(String method, String path, String... headers) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(
                        URI.create("http://localhost:" + app.managementPort + path))
                .method(method, HttpRequest.BodyPublishers.noBody());
        if (headers.length > 0) { request.headers(headers); }
        return HTTP_CLIENT.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void readiness_up_evenIfGitHubUnreachable() throws Exception {
        HttpResponse<String> res = send("GET", "/actuator/health/readiness");

        assertThat(res.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<String>read(res.body(), "$.status"))
                .isEqualTo("UP");
    }

    @Test
    void liveness_up() throws Exception {
        assertThat(send("GET", "/actuator/health/liveness")
                .statusCode()).isEqualTo(200);
    }

    @Test
    void gitHubGroup_down_noDetails() throws Exception {
        HttpResponse<String> res = send("GET", "/actuator/health/github");

        assertThat(res.statusCode()).isEqualTo(503);
        assertThat(res.body()).isEqualTo("{\"status\":\"DOWN\"}");
    }

    @Test
    void rootHealth_downWhenGitHubDown() throws Exception {
        assertThat(send("GET", "/actuator/health").statusCode()).isEqualTo(503);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/actuator/env", "/actuator/beans",
            "/actuator/info", "/actuator/metrics"})
    void onlyHealthExposed(String path) throws Exception {
        assertThat(send("GET", path).statusCode()).isEqualTo(404);
    }
}
