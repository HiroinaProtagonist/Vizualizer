package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.config.GitHubUsername;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.validation.BindValidationException;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

public class GitHubUsernameTest {
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(Config.class);

    @EnableConfigurationProperties({GitHubUsername.class})
    static class Config{}

    @Test
    void uninterpretedUsernameFailsAtStartup_failure() {
        runner.withPropertyValues(
                "commits.github.username=${GITHUB_USERNAME_NOT_SET_TO_TEST_FAILURE}")
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().isInstanceOf(BindValidationException.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "INVALID_USERNAME", "-InvaliD-USERNAME",
            "invalid-USERNAME-", "invalid--USERNAME", "1234567890123456789012345678901234567890"})
    void missingOrInvalidUsername_failsAtStartup(String username) {
        runner.withPropertyValues("commits.github.username=" + username)
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().isInstanceOf(BindValidationException.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"HiroinaProtagonist", "v", "validusername", "valid-username",
            "123456789012345678901234567890123456789"})
    void validUsername_succeedsAtStartup(String username) {
        runner.withPropertyValues("commits.github.username=" + username)
                .run(context -> assertThat(context).hasNotFailed());
    }
}
