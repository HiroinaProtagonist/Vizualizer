package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest;
import com.hiroinaprotagonist.vizualizer.service.CommitsSource;
import com.hiroinaprotagonist.vizualizer.service.GitHubCommitsSource;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.core.io.ClassPathResource;
import org.springframework.graphql.client.FieldAccessException;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.net.SocketTimeoutException;

import static com.hiroinaprotagonist.vizualizer.exceptions.ApiExceptionHandler.LOG_GITHUB_CIRCUIT_OPEN;
import static com.hiroinaprotagonist.vizualizer.util.TestConstants.*;
import static com.hiroinaprotagonist.vizualizer.util.TestData.getContributionCalendar;
import static com.hiroinaprotagonist.vizualizer.util.TestData.getFirstDay;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class GitHubCommitsSourceHttpTest {

    private MockRestServiceServer mockServer;
    private CommitsSource source;

    @BeforeEach
    void setup() {
        RestClient.Builder builder = RestClient.builder().baseUrl(GITHUB_URL);
        RetryRegistry retries = RetryRegistry.of(RetryConfig.custom().maxAttempts(1).build());
        CircuitBreakerRegistry breakers = CircuitBreakerRegistry.ofDefaults();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        source = new GitHubCommitsSource(
                HttpSyncGraphQlClient.create(builder.build()), retries, breakers);
    }

    @AfterEach
    void verifyAllRequestsMade() {
        mockServer.verify();
    }

//    @ExtendWith(OutputCaptureExtension.class)
//    @Test
//    void fetch_handleCircuitOpen(CapturedOutput logs) {
//        //given
//        mockServer.expect(requestTo(GITHUB_URL))
//                .andExpect(method(HttpMethod.POST))
//                .andRespond(withSuccess(
//
//                ))
//        GitHubRequest.ContributionCalendar expected = getContributionCalendar();
//        fetchGraphQL(KNOWN_USERNAME).thenReturn(expected);
//
//        //when
//        //then
//        assertThat(source.fetch(KNOWN_USERNAME)).contains(expected);
//        assertThat(logs.getOut().status.);
//        assertThat(logs.detail().);
//
//        assertThat(logs.getOut()
//                .lines().filter(line -> line.contains(LOG_GITHUB_CIRCUIT_OPEN)))
//                .singleElement(as(InstanceOfAssertFactories.STRING))
//                .contains(WARN);
//
//        assertThat(source.fetch(KNOWN_USERNAME)).contains(expected);
//    }

    //success
    @Test
    void fetch_knownUsername_realPayload_correctRequest() {
        //given
        mockServer.expect(requestTo(GITHUB_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.variables.userName").value(KNOWN_USERNAME))
                .andExpect(jsonPath("$.query").value(allOf(
                        containsString("contributionsCollection"),
                        containsString("contributionCalendar"),
                        containsString("totalContributions"),
                        containsString("weeks"),
                        containsString("contributionDays"),
                        containsString("contributionCount"),
                        containsString("date"))))
                .andRespond(withSuccess(
                        new ClassPathResource("json/GitHubSampleCommits.json"),
                        MediaType.APPLICATION_JSON));

        //when
        //then
        assertThat(source.fetch(KNOWN_USERNAME)).hasValueSatisfying(calendar -> {
            assertThat(calendar.totalContributions()).isEqualTo(TOTAL_COMMITS);
            assertThat(calendar.weeks())
                    .flatExtracting(GitHubRequest.Week::contributionDays)
                    .isNotEmpty()
                    .allSatisfy(day -> {
                        assertThat(day.date()).isNotNull();
                        assertThat(day.contributionCount()).isNotNull();
                    });
            assertThat(getFirstDay(calendar)).isEqualTo(
                    new GitHubRequest.ContributionDay(OLDEST_DATE_POINTS, OLDEST_DATE));
        });
    }

    //Actual unknown user case: path ["user"], type NOT_FOUND returns Optional.empty
    @Test
    void fetch_GitHubUsernameNotFound_returnsEmptyOptional() {
        //given
        mockServer.expect(requestTo(GITHUB_URL))
                .andRespond(withSuccess(
                        new ClassPathResource("json/GitHub_userNameNotFound_response.json"),
                        MediaType.APPLICATION_JSON));

        //when
        //then
        assertThat(source.fetch(UNKNOWN_USERNAME)).isEmpty();
    }

    //Other cases around unknown user case, all rethrown
    @ParameterizedTest
    @ValueSource(strings = {"json/ErrorTest_NotUser_NotFound_response.json",
            "json/ErrorTest_NotUser_NotNotFound_response.json",
            "json/ErrorTest_User_NotNotFound_response.json"})
    void fetch_ErrorsWithCombosOfNotFoundNotUser_rethrown(String filename) {
        //given
        mockServer.expect(requestTo(GITHUB_URL))
                .andRespond(withSuccess(new ClassPathResource(filename),
                        MediaType.APPLICATION_JSON));

        //when
        //then
        assertThatThrownBy(() -> source.fetch(KNOWN_USERNAME))
                .isInstanceOf(FieldAccessException.class);
    }

    //validate error in graphql query -> query errors, no data -> exception rethrown
    @Test
    void fetch_IncorrectQueryError_rethrown() {
        //given
        mockServer.expect(requestTo(GITHUB_URL))
                .andRespond(withSuccess(
                        new ClassPathResource("json/GitHub_incorrect_query_response.json"),
                        MediaType.APPLICATION_JSON));

        //when
        //then
        assertThatThrownBy(() -> source.fetch(KNOWN_USERNAME))
                .isInstanceOf(FieldAccessException.class);
    }

    //bad credentials, rethrown
    @Test
    void fetch_badCredentialsError_rethrown() {
        //given
        mockServer.expect(requestTo(GITHUB_URL)).andRespond(withUnauthorizedRequest()
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ClassPathResource("json/GitHub_bad_token_401_response.json")));

        //when
        //then
        assertThatThrownBy(() -> source.fetch(KNOWN_USERNAME))
                .isInstanceOf(HttpClientErrorException.Unauthorized.class);
    }

    @Test
    void fetch_serverError_rethrown() {
        //given
        mockServer.expect(requestTo(GITHUB_URL)).andRespond(withServerError());

        //when
        //then
        assertThatThrownBy(() -> source.fetch(KNOWN_USERNAME))
                .isInstanceOf(HttpServerErrorException.class);
    }

    //occurs on timeout
    @Test
    void fetch_timeout_ResourceAccessException_rethrown() {
        //given
        mockServer.expect(requestTo(GITHUB_URL))
                .andRespond(withException(new SocketTimeoutException("read timed out")));

        //when
        //then
        assertThatThrownBy(() -> source.fetch(KNOWN_USERNAME))
                .isInstanceOf(ResourceAccessException.class);
    }
}
