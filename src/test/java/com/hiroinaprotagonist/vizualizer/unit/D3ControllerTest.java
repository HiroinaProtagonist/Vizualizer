package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.controller.D3Controller;
import com.hiroinaprotagonist.vizualizer.exceptions.UnknownUserException;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import com.hiroinaprotagonist.vizualizer.service.D3Service;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.graphql.GraphQlRequest;
import org.springframework.graphql.client.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.client.*;

import java.net.SocketTimeoutException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static com.hiroinaprotagonist.vizualizer.config.web.RejectPathParametersFilter.NOSNIFF;
import static com.hiroinaprotagonist.vizualizer.config.web.RejectPathParametersFilter.X_CONTENT_TYPE_OPTIONS;
import static com.hiroinaprotagonist.vizualizer.exceptions.ApiExceptionHandler.*;
import static com.hiroinaprotagonist.vizualizer.util.DeserializationHelper.processJsonFile;
import static com.hiroinaprotagonist.vizualizer.util.TestConstants.*;
import static com.hiroinaprotagonist.vizualizer.util.TestData.getD3Output;
import static org.assertj.core.api.Assertions.as;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

@WebMvcTest(controllers = D3Controller.class,
        properties = {
                "commits.frontend.origins=" + FRONTEND_ORIGIN,
                "logging.level.com.hiroinaprotagonist.vizualizer.exceptions=INFO"
        })
class D3ControllerTest {
    public static final String CONTROLLER_URL_WITH_USERNAME = "/api/github/calendar/{username}";
    public static final String UNEXPECTED_UPSTREAM_RESPONSE = "Unexpected upstream response";
    public static final String I_O_ERROR_ON_POST_REQUEST = "I/O error on POST request";
    public static final String READ_TIMED_OUT = "Read timed out";

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private D3Service service;

    private static final String JSON_CALENDAR_200_JSON = "json/calendar_200.json";

    private static final String INTERNAL_DETAILS_TO_AVOID_LOG_LEAKING =
            "Internal details to avoid log leaking";

    private static HttpStatusCodeException httpException(HttpStatus status, HttpHeaders headers) {
        return status.is4xxClientError() ?
                HttpClientErrorException.create(status, status.getReasonPhrase(),
                        headers, new byte[0], StandardCharsets.UTF_8)
                : HttpServerErrorException.create(status, status.getReasonPhrase(),
                headers, new byte[0], StandardCharsets.UTF_8);
    }

    //Map - name, value
    private static HttpHeaders headers(Map<String, String> map) {
        HttpHeaders headers = new HttpHeaders();
        map.forEach((k, v) -> headers.add(k, v));
        return headers;
    }

