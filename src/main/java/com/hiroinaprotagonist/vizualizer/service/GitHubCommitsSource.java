package com.hiroinaprotagonist.vizualizer.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.client.ClientGraphQlResponse;
import org.springframework.graphql.client.FieldAccessException;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.stereotype.Component;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionCalendar;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class GitHubCommitsSource implements CommitsSource {
    public static final String GITHUB_DOCUMENT_NAME = "github_commits";
    public static final String GITHUB_CALENDAR_PATH = "user.contributionsCollection.contributionCalendar";
    public static final String USER_NAME_GRAPHQL_VAR = "userName";
    private static final String NOT_FOUND = "NOT_FOUND";
    private static final List<String> USER_PATH  = List.of("user");

    private final HttpSyncGraphQlClient graphQlClient;

    @Override
    public Optional<ContributionCalendar> fetch(String username) {

        try {
            Optional<ContributionCalendar> calendar = Optional.ofNullable(graphQlClient
                    .documentName(GITHUB_DOCUMENT_NAME)
                    .variables(Map.of(USER_NAME_GRAPHQL_VAR, username))
                    .retrieveSync(GITHUB_CALENDAR_PATH)
                    .toEntity(ContributionCalendar.class));

            log.info("Calendar retrieved from graphQl api without exception");

            return calendar;

        } catch (FieldAccessException e) {
            if (usernameNotFound(e.getResponse())) {
                log.debug("Graphql request for {} did not find known username", username);
                return Optional.empty();
            }

            log.error("Graphql error occurred in path: {}, with error(s): {}",
                    e.getField().getPath(), e.getResponse().getErrors());

            throw e;

        } catch (Exception e) {
            log.error("Error in GitHub graphql api call: ", e);
            throw e;
        }
    }

    private static boolean usernameNotFound(ClientGraphQlResponse response) {
        if (!(response.toMap().get("errors") instanceof List<?> errors)) {
            return false;
        }

        //check for unknown username error - "errors":[ "type":"NOT_FOUND", "path": [ "user" ],
        return errors.stream()
                .anyMatch(e -> e instanceof Map<?, ?> error
                        && NOT_FOUND.equals(error.get("type"))
                        && USER_PATH.equals(error.get("path")));
    }
}
