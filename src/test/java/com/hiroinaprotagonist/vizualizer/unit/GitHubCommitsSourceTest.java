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
import org.springframework.graphql.client.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.hiroinaprotagonist.vizualizer.TestConstants.KNOWN_USERNAME;
import static com.hiroinaprotagonist.vizualizer.TestConstants.UNKNOWN_USERNAME;
import static com.hiroinaprotagonist.vizualizer.TestData.getContributionCalendar;
import static com.hiroinaprotagonist.vizualizer.service.GitHubCommitsSource.GITHUB_CALENDAR_PATH;
import static com.hiroinaprotagonist.vizualizer.service.GitHubCommitsSource.GITHUB_DOCUMENT_NAME;
import static java.util.stream.Collectors.toMap;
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
                .variables(Map.of("userName", username))
                .retrieveSync(GITHUB_CALENDAR_PATH)
                .toEntity(GitHubRequest.ContributionCalendar.class));
    }

    @Test
    void returnSuccessfulForKnownUsername() {
        //given
        GitHubRequest.ContributionCalendar expected = getContributionCalendar();

        //when
        fetchGraphQL(KNOWN_USERNAME).thenReturn(expected);

        //then
        assertThat(source.fetch(KNOWN_USERNAME)).contains(expected);
    }

    @Test
    void fetch_nullField_returnsEmpty() {
        //given
        //when
        fetchGraphQL(KNOWN_USERNAME).thenReturn(null);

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
                response, mock(ClientResponseField.class));

        fetchGraphQL(KNOWN_USERNAME).thenThrow(exception);

        assertThatThrownBy(() -> source.fetch(KNOWN_USERNAME)).isSameAs(exception);
    }

    @Test
    void fetch_catchesFieldAccessException_UnknownUser() {
        //given
        FieldAccessException fieldAccessException = new FieldAccessException(
                mock(ClientGraphQlRequest.class),
                mock(ClientGraphQlResponse.class),
                mock(ClientResponseField.class));

        //when
         fetchGraphQL(UNKNOWN_USERNAME).thenThrow(fieldAccessException);

         //then
        assertThatThrownBy(() -> source.fetch(UNKNOWN_USERNAME)).isSameAs(fieldAccessException);
    }
}