    @Test
    void cors_preflight_originAllowed() {
        //when
        //then
        assertThat(mvc.options().uri(CONTROLLER_URL_WITH_USERNAME, KNOWN_USERNAME)
                .header(HttpHeaders.ORIGIN, FRONTEND_ORIGIN)
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .hasStatusOk()
                .headers().hasValue(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
                        FRONTEND_ORIGIN
                );

        verifyNoInteractions(service);
    }

    @Test
    void cors_preflight_otherOriginRejected() {
        //when
        //then
        assertThat(mvc.options().uri(CONTROLLER_URL_WITH_USERNAME, KNOWN_USERNAME)
                .header(HttpHeaders.ORIGIN, NOT_FRONTEND_ORIGIN)
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .hasStatus(HttpStatus.FORBIDDEN);

        verifyNoInteractions(service);
    }

    @Test
    void cors_get_hasAllowOriginHeader() {
        //given
        String username = KNOWN_USERNAME;
        when(service.getCalendarOutput(username)).thenReturn(getD3Output());

        //when
        MockMvcTester.MockMvcRequestBuilder
                output = mvc.get().uri(CONTROLLER_URL_WITH_USERNAME, username);

        //then
        assertThat(output
                .header(HttpHeaders.ORIGIN, FRONTEND_ORIGIN))
                .hasStatusOk()
                .headers().hasValue(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
                        FRONTEND_ORIGIN
                );

        verify(service).getCalendarOutput(username);
    }

    @Test
    void getCalendar_Success_KnownUser() {
        //given
        String username = KNOWN_USERNAME;
        D3Output expected = processJsonFile(JSON_CALENDAR_200_JSON, D3Output.class);

        when(service.getCalendarOutput(username)).thenReturn(expected);

        //when
        MockMvcTester.MockMvcRequestBuilder
                output = mvc.get().uri(CONTROLLER_URL_WITH_USERNAME, username);

        //then
        assertThat(output)
                .hasStatus(HttpStatus.OK)
                .hasContentType(MediaType.APPLICATION_JSON)
                .hasHeader(X_CONTENT_TYPE_OPTIONS, NOSNIFF)
                .bodyJson().isStrictlyEqualTo(new ClassPathResource(JSON_CALENDAR_200_JSON));

        verify(service).getCalendarOutput(username);
    }

    @ParameterizedTest
    @CsvSource({KNOWN_USERNAME_SEMICOLON + ",json/calendar_400_valid_user_with_semicolon.json",
            UNKNOWN_USERNAME_SEMICOLON + ",json/calendar_400_unknown_user_with_semicolon.json",
            INVALID_USERNAME_SEMICOLON + ",json/calendar_400_invalid_user_with_semicolon.json"})
    void getCalendar_knownUser_unknownUser_invalidUser_semicolon(
            String username, String jsonTestFilename) {
        //filter catches semicolon
        //given parameterized username

        //when
        MockMvcTester.MockMvcRequestBuilder
                output = mvc.get().uri(CONTROLLER_URL_WITH_USERNAME, username);

        //then
        assertThat(output)
                .hasStatus(HttpStatus.BAD_REQUEST)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .hasHeader(X_CONTENT_TYPE_OPTIONS, NOSNIFF)
                .bodyJson().isStrictlyEqualTo(new ClassPathResource(jsonTestFilename));

        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @CsvSource({INVALID_USERNAME_CODED_SEMICOLON + ",json/calendar_400_invalid_user_with_coded_semicolon.json",
            UNKNOWN_USERNAME_CODED_SEMICOLON + ",json/calendar_400_unknown_user_with_coded_semicolon.json"})
    void getCalendar_invalidUser_invalidFormat_CodedSemicolonInInput(String username, String jsonTestFilename) {
        //HandlerMethodValidationException - regex catches
        //given parameterized username

        //when
        //then
        assertThat(mvc.get().uri(URI.create("/api/github/calendar/" + username)))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .hasHeader(X_CONTENT_TYPE_OPTIONS, NOSNIFF)
                .bodyJson()
                .isStrictlyEqualTo(
                        new ClassPathResource(jsonTestFilename));

        verifyNoInteractions(service);
    }

    @Test
    void getCalendar_invalidUser() {
        //given

        //when
        //then
        assertThat(mvc.get().uri(CONTROLLER_URL_WITH_USERNAME, INVALID_USERNAME))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson()
                .isStrictlyEqualTo(new ClassPathResource("json/calendar_400_invalid_user.json"));

        verifyNoInteractions(service);
    }

    @Test
    void getCalendar_unknownUser() {
        //given
        String username = UNKNOWN_USERNAME;

        when(service.getCalendarOutput(username))
                .thenThrow(new UnknownUserException(username));

        //when
        //then
        assertThat(mvc.get().uri(CONTROLLER_URL_WITH_USERNAME, username))
                .hasStatus(HttpStatus.NOT_FOUND)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson()
                .isStrictlyEqualTo(new ClassPathResource("json/calendar_404_unknown_user.json"));

        verify(service).getCalendarOutput(UNKNOWN_USERNAME);
    }

    @Test
    void getCalendar_invalidPath() {
        //when
        //then
        assertThat(mvc.get().uri(CONTROLLER_URL_WITH_USERNAME, INVALID_PATH))
                .hasStatus(HttpStatus.NOT_FOUND)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().isStrictlyEqualTo(new ClassPathResource("json/calendar_404_no_resource_found.json"));

        verifyNoInteractions(service);
    }

    private static FieldAccessException getGraphQlRateLimitedException() {
        ClientGraphQlResponse response = mock(ClientGraphQlResponse.class);
        when(response.toMap()).thenReturn(Map.of("errors",
                List.of(Map.of("type", "RATE_LIMITED",
                        "message", "API rate limit exceeded"))));

        return new FieldAccessException(mock(ClientGraphQlRequest.class), response,
                mock(ClientResponseField.class));
    }

    private static FieldAccessException
    getFieldAccessException_notGraphQlRateLimitedException() {
        ClientGraphQlResponse response = mock(ClientGraphQlResponse.class);
        when(response.toMap()).thenReturn(Map.of("errors",
                List.of(Map.of("type", "NOT_RATE_LIMITED",
                        "message", "not limited"))));

        return new FieldAccessException(mock(ClientGraphQlRequest.class), response,
                mock(ClientResponseField.class));
    }

    static Stream<Arguments> upstreamExceptions() {
        return Stream.of(
                arguments(httpException(HttpStatus.UNAUTHORIZED, HttpHeaders.EMPTY),
                        ERROR, LOG_GITHUB_REJECTED_TOKEN + ": status=401"),

                arguments(httpException(HttpStatus.FORBIDDEN, HttpHeaders.EMPTY),
                        ERROR, LOG_GITHUB_REJECTED_TOKEN + ": status=403"),

                arguments(httpException(HttpStatus.FORBIDDEN,
                                headers(Map.of(RATE_LIMIT_REMAINING_HEADER, "0"))),
                        WARN, LOG_RATE_LIMIT_REACHED + ": status=403, retryAfter=null"),

                arguments(httpException(HttpStatus.FORBIDDEN,
                                headers(Map.of(HttpHeaders.RETRY_AFTER, "90",
                                        RATE_LIMIT_REMAINING_HEADER, "-1"))),
                        WARN, LOG_RATE_LIMIT_REACHED + ": status=403, retryAfter=90"),

                arguments(httpException(HttpStatus.FORBIDDEN,
                                null),
                        ERROR, LOG_GITHUB_REJECTED_TOKEN + ": status=403"),

                arguments(httpException(HttpStatus.TOO_MANY_REQUESTS,
                                null),
                        WARN, LOG_RATE_LIMIT_REACHED + ": status=429"),

                arguments(httpException(HttpStatus.TOO_MANY_REQUESTS,
                                headers(Map.of(HttpHeaders.RETRY_AFTER, "60"))),
                        WARN, LOG_RATE_LIMIT_REACHED + ": status=429, retryAfter=60"),

                arguments(httpException(HttpStatus.SERVICE_UNAVAILABLE, HttpHeaders.EMPTY),
                        WARN, LOG_GITHUB_ERROR_RECEIVED + ": status=503"),

                arguments(new ResourceAccessException(I_O_ERROR_ON_POST_REQUEST,
                        new SocketTimeoutException(READ_TIMED_OUT)), WARN, LOG_GITHUB_UNREACHABLE
                        + ": java.net.SocketTimeoutException: " + READ_TIMED_OUT),

                arguments(new GraphQlTransportException(
                                "error message", null, mock(GraphQlRequest.class)),
                        WARN, LOG_UPSTREAM_FAILURE_GITHUB +
                                ": org.springframework.graphql.client.GraphQlTransportException"),

                arguments(getGraphQlRateLimitedException(),
                        WARN, LOG_RATE_LIMIT_REACHED + ": graphql"),

                arguments(getFieldAccessException_notGraphQlRateLimitedException(),
                        WARN, LOG_UPSTREAM_FAILURE_GITHUB
                                + ": org.springframework.graphql.client.FieldAccessException"),

                arguments(new RestClientException(UNEXPECTED_UPSTREAM_RESPONSE),
                        WARN, LOG_UPSTREAM_FAILURE_GITHUB
                                + ": org.springframework.web.client.RestClientException: " +
                                UNEXPECTED_UPSTREAM_RESPONSE),

                arguments(mock(CallNotPermittedException.class),
                        WARN, LOG_GITHUB_CIRCUIT_OPEN)
        );
    }

    @ExtendWith(OutputCaptureExtension.class)
    @ParameterizedTest
    @MethodSource("upstreamExceptions")
    void getCalendar_502_upstreamExceptions_KnownUsername(
            Exception e, String level, String expectedLine, CapturedOutput logs) {
        //given username
        String username = KNOWN_USERNAME;

        when(service.getCalendarOutput(username)).thenThrow(e);

        //when
        //then
        assertThat(mvc.get().uri(CONTROLLER_URL_WITH_USERNAME, username))
                .hasStatus(HttpStatus.BAD_GATEWAY)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson()
                .isStrictlyEqualTo(new ClassPathResource(
                        "json/calendar_502_bad_gateway.json"));

        assertThat(logs.getOut().lines().filter(line -> line.contains(expectedLine)))
                .singleElement(as(InstanceOfAssertFactories.STRING))
                .contains(level);

        assertThat(logs.getOut()).doesNotContain(STACK_DELIMITER);
        verify(service).getCalendarOutput(username);
    }

    @Test
    void getCalendar_500_unexpectedException_noDetailsLeaked() {
        //given username
        String username = KNOWN_USERNAME;

        when(service.getCalendarOutput(username)).thenThrow(
                new IllegalStateException(INTERNAL_DETAILS_TO_AVOID_LOG_LEAKING));

        //when
        //then
        assertThat(mvc.get().uri(CONTROLLER_URL_WITH_USERNAME, username))
                .hasStatus(HttpStatus.INTERNAL_SERVER_ERROR)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson()
                .isStrictlyEqualTo(new ClassPathResource("json/calendar_500_unexpected.json"));

        verify(service).getCalendarOutput(username);
    }

    @Test
    void postCalendar_405_methodNotAllowed() {
        //when
        //then
        assertThat(mvc.post().uri(CONTROLLER_URL_WITH_USERNAME, KNOWN_USERNAME))
                .hasStatus(HttpStatus.METHOD_NOT_ALLOWED)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .headers().containsHeader(HttpHeaders.ALLOW);

        verifyNoInteractions(service);
    }
}
