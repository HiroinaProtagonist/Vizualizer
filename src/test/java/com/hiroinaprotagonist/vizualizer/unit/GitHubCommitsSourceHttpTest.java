package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest;
import com.hiroinaprotagonist.vizualizer.service.CommitsSource;
import com.hiroinaprotagonist.vizualizer.service.GitHubCommitsSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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

import static com.hiroinaprotagonist.vizualizer.util.TestConstants.*;
import static com.hiroinaprotagonist.vizualizer.util.TestData.getFirstDay;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
        mockServer = MockRestServiceServer.bindTo(builder).build();
        source = new GitHubCommitsSource(HttpSyncGraphQlClient.create(builder.build()));
    }

    @AfterEach
    void verifyAllRequestsMade() {
        mockServer.verify();
    }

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
