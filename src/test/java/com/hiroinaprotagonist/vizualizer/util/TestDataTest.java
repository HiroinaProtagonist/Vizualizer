package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.hiroinaprotagonist.vizualizer.TestData.getCalendarFromJson;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class TestDataTest {

    @Test
    void calendarDeserializesCorrectly() {
        //given
        //when
        GitHubRequest.ContributionCalendar calendar
                = getCalendarFromJson(
                "/json/GitHubSampleCommits.json",
                "/data/user/contributionsCollection/contributionCalendar");

        //then
        assertNotNull(calendar);
        assertThat(calendar.totalContributions()).isEqualTo(214L);
        assertThat(calendar.weeks().get(0).contributionDays().get(0).contributionCount())
                .isEqualTo(15);
        assertThat(calendar.weeks().get(0).contributionDays().get(0).date())
                .isEqualTo(LocalDate.of(2025, 11, 16));
    }
}
