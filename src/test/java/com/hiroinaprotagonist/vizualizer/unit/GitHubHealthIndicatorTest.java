package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.config.health.GitHubHealthIndicator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.Status;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.web.client.ResourceAccessException;

import static com.hiroinaprotagonist.vizualizer.TestConstants.GITHUB_URL;
import static com.hiroinaprotagonist.vizualizer.TestConstants.RATE_LIMIT_SUCCESSFUL_TEST_VALUE;
import static com.hiroinaprotagonist.vizualizer.config.health.GitHubHealthIndicator.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GitHubHealthIndicatorTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private HttpSyncGraphQlClient client;

    @InjectMocks
    private GitHubHealthIndicator indicator;

    @Test
    void up_withRateLimitRemaining() {
        //given
        when(client.documentName(RATE_LIMIT_DOCUMENT_NAME)
                .retrieveSync(RATE_LIMIT_REMAINING_PATH)
                .toEntity(Integer.class)).thenReturn(RATE_LIMIT_SUCCESSFUL_TEST_VALUE);

        //when
        Health health = indicator.health();

        //then
        assertNotNull(health);
        assertEquals(Status.UP, health.getStatus());

        assertThat(health.getStatus().equals(Status.UP)).isEqualTo(true);
        assertThat(health.getDetails())
                .containsEntry(RATE_LIMIT_REMAINING_PATH, RATE_LIMIT_SUCCESSFUL_TEST_VALUE);
    }

    @Test
    void unknown_WhenRemainingNull() {
        //given
        when(client.documentName(RATE_LIMIT_DOCUMENT_NAME)
                .retrieveSync(RATE_LIMIT_REMAINING_PATH)
                .toEntity(Integer.class)).thenReturn(null);

        //when
        Health health = indicator.health();

        //then
        assertNotNull(health);
        assertEquals(Status.UNKNOWN, health.getStatus());

        assertThat(health.getStatus().equals(Status.UNKNOWN)).isEqualTo(true);
        assertThat(health.getDetails())
                .containsEntry("reason", RATE_LIMIT_MISSING);
    }

    @Test
    void down_WhenUpstreamError_NoMessageLeak() {
        //given
        when(client.documentName(RATE_LIMIT_DOCUMENT_NAME)
                .retrieveSync(RATE_LIMIT_REMAINING_PATH)
                .toEntity(Integer.class))
                .thenThrow(new ResourceAccessException(GITHUB_URL + " timed out"));

        //when
        Health health = indicator.health();

        //then
        assertNotNull(health);
        assertEquals(Status.DOWN, health.getStatus());

        assertThat(health.getStatus().equals(Status.DOWN)).isEqualTo(true);
        assertThat(health.getDetails())
                .containsEntry("reason", ResourceAccessException.class.getSimpleName())
                .doesNotContainValue(GITHUB_URL + " timed out");

    }
}
