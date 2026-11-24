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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

import java.util.Optional;

import static com.hiroinaprotagonist.vizualizer.TestConstants.*;
import static com.hiroinaprotagonist.vizualizer.TestData.getContributionCalendar;
import static com.hiroinaprotagonist.vizualizer.TestData.getD3Output;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

//Ref: https://claude.ai/chat/bd49a358-e35a-4ef3-b1b0-04d745ad50c6

@ExtendWith(MockitoExtension.class)
@TestPropertySource(properties = {
        "commits.github.username=" + KNOWN_USERNAME})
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

    @Test
    void knownUsernameReturnsAsExpected_positive() throws UnknownUserException {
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
    void unknownUsernameThrowsException_negative() throws UnknownUserException {
        //given
        String username = UNKNOWN_USERNAME;
        D3Output expected = getD3Output();
        GitHubRequest.ContributionCalendar calendar = getContributionCalendar();

        //when
//        when(service.getCalendarOutput(username)).thenThrow(new UnknownUserException(username));
//        when(mapper.toD3(calendar)).thenReturn(expected);

        //then
        assertThrows(UnknownUserException.class,
                () -> service.getCalendarOutput(UNKNOWN_USERNAME));
        verifyNoInteractions(source, mapper);
    }
}
