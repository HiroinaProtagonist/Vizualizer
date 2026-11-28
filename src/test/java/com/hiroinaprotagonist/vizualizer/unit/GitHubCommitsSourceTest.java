package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.config.GitHubProperties;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest;
import com.hiroinaprotagonist.vizualizer.service.GitHubCommitsSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.web.client.RestClient;

import java.util.Optional;

import static com.hiroinaprotagonist.vizualizer.TestConstants.KNOWN_USERNAME;
import static com.hiroinaprotagonist.vizualizer.TestData.getContributionCalendar;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

// https://claude.ai/chat/26ba3468-5865-466b-80ff-24e8128ea259

@ExtendWith(MockitoExtension.class)
public class GitHubCommitsSourceTest {

//    @Mock
//    private GitHubProperties props;
//
//    @Mock
//    private RestClient restClient;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private HttpSyncGraphQlClient graphQlClient;

    @InjectMocks
    private GitHubCommitsSource source;

    @Test
    void returnSuccessfulForKnownUsername() {
        //given
        Optional<GitHubRequest.ContributionCalendar> calendar =
                Optional.of(getContributionCalendar());

        Long totalCommits = calendar.get().weeks().stream()
                .flatMap(w -> w.contributionDays().stream())
                        .mapToLong(GitHubRequest.ContributionDay::contributionCount)
                                .sum();

        when(graphQlClient.documentName(anyString())
                        .variables(any())
                        .retrieveSync(anyString())
                        .toEntity(GitHubRequest.ContributionCalendar.class))
                .thenReturn(getContributionCalendar());

        //when
        Optional<GitHubRequest.ContributionCalendar> response = source.fetch(KNOWN_USERNAME);

        //then
        assertAll(
                () -> assertNotNull(response),
                () -> assertTrue(response.isPresent()),
                () -> assertEquals(response.get().weeks().get(0).contributionDays().get(0).date(),
                        calendar.get().weeks().get(0).contributionDays().get(0).date()),
                () -> assertEquals(response.get().weeks().get(0).contributionDays().get(0).contributionCount(),
                        calendar.get().weeks().get(0).contributionDays().get(0).contributionCount())
        );
    }

    @Test
    void returnUnsuccessfulForUnknownUsername() {

    }
}
