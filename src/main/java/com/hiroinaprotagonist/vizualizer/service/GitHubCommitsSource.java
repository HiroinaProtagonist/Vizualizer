package com.hiroinaprotagonist.vizualizer.service;

import com.hiroinaprotagonist.vizualizer.model.input.CommitsSource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.stereotype.Component;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionCalendar;

import java.util.Map;
import java.util.Optional;

@Component
@ConditionalOnProperty(name = "commits.source", havingValue = "github", matchIfMissing = true)
public class GitHubCommitsSource implements CommitsSource {

    private static final String CALENDAR_PATH = "user.contributionsCollection.contributionCalendar";
    private static final String DOCUMENT_NAME = "github_commits";

    private final HttpSyncGraphQlClient graphQlClient;

    public GitHubCommitsSource(HttpSyncGraphQlClient graphQlClient) {
        this.graphQlClient = graphQlClient;
    }

    @Override
    public Optional<ContributionCalendar> fetch(String username) {
        Map<String, Object> variables = Map.of("userName", username);

        ContributionCalendar calendar = graphQlClient
                .documentName(DOCUMENT_NAME)
                .variables(variables)
                .retrieveSync(CALENDAR_PATH)
                .toEntity(ContributionCalendar.class);
        return Optional.ofNullable(calendar);
    }
}
