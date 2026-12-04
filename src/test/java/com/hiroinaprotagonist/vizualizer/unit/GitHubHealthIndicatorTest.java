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
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.nio.charset.StandardCharsets;

import static com.hiroinaprotagonist.vizualizer.config.health.GitHubHealthIndicator.*;
import static com.hiroinaprotagonist.vizualizer.util.TestConstants.GITHUB_URL;
import static com.hiroinaprotagonist.vizualizer.util.TestConstants.RATE_LIMIT_SUCCESSFUL_TEST_VALUE;
import static java.util.Map.entry;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
        assertThat(health.getStatus()).isEqualTo(Status.UP);
        assertThat(health.getDetails())
                .containsEntry(RATE_LIMIT_REMAINING_PATH, RATE_LIMIT_SUCCESSFUL_TEST_VALUE);
    }

    @Test
    void unknown_whenRemainingNull() {
        //given
        when(client.documentName(RATE_LIMIT_DOCUMENT_NAME)
                .retrieveSync(RATE_LIMIT_REMAINING_PATH)
                .toEntity(Integer.class)).thenReturn(null);

        //when
        Health health = indicator.health();

        //then
        assertNotNull(health);
        assertThat(health.getStatus().equals(Status.UNKNOWN)).isEqualTo(true);
        assertThat(health.getDetails())
                .containsEntry(REASON, RATE_LIMIT_MISSING);
    }

    @Test
    void down_whenUpstreamError_noMessageLeak_resourceAccessException() {
        //given
        when(client.documentName(RATE_LIMIT_DOCUMENT_NAME)
                .retrieveSync(RATE_LIMIT_REMAINING_PATH)
                .toEntity(Integer.class))
                .thenThrow(new ResourceAccessException(GITHUB_URL + " timed out"));

        //when
        Health health = indicator.health();

        //then
        assertNotNull(health);
        assertThat(health.getStatus()).isEqualTo(Status.DOWN);
        assertThat(health.getDetails())
                .containsEntry(REASON, ResourceAccessException.class.getSimpleName())
                .doesNotContainValue(GITHUB_URL + " timed out");

    }

    @Test
    void down_whenUpstreamError_noMessageLeak_httpClientErrorException_unauthorized() {
        //when
        String BAD_CREDENTIALS =  "Bad credentials";

        //given
        HttpClientErrorException exception = HttpClientErrorException.create(
                BAD_CREDENTIALS,
                HttpStatus.UNAUTHORIZED,
                "Unauthorized",
                HttpHeaders.EMPTY,
                ("{\"message\":\"" + BAD_CREDENTIALS + "\"}").getBytes(),
                StandardCharsets.UTF_8);

        when(client.documentName(RATE_LIMIT_DOCUMENT_NAME)
                .retrieveSync(RATE_LIMIT_REMAINING_PATH)
                .toEntity(Integer.class))
                .thenThrow(exception);

        //when
        Health health = indicator.health();

        //then
        assertNotNull(health);
        assertThat(health.getStatus()).isEqualTo(Status.DOWN);
        assertThat(health.getDetails())
                .containsExactly(entry(REASON, "Unauthorized"));

    }
}
