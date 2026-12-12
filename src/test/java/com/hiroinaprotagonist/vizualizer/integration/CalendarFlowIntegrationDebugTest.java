package com.hiroinaprotagonist.vizualizer.integration;

import com.hiroinaprotagonist.vizualizer.service.CommitsSource;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.AutoConfigureMockRestServiceServer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cache.CacheManager;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.util.Objects;

import static com.hiroinaprotagonist.vizualizer.config.caching.CacheConfig.CALENDAR;
import static com.hiroinaprotagonist.vizualizer.exceptions.ApiExceptionHandler.LOG_GITHUB_REJECTED_TOKEN;
import static com.hiroinaprotagonist.vizualizer.util.TestConstants.*;
import static org.assertj.core.api.Assertions.as;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withUnauthorizedRequest;

@SpringBootTest(properties = "logging.level.com.hiroinaprotagonist.vizualizer=DEBUG")
@AutoConfigureMockMvc
@AutoConfigureMockRestServiceServer
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
class CalendarFlowIntegrationDebugTest {
    private static final String CALENDAR_URL = "/api/github/calendar/{username}";
    private static final String SAMPLE_COMMITS = "json/GitHubSampleCommits.json";
    private static final String CALENDAR_200 = "json/calendar_200.json";

    @Autowired
    private MockMvcTester mvc;
    @Autowired
    private MockRestServiceServer github;
    @Autowired
    private CacheManager cacheManager;
    @MockitoSpyBean
    private CommitsSource source;

    @BeforeEach
    void clearCalendarCache() {
        Objects.requireNonNull(cacheManager.getCache(CALENDAR)).clear();
    }

    @AfterEach
    void allGitHubExpectationsMet() { github.verify(); }

    private void callGitHubReturnSuccess(String jsonFile) {
        github.expect(requestTo(CALENDAR_URL)).andRespond(withSuccess(
                new ClassPathResource(jsonFile),
                MediaType.APPLICATION_JSON));
    }

    @Test

    void gitHubRejectsToken_502_noTokenReturnedOrLogged_debug(CapturedOutput logs) {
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
                .doesNotContain("Bearer ");
    }
}
