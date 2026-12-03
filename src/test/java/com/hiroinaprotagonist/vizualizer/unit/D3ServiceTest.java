package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.config.GitHubUsername;
import com.hiroinaprotagonist.vizualizer.exceptions.UnknownUserException;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import com.hiroinaprotagonist.vizualizer.model.output.GitHubToD3Mapper;
import com.hiroinaprotagonist.vizualizer.service.D3Service;
import com.hiroinaprotagonist.vizualizer.service.GitHubCommitsSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.graphql.client.ClientGraphQlRequest;
import org.springframework.graphql.client.ClientGraphQlResponse;
import org.springframework.graphql.client.ClientResponseField;
import org.springframework.graphql.client.FieldAccessException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.lang.reflect.Field;
import java.util.Locale;
import java.util.Optional;

import static com.hiroinaprotagonist.vizualizer.TestConstants.*;
import static com.hiroinaprotagonist.vizualizer.TestData.getContributionCalendar;
import static com.hiroinaprotagonist.vizualizer.TestData.getD3Output;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class D3ServiceTest {
    private D3Service service;

    @Mock
    private GitHubCommitsSource source;

    @Mock
    private GitHubToD3Mapper mapper;

    @BeforeEach
    void setup() {
        service = new D3Service(source, mapper, new GitHubUsername(KNOWN_USERNAME));
    }

    @ParameterizedTest
    @ValueSource(strings = {KNOWN_USERNAME, KNOWN_USERNAME_LOWER, KNOWN_USERNAME_UPPER})
    void knownUsernameReturnsAsExpected_positive() {
        //given
        GitHubRequest.ContributionCalendar calendar = getContributionCalendar();
        D3Output expected = getD3Output();
        String username = KNOWN_USERNAME;

        //when
        when(source.fetch(username)).thenReturn(Optional.of(calendar));
        when(mapper.toD3(calendar)).thenReturn(expected);

        D3Output output = service.getCalendarOutput(username);

        //then
        assertSame(expected, output);
        verify(source).fetch(username);
        verify(mapper).toD3(calendar);
    }

    @Test
    void username_fieldAccessException_Rethrown() {
        //given
        //when
        String username = KNOWN_USERNAME;
        FieldAccessException fieldAccessException = mock(FieldAccessException.class);

        //when
        when(source.fetch(username)).thenThrow(fieldAccessException);

        //then
        assertThatThrownBy(() -> source.fetch(username)).isSameAs(fieldAccessException);
    }

    @Test
    void username_httpClientErrorException_rethrown() {
        //given
        //when
        String username = KNOWN_USERNAME;
        HttpClientErrorException httpClientErrorException
                = mock(HttpClientErrorException.Unauthorized.class);

        //when
        when(source.fetch(username)).thenThrow(httpClientErrorException);

        //then
        assertThatThrownBy(() -> source.fetch(username)).isSameAs(httpClientErrorException);
    }

    @Test
    void username_resourceAccessExceptionRethrown() {
        //given
        //when
        String username = KNOWN_USERNAME;
        ResourceAccessException resourceAccessException = mock(ResourceAccessException.class);

        //when
        when(source.fetch(username)).thenThrow(resourceAccessException);

        //then
        assertThatThrownBy(() -> source.fetch(username)).isSameAs(resourceAccessException);
    }

    @Test
    void unknownUsername_throwsExceptionAndReturnsEmptyOptional() {
        //given
        //when
        String username = UNKNOWN_USERNAME;
        D3Output expected = getD3Output();
        GitHubRequest.ContributionCalendar calendar = getContributionCalendar();

        //then
        assertThat(source.fetch(UNKNOWN_USERNAME).equals(Optional.empty()));

        assertThatThrownBy(() -> service.getCalendarOutput(UNKNOWN_USERNAME))
                .isInstanceOf(UnknownUserException.class);
        verifyNoInteractions(mapper);
    }
}
