package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.*;
import jakarta.validation.constraints.AssertTrue;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.hiroinaprotagonist.vizualizer.TestData.*;
import static org.junit.jupiter.api.Assertions.*;

public class GitHubRequestTest {

    @Test
    void ContributionCalendarNotNullListOfWeeks() {
        //given
        List<Week> weeks = List.of(getWeek());

        //when
        ContributionCalendar calendar = ContributionCalendar
                .builder()
                .totalContributions(0L)
                .weeks(weeks)
                .build();

        //then
        assertIterableEquals(calendar.weeks(), List.copyOf(weeks));
    }

    @Test
    void ContributionCalendarNullListOfWeeks() {
        //given
        //when
        ContributionCalendar calendar = ContributionCalendar
                .builder()
                .totalContributions(0L)
                .weeks(null)
                .build();

        //then
        assertIterableEquals(calendar.weeks(), List.of());
    }

    @Test
    void WeekWithNonNullListOfDays_positive() {
        //given
        List<ContributionDay> days = getContributionDays();

        //when
        Week week = Week.builder().contributionDays(days).build();

        //then
        assertIterableEquals(days, week.contributionDays());
    }

    @Test
    void WeekWithNullListOfDays_positive() {
        //given

        //when
        Week week = Week.builder().contributionDays(null).build();

        //then
        assertIterableEquals(List.of(), week.contributionDays());
    }
}
