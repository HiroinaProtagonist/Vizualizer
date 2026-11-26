package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.config.GitHubProperties;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

public class GitHubPropertiesTest {
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(Config.class);

    @EnableConfigurationProperties({GitHubProperties.class})
    static class Config {}

    @Test
    void missingTokenFailsAtStartup_failure() {
        runner.withPropertyValues(
                        "commits.github.url=https://api.github.com/graphql",
                        "commits.github.token=${GITHUB_TOKEN_NOT_SET_TO_TEST_FAILURE:}")
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().hasMessageContaining("token"));
    }

    @Test
    void unconvertedPlaceholderFailsAtStartup_failure() {
        runner.withPropertyValues(
                        "commits.github.url=https://api.github.com/graphql",
                        "commits.github.token=${GITHUB_TOKEN_UNSET_TO_TEST_FAILURE_NO_EMPTY_VALUE}")
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().hasMessageContaining("token"));
    }

    @Test
    void correctTokenSucceeds_success() {
        runner.withPropertyValues(
                "commits.github.url=https://api.github.com/graphql",
                        "commits.github.token=github_pat_TestTokenabc357")
                .run(context -> assertThat(context).hasNotFailed());
    }
}
