package com.hiroinaprotagonist.vizualizer.functional;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class StartupFuncTest {
    static Stream<Arguments> incorrectConfig() {
        Map<String, String> valid = RunningApp.validEnv();
        return Stream.of(
                Arguments.arguments("missing token", remove(valid, "GITHUB_TOKEN"), "commits.github"),
                Arguments.arguments("invalid token", add(valid, "GITHUB_TOKEN", "ghp_NotAPatToken789"),
                        "commits.github"),
                Arguments.arguments("missing username", remove(valid, "GITHUB_USERNAME"), "commits.github"),
                Arguments.arguments("missing origins", remove(valid, "FRONTEND_ORIGINS"), "commits.frontend"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("incorrectConfig")
    void incorrectConfig_exitsNonZero_namesProperty_neverPrintsToken(
            String name, Map<String, String> env, String expectedPrefix) throws Exception {
        try (RunningApp app = RunningApp.launch(env)) {
            assertThat(app.awaitExit(Duration.ofSeconds(60))).isNotZero();
            assertThat(app.output())
                    .contains("APPLICATION FAILED TO START")
                    .contains(expectedPrefix)
                    .doesNotContain("ghp_NotAPatToken789")
                    .doesNotContain(RunningApp.FAKE_TOKEN);
        }
    }

    private static Map<String, String> remove(Map<String, String> env, String key) {
        Map<String, String> copy = new HashMap<>(env);
        copy.remove(key);
        return copy;
    }

    private static Map<String, String> add(Map<String, String> env, String key, String value) {
        Map<String, String> copy = new HashMap<>(env);
        copy.put(key, value);
        return copy;
    }
}
