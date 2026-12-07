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

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Objects;

import static com.hiroinaprotagonist.vizualizer.config.GitHubProperties.INVALID_INPUT_PROVIDED_VALID_AUTH_INPUT_REQUIRED;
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
    void toString_masksToken() {
        //when
        //then
        assertThat(new GitHubProperties(GITHUB_URL, GITHUB_TOKEN).toString())
                .doesNotContain(GITHUB_TOKEN)
                .contains("*******");
    }

    @Test
    void invalidToken_startupFailure_DoesNotLeakToken() {
        //given
        String invalidToken = "github_git_TestTokenabc357";

        //when
        //then
        runner.withPropertyValues(
                        CORRECT_GITHUB_URL_PROPERTY,
                        COMMITS_GITHUB_TOKEN + "=" + invalidToken)
                .run(context -> {
                    assertThat(context).hasFailed()
                            .getFailure().rootCause().isInstanceOf(BindValidationException.class);

                    StringWriter trace = new StringWriter();
                    Objects.requireNonNull(
                            context.getStartupFailure())
                            .printStackTrace(new PrintWriter(trace));
                    assertThat(trace.toString())
                            .contains(INVALID_INPUT_PROVIDED_VALID_AUTH_INPUT_REQUIRED)
                            .doesNotContain(invalidToken);
                });
    }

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

    @ParameterizedTest
    @ValueSource(strings = {"github_git_TestTokenabc357", "ghp_TestTokenabc357"
            , "github_pat_", "github_pata", "github_pat_abc def",
            "\"github_pat_abc357\"", "github_pat_abc-def"})
    void incorrectToken_failsAtStartup(String token) {
        runner.withPropertyValues(
                        CORRECT_GITHUB_URL_PROPERTY,
                        COMMITS_GITHUB_TOKEN + "=" + token)
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().isInstanceOf(BindValidationException.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid_url", "", "http://api", "http://api.github.com/graphql"})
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
    @ValueSource(strings = {GITHUB_TOKEN, "github_pat_abcde"})
    void validUrl_validTokenFormat_succeeds(String token) {
        runner.withPropertyValues(
                        CORRECT_GITHUB_URL_PROPERTY,
                        COMMITS_GITHUB_TOKEN + "=" + token)
                .run(context -> assertThat(context).hasNotFailed());
    }
}
