package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.config.cors.FrontendProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.validation.BindValidationException;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;

import static com.hiroinaprotagonist.vizualizer.util.TestConstants.FRONTEND_ORIGIN;
import static com.hiroinaprotagonist.vizualizer.util.TestConstants.NOT_FRONTEND_ORIGIN;
import static org.assertj.core.api.Assertions.assertThat;

class FrontendPropertiesTest {
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(Config.class);

    @EnableConfigurationProperties({FrontendProperties.class})
    static class Config {}

    private static final String COMMITS_FRONTEND_ORIGINS = "commits.frontend.origins";

    @ParameterizedTest
    @ValueSource(strings = {FRONTEND_ORIGIN, NOT_FRONTEND_ORIGIN})
    void startupSucceeds_validProperty(String origin) {
        runner.withPropertyValues(COMMITS_FRONTEND_ORIGINS + "=" + origin)
                .run(context -> assertThat(context).hasNotFailed());

    }

    @Test
    void startupSucceeds_multipleOrigins() {
        runner.withPropertyValues(COMMITS_FRONTEND_ORIGINS + "="
                        + FRONTEND_ORIGIN + "," + NOT_FRONTEND_ORIGIN)
                .run(context ->
                        assertThat(context.getBean(FrontendProperties.class).origins())
                                .containsExactly(FRONTEND_ORIGIN, NOT_FRONTEND_ORIGIN));

    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "not-a-url"})
    void startupFails_emptyOrInvalidProperty(String origin) {
        runner.withPropertyValues(
                        COMMITS_FRONTEND_ORIGINS + "=" + origin)
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().isInstanceOf(BindValidationException.class));
    }

    @Test
    void startupFails_missingProperty() {
        runner.run(context -> assertThat(context).hasFailed()
                .getFailure().rootCause().isInstanceOf(BindValidationException.class));
    }
}
