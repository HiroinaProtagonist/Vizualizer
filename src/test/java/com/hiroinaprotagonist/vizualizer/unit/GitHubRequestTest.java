package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionCalendar;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionDay;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.Week;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.hiroinaprotagonist.vizualizer.util.TestConstants.OLDEST_DATE;
import static com.hiroinaprotagonist.vizualizer.util.TestConstants.SAMPLE_COMMITS_VALUE;
import static com.hiroinaprotagonist.vizualizer.util.TestData.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;

public class GitHubRequestTest {

    @Test
    void contributionCalendar_notNullListOfWeeks() {
        //given
        List<Week> weeks = getWeeks();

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
    void contributionCalendar_notNullListOfWeeks_defensiveCopyEffective() {
        //given
        List<Week> weeks = new ArrayList<>(getWeeks());

        ContributionCalendar calendar = ContributionCalendar
                .builder()
                .totalContributions(0L)
                .weeks(weeks)
                .build();

        //when
        weeks.add(getWeek(0));

        //then
        assertThat(calendar.weeks()).hasSize(53);
        assertThat(weeks).hasSize(54);
        assertThatThrownBy(() ->  calendar.weeks().add(getWeek(1)))
                .isInstanceOf(UnsupportedOperationException.class);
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
        List<ContributionDay> days = new ArrayList<>(getContributionDays());

        Week week = new Week(days);

        //when
        days.add(getContributionDay(SAMPLE_COMMITS_VALUE,
                OLDEST_DATE.minusDays(1)));

        //then
        assertThat(week.contributionDays()).hasSize(7);
        assertThat(days).hasSize(8);
        assertThatThrownBy(() -> week.contributionDays().add(days.get(0)))
                .isInstanceOf(UnsupportedOperationException.class);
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
