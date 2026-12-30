package com.hiroinaprotagonist.vizualizer.integration;

import com.hiroinaprotagonist.vizualizer.config.health.GitHubHealthIndicator;
import com.hiroinaprotagonist.vizualizer.service.CommitsSource;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.Status;
import org.springframework.boot.restclient.test.autoconfigure.AutoConfigureMockRestServiceServer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cache.CacheManager;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.util.Objects;

import static com.hiroinaprotagonist.vizualizer.config.caching.CacheConfig.CALENDAR;
import static com.hiroinaprotagonist.vizualizer.config.health.GitHubHealthIndicator.RATE_LIMIT_REMAINING_PATH;
import static com.hiroinaprotagonist.vizualizer.exceptions.ApiExceptionHandler.*;
import static com.hiroinaprotagonist.vizualizer.service.GitHubCommitsSource.CHECK_USERNAME_CONFIG;
import static com.hiroinaprotagonist.vizualizer.service.GitHubCommitsSource.GITHUB_RESILIENCE4J_INSTANCE;
import static com.hiroinaprotagonist.vizualizer.util.TestConstants.*;
import static org.assertj.core.api.Assertions.as;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

@SpringBootTest(properties = {
        "resilience4j.retry.instances.github.max-attempts=2",
        "resilience4j.circuitbreaker.instances.github.minimum-number-of-calls=2",
        "resilience4j.circuitbreaker.instances.github.sliding-window-size=2"
})
@AutoConfigureMockMvc
@AutoConfigureMockRestServiceServer
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
class GitHubResilienceIntegrationTest {
    private static final String CALENDAR_URL = "/api/github/calendar/{username}";
    private static final String SAMPLE_COMMITS = "json/GitHubSampleCommits.json";
    private static final String CALENDAR_200 = "json/calendar_200.json";

    @Autowired
    private GitHubHealthIndicator gitHubHealth;

    @Autowired
    private MockMvcTester mvc;
    @Autowired
    private MockRestServiceServer github;
    @Autowired
    private CacheManager cacheManager;
    @MockitoSpyBean
    private CommitsSource source;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @BeforeEach
    void clearCalendarCacheResetCircuitBreaker() {
        Objects.requireNonNull(cacheManager.getCache(CALENDAR)).clear();
    }

    @AfterEach
    void allGitHubExpectationsMet() {
        github.verify();
        circuitBreakerRegistry.circuitBreaker(GITHUB_RESILIENCE4J_INSTANCE).reset();
    }

    private void callGitHubReturnSuccess(String jsonFile) {
        github.expect(requestTo(GITHUB_URL)).andRespond(withSuccess(
                new ClassPathResource(jsonFile),
                MediaType.APPLICATION_JSON));
    }

