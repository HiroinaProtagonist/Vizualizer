package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.config.GitHubUsername;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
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
    void missingUsernameFailsAtStartup_failure() {
        runner.withPropertyValues("commits.github.username=commits.github.username=${GITHUB_USERNAME_NOT_SET_TO_TEST_FAILURE:}")
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().hasMessageContaining("user"));
    }

    @Test
    void incorrectUsernameFailsAtStartup_failure() {
        runner.withPropertyValues("commits.github.username=${GITHUB_USERNAME:INCORRECT_USERNAME}")
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().hasMessageContaining("user"));
    }

    @Test
    void uninterpretedUsernameFailsAtStartup_failure() {
        runner.withPropertyValues("commits.github.username=${GITHUB_USERNAME_NOT_SET_TO_TEST_FAILURE}")
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().hasMessageContaining("user"));
    }

    @Test
    void correctUsernameSucceeds_success() {
        runner.withPropertyValues("commits.github.username=${GITHUB_USERNAME:HiroinaProtagonist}")
                .run(context -> assertThat(context).hasNotFailed());
    }
}
