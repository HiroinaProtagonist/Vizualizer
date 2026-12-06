package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest;
import com.hiroinaprotagonist.vizualizer.service.GitHubCommitsSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.OngoingStubbing;
import org.springframework.graphql.client.ClientGraphQlRequest;
import org.springframework.graphql.client.ClientGraphQlResponse;
import org.springframework.graphql.client.ClientResponseField;
import org.springframework.graphql.client.FieldAccessException;
import org.springframework.graphql.client.HttpSyncGraphQlClient;

import java.util.List;
import java.util.Map;

import static com.hiroinaprotagonist.vizualizer.service.GitHubCommitsSource.*;
import static com.hiroinaprotagonist.vizualizer.util.TestConstants.KNOWN_USERNAME;
import static com.hiroinaprotagonist.vizualizer.util.TestData.getContributionCalendar;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GitHubCommitsSourceTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private HttpSyncGraphQlClient graphQlClient;

    @InjectMocks
    private GitHubCommitsSource source;

    private OngoingStubbing<GitHubRequest.ContributionCalendar> fetchGraphQL(String username) {
        return when(graphQlClient.documentName(GITHUB_DOCUMENT_NAME)
                .variables(Map.of(USER_NAME_GRAPHQL_VAR, username))
                .retrieveSync(GITHUB_CALENDAR_PATH)
                .toEntity(GitHubRequest.ContributionCalendar.class));
    }

    @Test
    void fetch_returnSuccessful_knownUsername() {
        //given
        GitHubRequest.ContributionCalendar expected = getContributionCalendar();
        fetchGraphQL(KNOWN_USERNAME).thenReturn(expected);

        //when
        //then
        assertThat(source.fetch(KNOWN_USERNAME)).contains(expected);
    }

    @Test
    void fetch_nullField_returnsEmpty() {
        //given
        fetchGraphQL(KNOWN_USERNAME).thenReturn(null);

        //when
        //then
        assertThat(source.fetch(KNOWN_USERNAME)).isEmpty();
    }

    @Test
    void fetch_fieldAccessException_notNotFound_rethrown() {
        //given
        ClientGraphQlResponse response = mock(ClientGraphQlResponse.class);

        when(response.toMap()).thenReturn(Map.of("errors",
                List.of(Map.of("type", "FORBIDDEN",
                        "path", List.of("user")))));

        FieldAccessException exception = new FieldAccessException(
                mock(ClientGraphQlRequest.class),
                response,
                mock(ClientResponseField.class));

        fetchGraphQL(KNOWN_USERNAME).thenThrow(exception);

        //when
        //then
        assertThatThrownBy(() -> source.fetch(KNOWN_USERNAME)).isSameAs(exception);
    }
}
