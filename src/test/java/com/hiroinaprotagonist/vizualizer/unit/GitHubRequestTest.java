package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionCalendar;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionDay;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.Week;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.hiroinaprotagonist.vizualizer.TestConstants.BASE_COMMITS_VALUE;
import static com.hiroinaprotagonist.vizualizer.TestConstants.OLDEST_DATE;
import static com.hiroinaprotagonist.vizualizer.TestData.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class GitHubRequestTest {

    @Test
    void ContributionCalendar_notNullListOfWeeks() {
        //given
        List<Week> weeks = List.of(getWeek());

        //when
        ContributionCalendar calendar = ContributionCalendar
                .builder()
                .totalContributions(0L)
                .weeks(weeks)
                .build();

        //then
        assertIterableEquals(List.copyOf(weeks), calendar.weeks());
    }

    @Test
    void ContributionCalendar_notNullListOfWeeks_defensiveCopyEffective() {
        //given
        List<Week> weeks = List.of(getWeek());

        //when
        ContributionCalendar initialCalendar = ContributionCalendar
                .builder()
                .totalContributions(0L)
                .weeks(weeks)
                .build();

        ContributionCalendar calendar = ContributionCalendar
                .builder()
                .totalContributions(0L)
                .weeks(weeks)
                .build();

        //then
        assertIterableEquals(List.copyOf(weeks), calendar.weeks());
        assertThatThrownBy(() ->  calendar.weeks().add(getWeek()))
                .isInstanceOf(UnsupportedOperationException.class);

        assertThat(calendar).isEqualTo(initialCalendar);
    }

    @Test
    void contributionCalendar_nullListOfWeeks() {
        //given
        //when
        ContributionCalendar calendar = ContributionCalendar
                .builder()
                .totalContributions(0L)
                .weeks(null)
                .build();

        //then
        assertIterableEquals(List.of(), calendar.weeks());
    }

    @Test
    void week_notNullListOfDays() {
        //given
        List<ContributionDay> days = getContributionDays();

        //when
        Week week = Week.builder().contributionDays(days).build();

        //then
        assertIterableEquals(days, week.contributionDays());
    }

    @Test
    void week_notNullListOfDays_defensiveCopyEffective() {
        //given
        List<ContributionDay> initial_days = getContributionDays();
        List<ContributionDay> days = getContributionDays();

        //when
        Week week = Week.builder().contributionDays(days).build();

        //then
        assertIterableEquals(days, week.contributionDays());
        assertThatThrownBy(() -> days.add(
                getContributionDay(OLDEST_DATE.minusDays(1L), BASE_COMMITS_VALUE)))
                .isInstanceOf(UnsupportedOperationException.class);

        assertThat(initial_days).isEqualTo(days);
    }

    @Test
    void week_nullListOfDays() {
        //given
        //when
        Week week = Week.builder().contributionDays(null).build();

        //then
        assertIterableEquals(List.of(), week.contributionDays());
    }
}
