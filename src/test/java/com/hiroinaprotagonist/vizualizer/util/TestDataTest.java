package com.hiroinaprotagonist.vizualizer.util;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.hiroinaprotagonist.vizualizer.util.TestConstants.*;
import static com.hiroinaprotagonist.vizualizer.util.TestData.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TestDataTest {

    @Test
    void calendarDeserializesCorrectly() {
        //given
        GitHubRequest.ContributionCalendar calendar = getCalendarFromJson();

        GitHubRequest.ContributionDay firstDay = getFirstDay(calendar);
        GitHubRequest.ContributionDay lastDay = getLastDay(calendar);

        //then
        assertThat(calendar.totalContributions()).isEqualTo(TOTAL_COMMITS);

        assertEquals(NEWEST_DATE_POINTS, lastDay.contributionCount());
        assertEquals(NEWEST_DATE, lastDay.date());

        assertThat(firstDay.contributionCount()).isEqualTo(OLDEST_DATE_POINTS);
        assertThat(firstDay.date()).isEqualTo(OLDEST_DATE);
    }

    @Test
    void buildUnsortedCalendarBuildsExpectedCalendar() {
        //when
        GitHubRequest.ContributionCalendar calendar = buildUnsortedContributionCalendar();

        GitHubRequest.ContributionDay firstDay = getFirstDay(calendar);
        GitHubRequest.ContributionDay lastDay = getLastDay(calendar);

        //then
        assertEquals(getCalendarTotalCommits(calendar.weeks().stream()),
                calendar.totalContributions());
        assertEquals(FIRST_UNSORTED_CALENDAR_DATE, firstDay.date());
        assertEquals(LAST_UNSORTED_CALENDAR_DATE, lastDay.date());
    }
}