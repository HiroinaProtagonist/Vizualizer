package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.config.GitHubProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.validation.BindValidationException;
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
    void missingToken_failsAtStartup() {
        runner.withPropertyValues(
                        "commits.github.url=https://api.github.com/graphql",
                        "commits.github.token=${GITHUB_TOKEN_NOT_SET_TO_TEST_FAILURE:}")
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().isInstanceOf(BindValidationException.class));
    }

    @Test
    void unconvertedPlaceholder_failsAtStartup() {
        runner.withPropertyValues(
                        "commits.github.url=https://api.github.com/graphql",
                        "commits.github.token=${GITHUB_TOKEN_UNSET_TO_TEST_FAILURE_NO_EMPTY_VALUE}")
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().isInstanceOf(BindValidationException.class));
    }

    @Test
    void IncorrectToken_failsAtStartup() {
        runner.withPropertyValues(
                        "commits.github.url=https://api.github.com/graphql",
                        "commits.github.token=github_git_TestTokenabc357")
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().isInstanceOf(BindValidationException.class));
    }

    @ParameterizedTest
    @ValueSource(strings={"invalid_url", ""})
    void BlankOrInvalidUrl_failsAtStartup(String url) {
        runner.withPropertyValues(
                        "commits.github.url="+url,
                        "commits.github.token=github_pat_TestTokenabc357")
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().isInstanceOf(BindValidationException.class));
    }

    @ParameterizedTest
    @ValueSource(strings={"https://api.github.com/graphql", "https://api"})
    void validUrlFormat_validToken_succeeds(String url) {
        runner.withPropertyValues(
                "commits.github.url="+url,
                        "commits.github.token=github_pat_TestTokenabc357")
                .run(context -> assertThat(context).hasNotFailed());
    }
}
