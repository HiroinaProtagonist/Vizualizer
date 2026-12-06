package com.hiroinaprotagonist.vizualizer.util;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;

import static com.hiroinaprotagonist.vizualizer.util.TestConstants.*;
import static com.hiroinaprotagonist.vizualizer.util.TestData.*;
import static org.assertj.core.api.Assertions.assertThat;

class TestDataTest {

    @Test
    void calendarDeserializesCorrectly() {
        //when
        GitHubRequest.ContributionCalendar calendar = getContributionCalendar();

        GitHubRequest.ContributionDay firstDay = getFirstDay(calendar);
        GitHubRequest.ContributionDay lastDay = getLastDay(calendar);

        //then
        assertThat(calendar.totalContributions()).isEqualTo(TOTAL_COMMITS);

        assertThat(lastDay.contributionCount()).isEqualTo(NEWEST_DATE_POINTS);
        assertThat(lastDay.date()).isEqualTo(NEWEST_DATE);

        assertThat(firstDay.contributionCount()).isEqualTo(OLDEST_DATE_POINTS);
        assertThat(firstDay.date()).isEqualTo(OLDEST_DATE);
    }

    @Test
    void buildUnsortedCalendarBuildsExpectedCalendar() {
        //when
        GitHubRequest.ContributionCalendar calendar = buildUnsortedContributionCalendar();
        List<GitHubRequest.ContributionDay> reversedWeek =
                calendar.weeks().get(2).contributionDays();

        GitHubRequest.ContributionDay firstDay = getFirstDay(calendar);
        GitHubRequest.ContributionDay lastDay = getLastDay(calendar);

        //then
        assertThat(reversedWeek).extracting(GitHubRequest.ContributionDay::date)
                .isSortedAccordingTo(Comparator.reverseOrder());
        assertThat(firstDay.date()).isEqualTo(FIRST_UNSORTED_CALENDAR_DATE);
        assertThat(lastDay.date()).isEqualTo(LAST_UNSORTED_CALENDAR_DATE);
    }
}
