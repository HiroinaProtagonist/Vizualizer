package com.hiroinaprotagonist.vizualizer.pact;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junitsupport.Consumer;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactFolder;
import au.com.dius.pact.provider.spring.spring7.PactVerificationSpring7Provider;
import com.hiroinaprotagonist.vizualizer.service.GitHubCommitsSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.AutoConfigureMockRestServiceServer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.cache.CacheManager;
import org.springframework.graphql.client.ClientGraphQlRequest;
import org.springframework.graphql.client.ClientGraphQlResponse;
import org.springframework.graphql.client.ClientResponseField;
import org.springframework.graphql.client.FieldAccessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.HttpStatusCodeException;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static com.hiroinaprotagonist.vizualizer.util.TestData.getContributionCalendar;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Provider("vizualizer-api")
@Consumer("hiroinaprotagonist-web")
@PactFolder("pacts")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = "management.server.port=0")
@AutoConfigureMockRestServiceServer
@ActiveProfiles("test")
class VizualizerApiPactProviderTest {
    @LocalServerPort
    private int port;
    @MockitoBean
    private GitHubCommitsSource source;
    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void target(PactVerificationContext context) {
        context.setTarget(new HttpTestTarget("localhost", port));

        //currently just CALENDAR,
        // Objects.requireNonNull(cacheManager.getCache(CALENDAR)).clear();
        cacheManager.getCacheNames().forEach(name ->
                Objects.requireNonNull(cacheManager.getCache(name)).clear());
    }

    @TestTemplate
    @ExtendWith(PactVerificationSpring7Provider.class)
    void verifyInteraction(PactVerificationContext context) {
        context.verifyInteraction();
    }

    @State("the request is valid")
    void successRequest_expectedUsername() throws IOException {
        when(source.fetch(any())).thenReturn(Optional.ofNullable(getContributionCalendar()));
    }

    @State("the requested username is not configured")
    void errorRequest_unknownUsername() {
//        PactClasses.GitHubError exception404
//                = PactTestData.getException404(
//                "NOT_FOUND",
//                List.of("user"),
//                "Could not resolve to a User with the login of UNKNOWN-USER.");

        when(source.fetch(any())).thenReturn(Optional.empty());
    }

    @State("the requested username is invalid")
    void errorRequest_invalidUsername() {
        ClientGraphQlResponse response = mock(ClientGraphQlResponse.class);

        when(response.toMap()).thenReturn(Map.of("errors",
                List.of(Map.of("type", "NOT_FOUND",
                        "path", List.of("user")))));

        FieldAccessException exception = new FieldAccessException(
                mock(ClientGraphQlRequest.class),
                response,
                mock(ClientResponseField.class));
        when(source.fetch(any())).thenThrow(exception);
    }

    @State("the backend encounters an http error")
    void errorRequest_httpExceptionError_Server() {
        when(source.fetch(any())).thenThrow(
                new HttpServerErrorException(HttpStatus.FORBIDDEN));
    }

//    @State("the backend encounters an http error")
//    void errorRequest_httpExceptionError_Client() {
//        when(source.fetch(any())).thenThrow(
//                new HttpClientErrorException(HttpStatus.FORBIDDEN));
//    }

    @State("the backend encounters an unexpected error")
    void errorRequest_unexpectedError() {
        when(source.fetch(any())).thenThrow(new IllegalStateException());
    }
}
