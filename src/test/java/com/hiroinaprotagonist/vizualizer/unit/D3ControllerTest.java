package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.controller.D3Controller;
import com.hiroinaprotagonist.vizualizer.exceptions.UnknownUserException;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import com.hiroinaprotagonist.vizualizer.service.D3Service;
import graphql.GraphQLException;
import org.junit.jupiter.api.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tools.jackson.databind.ObjectMapper;

import java.io.*;

import static com.hiroinaprotagonist.vizualizer.TestConstants.KNOWN_USERNAME;
import static com.hiroinaprotagonist.vizualizer.TestConstants.UNKNOWN_USERNAME;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@WebMvcTest(D3Controller.class)
@SpringJUnitConfig(initializers = ConfigDataApplicationContextInitializer.class)
public class D3ControllerTest {

    @Autowired
    private MockMvcTester mock;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private D3Service service;

    @Test
    void getCalendar_Success_KnownUsername() throws IOException, UnknownUserException {
        //given
        String filepath = "json/calendar_200.json";
        String username = UNKNOWN_USERNAME;
        D3Output expected = processJsonFile(filepath, D3Output.class);

        //when
        when(service.getCalendarOutput(username)).thenReturn(expected);

        //then
        assertThat(mock.get().uri("/api/github/calendar/{username}", username))
                .hasStatus(HttpStatus.OK)
                .hasContentType(String.valueOf(MediaType.APPLICATION_JSON))
                .bodyJson()
                .isStrictlyEqualTo(new ClassPathResource(filepath));
    }

    @Test
    void getCalendar_wrongUsername() throws UnknownUserException {
        //given
        String username = UNKNOWN_USERNAME;

        //when
        when(service.getCalendarOutput(anyString())).thenThrow(new UnknownUserException(username));

        //then
        assertThat(mock.get().uri("/api/github/calendar/{username}", username))
                .hasStatus(HttpStatus.NOT_FOUND)
                .hasContentType(String.valueOf(MediaType.parse("application/problem+json")))
                .bodyJson()
                .isStrictlyEqualTo(new ClassPathResource("json/calendar_400_unknown_user.json"));
    }

    @Test
    void getCalendar_illegalArgument() throws UnknownUserException {
        //given
        String username = KNOWN_USERNAME;

        //when
        when(service.getCalendarOutput(anyString())).thenThrow(new IllegalArgumentException());

        //then
        assertThat(mock.get().uri("/api/github/calendar/{username}", username))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .hasContentType(String.valueOf(MediaType.parse("application/problem+json")))
                .bodyJson()
                .isStrictlyEqualTo(new ClassPathResource("json/calendar_400_bad_request.json"));
    }

    @Test
    void getCalendar_upstreamError() throws UnknownUserException {
        //given
        String username = KNOWN_USERNAME;

        //when
        when(service.getCalendarOutput(anyString())).thenThrow(new GraphQLException());

        //then
        assertThat(mock.get().uri("/api/github/calendar/{username}", username))
                .hasStatus(HttpStatus.BAD_GATEWAY)
                .hasContentType(String.valueOf(MediaType.parse("application/problem+json")))
                .bodyJson()
                .isStrictlyEqualTo(new ClassPathResource("json/calendar_502_bad_gateway.json"));
    }

    public <T> T processJsonFile(String filepath, Class<T> type ) throws IOException {
        //jackson
        try (InputStream input = new ClassPathResource(filepath).getInputStream()) {
            return objectMapper.readValue(input, type);
        }
    }
}
