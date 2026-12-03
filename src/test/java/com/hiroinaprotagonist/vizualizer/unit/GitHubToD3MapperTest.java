package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import com.hiroinaprotagonist.vizualizer.model.output.GitHubToD3Mapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.*;

import java.time.LocalDate;
import java.util.List;

import static com.hiroinaprotagonist.vizualizer.TestConstants.*;
import static com.hiroinaprotagonist.vizualizer.TestConstants.FIRST_DAY;
import static com.hiroinaprotagonist.vizualizer.TestConstants.MONTH;
import static com.hiroinaprotagonist.vizualizer.TestData.*;
import static graphql.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;


class GitHubToD3MapperTest {
    @Mock
    private GitHubToD3Mapper mapper = new GitHubToD3Mapper();

    @Test
    void expectedDataMappedCorrectly() {
        //given
        ContributionCalendar input = getContributionCalendar();

        //when
        D3Output output = mapper.toD3(input);

        //then
        assertEquals(TOTAL_COMMITS, input.totalContributions());
        assertEquals(TOTAL_COMMITS, output.getTotalCommits());
        assertEquals(LocalDate.of(YEAR, MONTH, FIRST_DAY),
                input.weeks().get(0).contributionDays().get(0).date());
        assertEquals(LocalDate.of(YEAR, MONTH, FIRST_DAY),
                output.getOldest().getDate());
        assertEquals(LocalDate.of(YEAR, MONTH, FIRST_DAY+6),
                output.getNewest().getDate());

        assertNotNull(output.getPoints());
        assertEquals(LocalDate.of(YEAR, MONTH, FIRST_DAY+6),
                output.getPoints().get(output.getPoints().size()-1).getDate());
        assertEquals(BASE_COMMITS_VALUE,
                output.getPoints().get(0).getValue());
    }

    @Test
    void emptyPoints_mapsToNull() {
        //given
       ContributionCalendar input = getContributionCalendarNullWeeks();

        //when
        D3Output output = mapper.toD3(input);

        //then
        assertEquals(input.totalContributions(), output.getTotalCommits());
        assertNull(output.getOldest());
        assertNull(output.getNewest());
    }

    @Test
    void PointsNotEmpty_mapsToOldestNewest_asExpected() {
        //given
        ContributionCalendar input = getContributionCalendar();

        int lastInputWeekIndex = input.weeks().size()-1;
        List<ContributionDay> daysOfLastInputWeek = input.weeks()
                .get(lastInputWeekIndex).contributionDays();

        ContributionDay lastDayOfLastInputWeek = daysOfLastInputWeek
                .get(daysOfLastInputWeek.size()-1);

        //when
        D3Output output = mapper.toD3(input);

        //then
        assertEquals(input.weeks().get(0).contributionDays().get(0).date(),
                output.getOldest().getDate());
        assertEquals(lastDayOfLastInputWeek.date(),
                output.getNewest().getDate());
    }
}
