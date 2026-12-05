package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.config.GitHubUsername;
import com.hiroinaprotagonist.vizualizer.exceptions.InvalidUpstreamDataException;
import com.hiroinaprotagonist.vizualizer.exceptions.UnknownUserException;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import com.hiroinaprotagonist.vizualizer.model.output.GitHubToD3Mapper;
import com.hiroinaprotagonist.vizualizer.service.CommitsSource;
import com.hiroinaprotagonist.vizualizer.service.D3Service;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.graphql.client.ClientGraphQlRequest;
import org.springframework.graphql.client.ClientGraphQlResponse;
import org.springframework.graphql.client.ClientResponseField;
import org.springframework.graphql.client.FieldAccessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.stream.Stream;

import static com.hiroinaprotagonist.vizualizer.exceptions.ApiExceptionHandler.UPSTREAM_DATA_ERROR;
import static com.hiroinaprotagonist.vizualizer.util.TestConstants.*;
import static com.hiroinaprotagonist.vizualizer.util.TestData.getContributionCalendar;
import static com.hiroinaprotagonist.vizualizer.util.TestData.getD3Output;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class D3ServiceTest {
    private D3Service service;

    @Mock
    private CommitsSource source;

    @Mock
    private GitHubToD3Mapper mapper;

    @BeforeEach
    void setup() {
        service = new D3Service(source, mapper, new GitHubUsername(KNOWN_USERNAME));
    }

    @ParameterizedTest
    @ValueSource(strings = {KNOWN_USERNAME, KNOWN_USERNAME_LOWER, KNOWN_USERNAME_UPPER})
    void knownUsernameReturnsAsExpected(String username) {
        //given
        GitHubRequest.ContributionCalendar calendar = getContributionCalendar();
        D3Output expected = getD3Output();

        //when
        when(source.fetch(username)).thenReturn(Optional.of(calendar));
        when(mapper.toD3(calendar)).thenReturn(expected);

        D3Output output = service.getCalendarOutput(username);

        //then
        assertSame(expected, output);
        verify(source).fetch(username);
        verify(mapper).toD3(calendar);
    }

    static Stream<RuntimeException> upstreamExceptions() {
        return Stream.of(
                HttpClientErrorException.create(HttpStatus.UNAUTHORIZED, "Unauthorized",
                        HttpHeaders.EMPTY, new byte[0], StandardCharsets.UTF_8),
                new ResourceAccessException("timed out"),
                new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR)
        );
    }

    @ParameterizedTest
    @MethodSource("upstreamExceptions")
    void knownUsername_otherException_rethrown(RuntimeException exception) {
        //given
        String username = KNOWN_USERNAME;

        //when
        when(source.fetch(username)).thenThrow(exception);

        //then
        assertThatThrownBy(() -> service.getCalendarOutput(username)).isSameAs(exception);
        verifyNoInteractions(mapper);
    }

    @Test
    void knownUsername_fieldAccessException_rethrown() {
        //given
        String username = KNOWN_USERNAME;

        FieldAccessException fieldAccessException = new FieldAccessException(
                mock(ClientGraphQlRequest.class),
                mock(ClientGraphQlResponse.class),
                mock(ClientResponseField.class));

        //when
        when(source.fetch(username)).thenThrow(fieldAccessException);

        //then
        assertThatThrownBy(() -> service.getCalendarOutput(username)).isSameAs(fieldAccessException);
        verifyNoInteractions(mapper);
    }

    @Test
    void unknownUsername_throwsUnknownUserException() {
        //when
        assertThatThrownBy(() -> service.getCalendarOutput(UNKNOWN_USERNAME))
                .isInstanceOf(UnknownUserException.class);

        //then
        verifyNoInteractions(mapper, source);
    }

    @Test
    void mapper_throwsInvalidUpstreamDataException() {
        //given
        InvalidUpstreamDataException exception
                = new InvalidUpstreamDataException(UPSTREAM_DATA_ERROR);
        //when
        when(source.fetch(KNOWN_USERNAME)).thenReturn(Optional.of(getContributionCalendar()));
        when(mapper.toD3(any())).thenThrow(exception);

        //then
        assertThatThrownBy(() -> service.getCalendarOutput(KNOWN_USERNAME))
                .isSameAs(exception);

        verify(mapper).toD3(getContributionCalendar());
    }

    @Test
    void notFoundUpstream_emptyOptional_unknownUserException() {
        //when
        when(source.fetch(KNOWN_USERNAME)).thenReturn(Optional.empty());

        //then
        assertThatThrownBy(() -> service.getCalendarOutput(KNOWN_USERNAME))
                .isInstanceOf(UnknownUserException.class);
        verifyNoInteractions(mapper);
    }
}
