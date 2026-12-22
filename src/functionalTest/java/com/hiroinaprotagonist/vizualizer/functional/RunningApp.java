package com.hiroinaprotagonist.vizualizer.functional;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

final class RunningApp implements AutoCloseable {
    static final String FAKE_TOKEN = "github_pat_FuncTestToken789";

    final int port;
    final int managementPort;
    private final Process process;
    private final Path output;

    static Map<String, String> validEnv() {
        return Map.of(
                "GITHUB_TOKEN", FAKE_TOKEN,
                "GITHUB_USERNAME", "HiroinaProtagonist",
                "FRONTEND_ORIGINS", "https://frontend.example,https://other.example",
                "COMMITS_GITHUB_URL", "https://api.github.invalid/graphql");
    }

    static RunningApp start(Map<String, String> env) throws Exception {
        RunningApp app = launch(env);
        app.awaitReady(Duration.ofSeconds(60));
        return app;
    }

    static RunningApp launch(Map<String, String> env) throws IOException {
        int port = freePort();
        int managementPort = freePort();
        Path workDir = Files.createTempDirectory("vizualizer-ft");
        Path output = workDir.resolve("app.log");

        ProcessBuilder processBuilder = new ProcessBuilder(javaExecutable(), "-jar",
                System.getProperty("functional.jar"))
                .directory(workDir.toFile())
                .redirectErrorStream(true)
                .redirectOutput(output.toFile());

        String jar = Objects.requireNonNull(System.getProperty("functional.jar"),
                "functional.jar is not set: run with ./gradlew functionalTest");

        Map<String, String> processEnv = processBuilder.environment();
        Map<String, String> keep = new HashMap<>();

        for (String name: List.of("SystemRoot", "PATH", "TEMP", "TMP")) {
            String value = processEnv.get(name);
            if (value != null) { keep.put(name, value); }
        }

        processEnv.clear();
        processEnv.putAll(keep);
        processEnv.putAll(env);
        processEnv.put("SERVER_PORT", String.valueOf(port));
        processEnv.put("MANAGEMENT_SERVER_PORT", String.valueOf(managementPort));

        return new RunningApp(processBuilder.start(), output, port, managementPort);
    }

    private RunningApp(Process process, Path output, int port, int managementPort) {
        this.process = process;
        this.output = output;
        this.port = port;
        this.managementPort = managementPort;
    }

    private void awaitReady(Duration timeout) throws Exception {
        HttpClient httpClient = HttpClient.newHttpClient();
        URI readiness = URI.create(
                "http://localhost:" + managementPort + "/actuator/health/readiness");
        Instant deadline = Instant.now().plus(timeout);
        while (Instant.now().isBefore(deadline)) {
            if (!process.isAlive()) {
                throw new IllegalStateException("App exited during startup:\n" + output());
            }
            try {
                if (httpClient.send(HttpRequest.newBuilder(readiness).build(),
                        HttpResponse.BodyHandlers.discarding()).statusCode() == 200) {
                    return;
                }
            } catch (IOException portNotYetOpen) {
                //port not yet open
            }
            Thread.sleep(250);
        }
        throw new IllegalStateException("App not ready in " + timeout + ":\n" + output());
    }

    int awaitExit(Duration timeout) throws InterruptedException {
        if (!process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
            throw new IllegalStateException("App still running after " + timeout);
        }
        return process.exitValue();
    }

    String output() throws IOException {
        return Files.readString(output);
    }

    @Override
    public void close() {
        process.destroy();
        try {
            if (!process.waitFor(10, TimeUnit.SECONDS)) {
                process.destroyForcibly();
            }
        } catch (InterruptedException e) {
            process.destroyForcibly();
            Thread.currentThread().interrupt();
        }
    }

    private static int freePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    private static String javaExecutable() {
        return ProcessHandle.current().info().command().orElse("java");
    }
}
