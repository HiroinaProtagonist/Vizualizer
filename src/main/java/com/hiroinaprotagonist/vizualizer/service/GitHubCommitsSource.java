package com.hiroinaprotagonist.vizualizer.service;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionCalendar;
import com.hiroinaprotagonist.vizualizer.util.ErrorMapHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.client.ClientGraphQlResponse;
import org.springframework.graphql.client.FieldAccessException;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.stereotype.Component;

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
    public static final String CHECK_USERNAME_CONFIG = "Check configured allowed username";

    private final HttpSyncGraphQlClient graphQlClient;

    @Override
    public Optional<ContributionCalendar> fetch(String username) {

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
