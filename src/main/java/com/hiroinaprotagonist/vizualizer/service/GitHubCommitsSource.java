package com.hiroinaprotagonist.vizualizer.service;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionCalendar;
import com.hiroinaprotagonist.vizualizer.util.ErrorMapHelper;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.client.ClientGraphQlResponse;
import org.springframework.graphql.client.FieldAccessException;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

@Slf4j
@Component
public class GitHubCommitsSource implements CommitsSource {
    public static final String GITHUB_DOCUMENT_NAME = "github_commits";
    public static final String GITHUB_CALENDAR_PATH = "user.contributionsCollection.contributionCalendar";
    public static final String USER_NAME_GRAPHQL_VAR = "userName";
    private static final String NOT_FOUND = "NOT_FOUND";
    private static final List<String> USER_PATH  = List.of("user");
    public static final String CHECK_USERNAME_CONFIG = "Check configured allowed username";
    public static final String GITHUB_RESILIENCE4J_INSTANCE = "github";

    private final HttpSyncGraphQlClient graphQlClient;
    private final Retry retry;
    private final CircuitBreaker circuitBreaker;

    public GitHubCommitsSource(HttpSyncGraphQlClient graphQlClient,
                               RetryRegistry retries,
                               CircuitBreakerRegistry breakers) {
        this.graphQlClient = graphQlClient;
        this.retry = retries.retry(GITHUB_RESILIENCE4J_INSTANCE);
        this.circuitBreaker = breakers.circuitBreaker(GITHUB_RESILIENCE4J_INSTANCE);
    }

    @Override
    public Optional<ContributionCalendar> fetch(String username) {
        Supplier<Optional<ContributionCalendar>> call = () -> doFetch(username);
        return CircuitBreaker.decorateSupplier(circuitBreaker,
                Retry.decorateSupplier(retry, call)).get();
    }

    private Optional<ContributionCalendar> doFetch(String username) {

        try {
            return Optional.ofNullable(graphQlClient
                    .documentName(GITHUB_DOCUMENT_NAME)
                    .variables(Map.of(USER_NAME_GRAPHQL_VAR, username))
                    .retrieveSync(GITHUB_CALENDAR_PATH)
                    .toEntity(ContributionCalendar.class));

        } catch (FieldAccessException e) {
            if (usernameNotFound(e.getResponse())) {
                log.warn("No GitHub user {} found. " + CHECK_USERNAME_CONFIG, username);
                return Optional.empty();
            }
            throw e;
        }
    }

    private static boolean usernameNotFound(ClientGraphQlResponse response) {
        return ErrorMapHelper.hasErrorType(response, NOT_FOUND, USER_PATH);
    }
}