    @Test
    void knownUser_200_githubReturnsCalendar() {
        github.expect(requestTo(GITHUB_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, BEARER_GITHUB_TOKEN))
                .andExpect(jsonPath("$.variables.userName").value(KNOWN_USERNAME))
                .andRespond(withSuccess(
                        new ClassPathResource(SAMPLE_COMMITS), MediaType.APPLICATION_JSON));

        assertThat(mvc.get().uri(CALENDAR_URL, KNOWN_USERNAME))
                .hasStatusOk()
                .hasContentType(MediaType.APPLICATION_JSON)
                .bodyJson().isStrictlyEqualTo(new ClassPathResource(CALENDAR_200));

        verify(source, times(1)).fetch(KNOWN_USERNAME);
        CircuitBreaker circuitBreaker = circuitBreakerRegistry
                .circuitBreaker(GITHUB_RESILIENCE4J_INSTANCE);
        assertThat(circuitBreaker.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
        assertThat(circuitBreaker.getMetrics().getNumberOfSuccessfulCalls()).isEqualTo(1);
    }

    @Test
    void twoFailingRequests(CapturedOutput logs) {
        // each retries, 4 calls expected
        // 3rd call passes max-attempts and returns 502,
        // 3 requests to source, logs contain LOG_GITHUB_CIRCUIT_OPEN at WARN

        //given
        github.expect(ExpectedCount.times(4), requestTo(GITHUB_URL))
                .andRespond(withServerError());

        //when - call, retry
        assertThat(mvc.get().uri(CALENDAR_URL, KNOWN_USERNAME))
                .hasStatus(HttpStatus.BAD_GATEWAY)
                .bodyText().doesNotContain(GITHUB_TOKEN);

        //call, break circuit, no retry
        assertThat(mvc.get().uri(CALENDAR_URL, KNOWN_USERNAME))
                .hasStatus(HttpStatus.BAD_GATEWAY)
                .bodyText().doesNotContain(GITHUB_TOKEN);

        // breaker open after 3rd call
        assertThat(circuitBreakerRegistry.circuitBreaker(GITHUB_RESILIENCE4J_INSTANCE)
                .getState()).isEqualTo(CircuitBreaker.State.OPEN);

        //call fails, no retry
        assertThat(mvc.get().uri(CALENDAR_URL, KNOWN_USERNAME))
                .hasStatus(HttpStatus.BAD_GATEWAY)
                .bodyJson().isStrictlyEqualTo(
                        new ClassPathResource("json/calendar_502_bad_gateway.json"))
                .extractingPath("$.detail")
                .isEqualTo(ERROR_RETRIEVING_COMMIT_DATA_FROM_UPSTREAM);

        verify(source, times(3)).fetch(KNOWN_USERNAME);

        assertThat(logs.getOut().lines()
                .filter(line -> line.contains(LOG_GITHUB_CIRCUIT_OPEN)))
                .singleElement(as(InstanceOfAssertFactories.STRING))
                .contains(WARN);

        assertThat(logs.getAll())
                .doesNotContain(GITHUB_TOKEN)
                .doesNotContain("github_pat_")
                .doesNotContain(BEARER_SPACE);
    }

    //GitHub 500, then 200 -> API returns 200
    @Test
    void callGitHub_500_200_2Calls(CapturedOutput logs) {
        //given
        github.expect(requestTo(GITHUB_URL)).andRespond(withServerError());
        callGitHubReturnSuccess(SAMPLE_COMMITS);

        //when
        assertThat(mvc.get().uri(CALENDAR_URL, KNOWN_USERNAME))
                .hasStatusOk()
                .hasContentType(MediaType.APPLICATION_JSON)
                .bodyJson().isStrictlyEqualTo(new ClassPathResource(CALENDAR_200));

        //then
        assertThat(logs.getOut())
                .doesNotContain(LOG_GITHUB_ERROR_RECEIVED + ": status=500");

        verify(source, times(1)).fetch(KNOWN_USERNAME);
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(GITHUB_RESILIENCE4J_INSTANCE);
        assertThat(circuitBreaker.getMetrics().getNumberOfSuccessfulCalls()).isEqualTo(1);
        assertThat(circuitBreaker.getMetrics().getNumberOfFailedCalls()).isEqualTo(0);
    }

    //GitHub 401 -> 502, 1 request (no retry on 4xx)
    @Test
    void callGitHub_401_502(CapturedOutput logs) {
        github.expect(requestTo(GITHUB_URL))
                .andRespond(withUnauthorizedRequest()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(new ClassPathResource(
                                "json/GitHub_bad_token_401_response.json")));

        assertThat(mvc.get().uri(CALENDAR_URL, KNOWN_USERNAME))
                .hasStatus(HttpStatus.BAD_GATEWAY);

        assertThat(logs.getOut().lines()
                .filter(line -> line.contains(LOG_GITHUB_REJECTED_TOKEN + ": status=401")))
                .singleElement(as(InstanceOfAssertFactories.STRING))
                .contains(ERROR);

        assertThat(logs.getAll())
                .doesNotContain(GITHUB_TOKEN)
                .doesNotContain("github_pat_")
                .doesNotContain(BEARER_SPACE);

        verify(source, times(1)).fetch(KNOWN_USERNAME);
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(GITHUB_RESILIENCE4J_INSTANCE);
        assertThat(circuitBreaker.getMetrics().getNumberOfSuccessfulCalls()).isEqualTo(0);
        assertThat(circuitBreaker.getMetrics().getNumberOfFailedCalls()).isEqualTo(1);
    }

    @Test
    void caching_sameUserTwice_gitHubCalledOnce() {
        callGitHubReturnSuccess(SAMPLE_COMMITS);

        assertThat(mvc.get().uri(CALENDAR_URL, KNOWN_USERNAME)).hasStatusOk();
        assertThat(mvc.get().uri(CALENDAR_URL, KNOWN_USERNAME)).hasStatusOk();

        verify(source, times(1)).fetch(KNOWN_USERNAME);
    }

    @Test
    void caching_differentCase_sharesCacheEntry_gitHubCalledOnce() {
        callGitHubReturnSuccess(SAMPLE_COMMITS);
        assertThat(mvc.get().uri(CALENDAR_URL, KNOWN_USERNAME)).hasStatusOk();

        assertThat(mvc.get().uri(CALENDAR_URL, KNOWN_USERNAME_UPPER))
                .hasStatusOk()
                .bodyJson().isStrictlyEqualTo(new ClassPathResource(CALENDAR_200));

        verify(source).fetch(KNOWN_USERNAME);
        verifyNoMoreInteractions(source);
    }

    @Test
    void unknownUserTwice_404BothCalls_gitHubNeverCalled() {
        assertThat(mvc.get().uri(CALENDAR_URL,UNKNOWN_USERNAME))
                .hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson().isStrictlyEqualTo(
                        new ClassPathResource("json/calendar_404_unknown_user.json"));

        assertThat(mvc.get().uri(CALENDAR_URL, UNKNOWN_USERNAME))
                .hasStatus(HttpStatus.NOT_FOUND);

        verifyNoInteractions(source);
    }

    @Test
    void gitHubFailureNotCached_subsequentRecoveryCached_Retry(CapturedOutput logs) {
        //500, retry to 200 (queued after 500 for test), return 200,
        // assertion call gets cached result
        github.expect(requestTo(GITHUB_URL)).andRespond(withServerError());
        callGitHubReturnSuccess(SAMPLE_COMMITS);

        assertThat(mvc.get().uri(CALENDAR_URL, KNOWN_USERNAME))
                .hasStatusOk()
                .hasContentType(MediaType.APPLICATION_JSON)
                .bodyJson().isStrictlyEqualTo(new ClassPathResource(CALENDAR_200));

        verify(source, times(1)).fetch(KNOWN_USERNAME);
        verifyNoMoreInteractions(source);
//        verify(circuitBreakerRegistry,
//                times(1)).circuitBreaker(GITHUB_RESILIENCE4J_INSTANCE);
    }

    @Test
    void gitHubRejectsToken_502_withRetry(CapturedOutput logs) {
        github.expect(requestTo(GITHUB_URL))
                .andRespond(withUnauthorizedRequest()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(new ClassPathResource("json/GitHub_bad_token_401_response.json")));

        assertThat(mvc.get().uri(CALENDAR_URL, KNOWN_USERNAME))
                .hasStatus(HttpStatus.BAD_GATEWAY)
                .bodyText().doesNotContain(GITHUB_TOKEN);

        assertThat(logs.getOut().lines()
                .filter(line -> line.contains(LOG_GITHUB_REJECTED_TOKEN + ": status=401")))
                .singleElement(as(InstanceOfAssertFactories.STRING))
                .contains(ERROR);

        assertThat(logs.getAll())
                .doesNotContain(GITHUB_TOKEN)
                .doesNotContain("github_pat_")
                .doesNotContain(BEARER_SPACE);
    }

    @Test
    void configuredUserUnavailableOnGitHub_404(CapturedOutput logs) {
        callGitHubReturnSuccess("json/GitHub_userNameNotFound_response.json");

        assertThat(mvc.get().uri(CALENDAR_URL, KNOWN_USERNAME))
                .hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson()
                .extractingPath("$.detail").isEqualTo(UNSUPPORTED_GITHUB_USERNAME_PROVIDED);

        assertThat(logs.getOut().lines()
                .filter(line -> line.contains("No GitHub user " +
                KNOWN_USERNAME + " found. " + CHECK_USERNAME_CONFIG)))
                .singleElement(as(InstanceOfAssertFactories.STRING))
                .contains(WARN);
    }
}
