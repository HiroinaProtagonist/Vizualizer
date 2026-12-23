package com.hiroinaprotagonist.vizualizer.pact;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junitsupport.Consumer;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactFolder;
import au.com.dius.pact.provider.spring.spring7.PactVerificationSpring7Provider;
import com.hiroinaprotagonist.vizualizer.service.CommitsSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.AutoConfigureMockRestServiceServer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.cache.CacheManager;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.client.MockRestServiceServer;

import java.util.Objects;

import static com.hiroinaprotagonist.vizualizer.util.TestConstants.GITHUB_URL;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@Provider("vizualizer-api")
@PactFolder("pacts")
//@PactBroker(url = "${PACT_BROKER_BASE_URL}",
//    authentication = @PactBrokerAuth(token = "${PACT_BROKER_TOKEN}"),
//    enablePendingPacts = "true",
//    providerBranch = "${GIT_BRANCH:main}") //"${pact.provider.branch}"
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "management.server.port=0")
@AutoConfigureMockRestServiceServer
@ActiveProfiles("test")
//@EnabledIfEnvironmentVariable(named = "PACT_BROKER_BASE_URL", matches = ".+",
//        disabledReason = "Configure Pact broker; set PACT_BROKER_BASE_URL and PACT_BROKER_TOKEN")
class VizualizerApiPactProviderTest {
//    @PactBrokerConsumerVersionSelectors
//    static SelectorBuilder consumerVersions() {
//        return new SelectorBuilder().mainBranch().deployedOrReleased();
//    }

    @LocalServerPort
    private int port;

    @Autowired
    private MockRestServiceServer github;

    @MockitoSpyBean
    private CommitsSource source;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void target(PactVerificationContext context) {
        context.setTarget(new HttpTestTarget("localhost", port));

        //clear all caches between interactions, cache name currently just CALENDAR
        cacheManager.getCacheNames().forEach(name ->
                Objects.requireNonNull(cacheManager.getCache(name)).clear());
    }

    @AfterEach
    void verifyAllGitHubExpectationsMet() {
        github.verify();
    }

    @TestTemplate
    @ExtendWith(PactVerificationSpring7Provider.class)
    void verifyInteraction(PactVerificationContext context) {
        context.verifyInteraction();
    }

    @State("a valid and configured user has contributions")
    void successRequest_expectedUsername() {
        github.expect(requestTo(GITHUB_URL))
                .andRespond(withSuccess(
                        new ClassPathResource("json/GitHubSampleCommits.json"),
                        MediaType.APPLICATION_JSON));
    }

    //GitHub unavailable or GitHub error
    @State("GitHub returned an (http) exception")
    void errorRequest_502_githubReturnsServerError() {
        github.expect(requestTo(GITHUB_URL))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));
    }

    //API failure
    @State("a backend failure occurred")
    void errorRequest_500_unexpectedAPIError() {
        doThrow(new IllegalStateException("Simulate internal failure"))
                .when(source).fetch(any());
    }

    //No setup needed: rejected by configured-username check in D3Service before remote call
    @State("the requested username is not configured")
    void errorRequest_404_unknownUsername() {}

    //No setup needed: rejected by regex Pattern in D3Controller before remote call
    @State("the requested username is invalid")
    void errorRequest_400_invalidUsername() {}
}
