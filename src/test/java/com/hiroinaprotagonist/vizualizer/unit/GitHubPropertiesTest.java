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

import static com.hiroinaprotagonist.vizualizer.util.TestConstants.GITHUB_TOKEN;
import static com.hiroinaprotagonist.vizualizer.util.TestConstants.GITHUB_URL;
import static org.assertj.core.api.Assertions.assertThat;

class GitHubPropertiesTest {
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(Config.class);

    @EnableConfigurationProperties({GitHubProperties.class})
    static class Config {}

    private static final String COMMITS_GITHUB_TOKEN = "commits.github.token";
    private static final String COMMITS_GITHUB_URL = "commits.github.url";

    private static final String CORRECT_GITHUB_TOKEN_PROPERTY =
            COMMITS_GITHUB_TOKEN + "=" + GITHUB_TOKEN;

    private static final String CORRECT_GITHUB_URL_PROPERTY =
            COMMITS_GITHUB_URL + "=" + GITHUB_URL;

    @Test
    void missingToken_failsAtStartup() {
        runner.withPropertyValues(
                        CORRECT_GITHUB_URL_PROPERTY,
                        COMMITS_GITHUB_TOKEN + "=${GITHUB_TOKEN_NOT_SET_TO_TEST_FAILURE:}")
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().isInstanceOf(BindValidationException.class));
    }

    @Test
    void unconvertedPlaceholder_failsAtStartup() {
        runner.withPropertyValues(
                        CORRECT_GITHUB_URL_PROPERTY,
                        COMMITS_GITHUB_TOKEN + "=${GITHUB_TOKEN_UNSET_TO_TEST_FAILURE_NO_EMPTY_VALUE}")
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().isInstanceOf(BindValidationException.class));
    }

    @Test
    void incorrectToken_failsAtStartup() {
        runner.withPropertyValues(
                        CORRECT_GITHUB_URL_PROPERTY,
                        COMMITS_GITHUB_TOKEN + "=github_git_TestTokenabc357")
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().isInstanceOf(BindValidationException.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid_url", ""})
    void blankOrInvalidUrl_failsAtStartup(String url) {
        runner.withPropertyValues(
                        COMMITS_GITHUB_URL + "=" + url,
                        CORRECT_GITHUB_TOKEN_PROPERTY)
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().isInstanceOf(BindValidationException.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"https://api.github.com/graphql", "https://api"})
    void validUrlFormat_validToken_succeeds(String url) {
        runner.withPropertyValues(
                        COMMITS_GITHUB_URL + "=" + url,
                        CORRECT_GITHUB_TOKEN_PROPERTY)
                .run(context -> assertThat(context).hasNotFailed());
    }

    @ParameterizedTest
    @ValueSource(strings = {GITHUB_TOKEN, "ghp_TestTokenabc357"})
    void validUrl_validTokenFormat_succeeds(String token) {
        runner.withPropertyValues(
                        CORRECT_GITHUB_URL_PROPERTY,
                        COMMITS_GITHUB_TOKEN + "=" + token)
                .run(context -> assertThat(context).hasNotFailed());
    }
}
