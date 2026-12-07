package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.controller.D3Controller;
import com.hiroinaprotagonist.vizualizer.exceptions.UnknownUserException;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import com.hiroinaprotagonist.vizualizer.service.D3Service;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.graphql.GraphQlRequest;
import org.springframework.graphql.client.ClientGraphQlRequest;
import org.springframework.graphql.client.ClientGraphQlResponse;
import org.springframework.graphql.client.ClientResponseField;
import org.springframework.graphql.client.FieldAccessException;
import org.springframework.graphql.client.GraphQlClientException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import static com.hiroinaprotagonist.vizualizer.config.web.RejectPathParametersFilter.NOSNIFF;
import static com.hiroinaprotagonist.vizualizer.config.web.RejectPathParametersFilter.X_CONTENT_TYPE_OPTIONS;
import static com.hiroinaprotagonist.vizualizer.exceptions.ApiExceptionHandler.UPSTREAM_FAILURE_DETAIL;
import static com.hiroinaprotagonist.vizualizer.exceptions.ApiExceptionHandler.UPSTREAM_FAILURE_FROM_GIT_HUB_API;
import static com.hiroinaprotagonist.vizualizer.util.DeserializationHelper.processJsonFile;
import static com.hiroinaprotagonist.vizualizer.util.TestConstants.*;
import static com.hiroinaprotagonist.vizualizer.util.TestData.getD3Output;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@WebMvcTest(controllers = D3Controller.class,
        properties = {
                "commits.frontend.origins=" + FRONTEND_ORIGIN,
                "logging.level.com.hiroinaprotagonist.vizualizer.exceptions=INFO"
        })
class D3ControllerTest {
    private static final String INTERNAL_DETAILS_TO_AVOID_LOG_LEAKING =
            "Internal details to avoid log leaking";

    public static final String CONTROLLER_URL_WITH_USERNAME = "/api/github/calendar/{username}";
    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private D3Service service;

    private static final String JSON_CALENDAR_200_JSON = "json/calendar_200.json";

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
    @CsvSource({INVALID_USERNAME_CODED_SEMICOLON+",json/calendar_400_invalid_user_with_coded_semicolon.json",
            UNKNOWN_USERNAME_CODED_SEMICOLON+",json/calendar_400_unknown_user_with_coded_semicolon.json"})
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

    static Stream<Exception> upstreamExceptions() {
        return Stream.of(
                HttpClientErrorException.create(
                        BAD_CREDENTIALS,
                        HttpStatus.UNAUTHORIZED,
                        "Unauthorized",
                        HttpHeaders.EMPTY,
                        ("{\"message\":\"" + BAD_CREDENTIALS + "\"}").getBytes(),
                        StandardCharsets.UTF_8),
                HttpServerErrorException.create(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Service Unavailable",
                        HttpHeaders.EMPTY,
                        new byte[0],
                        StandardCharsets.UTF_8),
                //mocked
                new FieldAccessException(
                        mock(ClientGraphQlRequest.class),
                        mock(ClientGraphQlResponse.class),
                        mock(ClientResponseField.class)),
                new GraphQlClientException("message", null, mock(GraphQlRequest.class)),
                new RestClientException("Rest client exception encountered"),
                new ResourceAccessException("Unable to access resource")
        );
    }

    @ExtendWith(OutputCaptureExtension.class)
    @ParameterizedTest
    @MethodSource("upstreamExceptions")
    void getCalendar_upstreamExceptions_KnownUsername(Exception e, CapturedOutput logs) {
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

        assertThat(logs.getOut())
                .contains(WARN, UPSTREAM_FAILURE_FROM_GIT_HUB_API + e.toString())
                .doesNotContain("\tat ");   //no stack trace in INFO log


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
