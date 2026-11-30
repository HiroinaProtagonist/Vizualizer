package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.controller.D3Controller;
import com.hiroinaprotagonist.vizualizer.exceptions.UnknownUserException;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import com.hiroinaprotagonist.vizualizer.service.D3Service;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.graphql.GraphQlRequest;
import org.springframework.graphql.client.GraphQlClientException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;

import static com.hiroinaprotagonist.vizualizer.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@WebMvcTest(D3Controller.class)
public class D3ControllerTest {
    //TODO Frontend should block any data that is invalid or unknown username

    public static final String CONTROLLER_URL_WITH_USERNAME = "/api/github/calendar/{username}";
    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private D3Service service;

    private static final String JSON_CALENDAR_200_JSON = "json/calendar_200.json";

    @Test
    void getCalendar_Success_KnownUser() throws IOException, UnknownUserException {
        //given

        String username = KNOWN_USERNAME;
        D3Output expected = processJsonFile(JSON_CALENDAR_200_JSON, D3Output.class);

        //when
        when(service.getCalendarOutput(username)).thenReturn(expected);
        MockMvcTester.MockMvcRequestBuilder
                output = mvc.get().uri(CONTROLLER_URL_WITH_USERNAME, username);

        //then
        assertThat(output)
                .hasStatus(HttpStatus.OK)
                .hasContentType(MediaType.APPLICATION_JSON)
                .bodyJson().isStrictlyEqualTo(new ClassPathResource(JSON_CALENDAR_200_JSON));

        verify(service).getCalendarOutput(KNOWN_USERNAME);
    }

    @ParameterizedTest
    @CsvSource({KNOWN_USERNAME_SEMICOLON+",json/calendar_400_valid_user_with_semicolon.json",
            UNKNOWN_USERNAME_SEMICOLON+",json/calendar_400_unknown_user_with_semicolon.json",
            INVALID_USERNAME_SEMICOLON+",json/calendar_400_invalid_user_with_semicolon.json"})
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
                .bodyJson()
                .isStrictlyEqualTo(
                        new ClassPathResource(jsonTestFilename));

        verifyNoInteractions(service);
    }

    @Test
    void getCalendar_invalidUser() {
        //given
        String username = INVALID_USERNAME;

        //when
        //then
        assertThat(mvc.get().uri(CONTROLLER_URL_WITH_USERNAME, username))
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

        //when
        when(service.getCalendarOutput(username))
                .thenThrow(new UnknownUserException(username));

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
        //given
        String username = INVALID_PATH;

        //when


        //then
        assertThat(mvc.get().uri(CONTROLLER_URL_WITH_USERNAME, username))
                .hasStatus(HttpStatus.NOT_FOUND)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().isStrictlyEqualTo(new ClassPathResource("json/calendar_404_no_resource_found.json"));

        verifyNoInteractions(service);

    }

    @Test
    void getCalendar_upstreamError_graphQlClientException() {
        //given
        String username = KNOWN_USERNAME;

        //when
        when(service.getCalendarOutput(username))
                .thenThrow(new GraphQlClientException("message", null, mock(GraphQlRequest.class)));

        //then
        assertThat(mvc.get().uri(CONTROLLER_URL_WITH_USERNAME, username))
                .hasStatus(HttpStatus.BAD_GATEWAY)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson()
                .isStrictlyEqualTo(new ClassPathResource("json/calendar_502_bad_gateway.json"));

        verify(service).getCalendarOutput(KNOWN_USERNAME);
    }

    @Test
    void getCalendar_upstreamError_restClientException() {
        //given
        String username = KNOWN_USERNAME;

        //when
        when(service.getCalendarOutput(username))
                .thenThrow(new RestClientException("Rest client exception encountered"));

        //then
        assertThat(mvc.get().uri(CONTROLLER_URL_WITH_USERNAME, username))
                .hasStatus(HttpStatus.BAD_GATEWAY)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson()
                .isStrictlyEqualTo(new ClassPathResource("json/calendar_502_bad_gateway.json"));

        verify(service).getCalendarOutput(KNOWN_USERNAME);
    }

    @Test
    void getCalendar_upstreamError_ResourceAccessException() {
        //given
        String username = KNOWN_USERNAME;

        //when
        when(service.getCalendarOutput(username))
                .thenThrow(new ResourceAccessException("Unable to access resource"));

        //then
        assertThat(mvc.get().uri(CONTROLLER_URL_WITH_USERNAME, username))
                .hasStatus(HttpStatus.BAD_GATEWAY)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson()
                .isStrictlyEqualTo(new ClassPathResource("json/calendar_502_bad_gateway.json"));

        verify(service).getCalendarOutput(KNOWN_USERNAME);
    }

    public <T> T processJsonFile(String filepath, Class<T> type ) throws IOException {
        //jackson
        try (InputStream input = new ClassPathResource(filepath).getInputStream()) {
            return objectMapper.readValue(input, type);
        }
    }
}
