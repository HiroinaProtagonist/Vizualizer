package com.hiroinaprotagonist.vizualizer.service;

import org.springframework.graphql.client.FieldAccessException;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.stereotype.Component;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionCalendar;

import java.util.Map;
import java.util.Optional;

@Component
public class GitHubCommitsSource implements CommitsSource {
    public static final String GITHUB_DOCUMENT_NAME = "github_commits";
    public static final String GITHUB_CALENDAR_PATH = "user.contributionsCollection.contributionCalendar";

    private final HttpSyncGraphQlClient graphQlClient;

    public GitHubCommitsSource(HttpSyncGraphQlClient graphQlClient) {
        this.graphQlClient = graphQlClient;
    }

    @Override
    public Optional<ContributionCalendar> fetch(String username) {
        Map<String, Object> variables = Map.of("userName", username);

        try {
            ContributionCalendar calendar = graphQlClient
                    .documentName(GITHUB_DOCUMENT_NAME)
                    .variables(variables)
                    .retrieveSync(GITHUB_CALENDAR_PATH)
                    .toEntity(ContributionCalendar.class);

            return Optional.ofNullable(calendar);

        } catch (FieldAccessException e) {
            //TODO verify against actual exception, check for location of type, should be under extensions
            //according to docs

            boolean notFoundForUsername = e.getResponse().getErrors().stream()
                    .anyMatch(x -> "NOT_FOUND".equals(x.getExtensions().get("type")));

            if (notFoundForUsername) {
                return Optional.empty();
            }

            throw e;
        }
    }
}
