package com.hiroinaprotagonist.vizualizer.config.health;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static com.hiroinaprotagonist.vizualizer.config.Constants.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class GitHubHealthIndicator implements HealthIndicator {

    public static final String RATE_LIMIT_DOCUMENT_NAME = "rate_limits";
    public static final String RATE_LIMIT_REMAINING_PATH = "rateLimit.remaining";
    public static final String RATE_LIMIT_MISSING = "rateLimit missing";
    public static final String REASON = "reason";
    private final HttpSyncGraphQlClient client;

    @Override
    public Health health() {
        try {
            Integer remaining = client
                    .documentName(RATE_LIMIT_DOCUMENT_NAME)
                    .retrieveSync(RATE_LIMIT_REMAINING_PATH)
                    .toEntity(Integer.class);

            return Objects.isNull(remaining) ? Health.unknown()
                    .withDetail(REASON, RATE_LIMIT_MISSING).build()
                    : Health.up()
                    .withDetail(RATE_LIMIT_REMAINING_PATH, remaining).build();

        } catch (Exception e) {
            log.debug("GitHub health check failed with error", e);

            return Health.down()
                    .withDetail(REASON, e.getClass().getSimpleName())
                    .build();
        }
    }
}
