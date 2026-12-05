package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.exceptions.InvalidUpstreamDataException;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionCalendar;
import com.hiroinaprotagonist.vizualizer.model.output.D3DataPoint;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import com.hiroinaprotagonist.vizualizer.model.output.GitHubToD3Mapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.time.LocalDate;

import static com.hiroinaprotagonist.vizualizer.model.output.GitHubToD3Mapper.INPUT_MUST_NOT_BE_NULL;
import static com.hiroinaprotagonist.vizualizer.util.TestConstants.*;
import static com.hiroinaprotagonist.vizualizer.util.TestData.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class GitHubToD3MapperTest {
    private final GitHubToD3Mapper mapper = new GitHubToD3Mapper();

    @Test
    void nullInput_expectedMessage() {
        //then
        assertThatThrownBy(() -> mapper.toD3(null))
                .isInstanceOf(InvalidUpstreamDataException.class)
                .hasMessage(INPUT_MUST_NOT_BE_NULL);
    }

    void outputMapperAssertions(ContributionCalendar input, D3Output output) {
        assertEquals(input.totalContributions(), output.getTotalCommits());

        assertEquals(OLDEST_DATE, output.getOldest().getDate());
        assertEquals(NEWEST_DATE, output.getNewest().getDate());

        assertThat(output.getPoints()).isNotNull();
        assertThat(output.getPoints()).extracting(D3DataPoint::getDate).isSorted();

        assertEquals(OLDEST_DATE,
                output.getPoints().get(0).getDate());
        assertEquals(OLDEST_DATE_POINTS,
                output.getPoints().get(0).getValue());

        assertEquals(NEWEST_DATE,
                output.getPoints().get(output.getPoints().size()-1).getDate());
        assertEquals(NEWEST_DATE_POINTS,
                output.getPoints().get(output.getPoints().size()-1).getValue());
    }

    @Test
    void expectedDataMappedCorrectly() {
        //given
        ContributionCalendar input = getContributionCalendar();

        //then
        assertEquals(TOTAL_COMMITS, input.totalContributions());

        assertEquals(OLDEST_DATE,
                input.weeks().get(0).contributionDays().get(0).date());
        assertEquals(NEWEST_DATE,
                input.weeks().get(input.weeks().size()-1)
                    .contributionDays().get(input.weeks().get(input.weeks().size()-1)
                        .contributionDays().size()-1).date());

        //when
        D3Output output = mapper.toD3(input);

        //then
        assertEquals(TOTAL_COMMITS, output.getTotalCommits());
        outputMapperAssertions(input, output);
    }

    @Test
    void unsortedDataMappedCorrectly() {
        //given
        ContributionCalendar input = buildUnsortedContributionCalendar();

        //then
        assertEquals(TOTAL_UNSORTED_COMMITS, input.totalContributions());

        assertEquals(LocalDate.of(2026, 11, 15),
                input.weeks().get(0).contributionDays().get(0).date());
        assertEquals(LocalDate.of(2025, 11, 22),
                input.weeks().get(input.weeks().size()-1)
                    .contributionDays().get(input.weeks().get(input.weeks().size()-1)
                        .contributionDays().size()-1).date());

        //when
        D3Output output = mapper.toD3(input);

        //then
        assertEquals(TOTAL_UNSORTED_COMMITS, output.getTotalCommits());
        outputMapperAssertions(input, output);
    }

    @Test
    void emptyPoints_mapsToNull() {
        //given
       ContributionCalendar input = getContributionCalendarNullWeeks();

        //when
        D3Output output = mapper.toD3(input);

        //then
        assertEquals(input.totalContributions(), output.getTotalCommits());
        assertThat(output.getPoints()).isEmpty();
        assertNull(output.getOldest());
        assertNull(output.getNewest());
    }
}
