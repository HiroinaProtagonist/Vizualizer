package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.service.GitHubCommitsSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.graphql.client.*;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.net.SocketTimeoutException;
import java.time.LocalDate;
import java.util.stream.Stream;

import static com.hiroinaprotagonist.vizualizer.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class GitHubCommitsSourceHttpTest {

    private MockRestServiceServer mockServer;
    private GitHubCommitsSource source;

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
        mockServer.expect(requestTo(GITHUB_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.variables.userName").value(KNOWN_USERNAME))
                .andExpect(jsonPath("$.query").value(containsString("contributionCalendar")))
                .andRespond(withSuccess(new ClassPathResource("json/GitHubSampleCommits.json"), MediaType.APPLICATION_JSON));

        assertThat(source.fetch(KNOWN_USERNAME)).hasValueSatisfying(calendar -> {
            assertThat(calendar.totalContributions()).isEqualTo(214L);
            assertThat(calendar.weeks()).isNotEmpty();
            assertThat(calendar.weeks().get(0).contributionDays().get(0).date())
                    .isEqualTo(LocalDate.of(2025, 11, 16));
            assertThat(calendar.weeks().get(0).contributionDays().get(0).contributionCount())
                    .isEqualTo(15L);
        });
    }

    //path ["user"], type NOT_FOUND, returns Optional.empty
    @Test
    void fetch_GitHubUsernameNotFound_returnsEmptyOptional() {
        mockServer.expect(requestTo(GITHUB_URL))
                .andRespond(withSuccess(new ClassPathResource("json/GitHub_userNameNotFound_response.json"),
                        MediaType.APPLICATION_JSON));

        assertThat(source.fetch(UNKNOWN_USERNAME)).isEmpty();
    }

    //path not list.of("user") and type is NOT_FOUND, rethrown
    //not sure if this error occurs naturally, handling because unknown username error includes
    //both list.of("user") and type NOT_FOUND
    //Coverage for valid case: path ["user"] and type NOT_FOUND
    @ParameterizedTest
    @ValueSource(strings = {"json/ErrorTest_NotUser_NotFound_response.json",
            "json/ErrorTest_NotUser_NotNotFound_response.json",
            "json/ErrorTest_User_NotNotFound_response.json"})
    void fetch_ErrorsWithCombosOfNotFoundNotUser_rethrown(String filename) {
        mockServer.expect(requestTo(GITHUB_URL))
                .andRespond(withSuccess(new ClassPathResource(filename),
                        MediaType.APPLICATION_JSON));

//        assertThat(source.fetch(UNKNOWN_USERNAME)).isEmpty();

        assertThatThrownBy(() -> source.fetch(KNOWN_USERNAME))
                .isInstanceOf(FieldAccessException.class);
    }

    //path not list.of("user") and type not NOT_FOUND, rethrown
    //error in graphql query, rethrown
    @Test
    void fetch_IncorrectQueryError_rethrown() {
        mockServer.expect(requestTo(GITHUB_URL))
                .andRespond(withSuccess(new ClassPathResource("json/GitHub_Incorrect_query_response.json"),
                        MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> source.fetch(KNOWN_USERNAME))
                .isInstanceOf(FieldAccessException.class);
    }


    //bad credentials, rethrown
    @Test
    void fetch_badCredentialsError_rethrown() {
        mockServer.expect(requestTo(GITHUB_URL))
                .andRespond(withSuccess(new ClassPathResource("json/GitHub_Bad_Token_401_response.json"),
                        MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> source.fetch(KNOWN_USERNAME))
                .isInstanceOf(FieldAccessException.class);
    }

    //this error occurs on BadCredentials 401 - see references
    @Test
    void fetch_HttpClientErrorExceptionUnauth_rethrown() {
        //given
        //when
        mockServer.expect(requestTo(GITHUB_URL))
                .andRespond(withUnauthorizedRequest());

        //then
        assertThatThrownBy(() -> source.fetch(KNOWN_USERNAME))
                .isInstanceOf(HttpClientErrorException.Unauthorized.class);
    }

    //occurs on timeout
    @Test
    void fetch_timeout_ResourceAccessException_rethrown() {
        mockServer.expect(requestTo(GITHUB_URL))
                .andRespond(withException(new SocketTimeoutException("read timed out")));

        assertThatThrownBy(() -> source.fetch(KNOWN_USERNAME))
                .isInstanceOf(ResourceAccessException.class);
    }
}





