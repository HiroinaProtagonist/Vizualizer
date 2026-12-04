package com.hiroinaprotagonist.vizualizer.util;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.hiroinaprotagonist.vizualizer.util.TestConstants.*;
import static com.hiroinaprotagonist.vizualizer.util.TestData.getCalendarFromJson;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class TestDataTest {

    @Test
    void calendarDeserializesCorrectly() {
        //given
        //when
        GitHubRequest.ContributionCalendar calendar
                = getCalendarFromJson();

        //then
        assertNotNull(calendar);
        assertThat(calendar.totalContributions()).isEqualTo(TOTAL_COMMITS);
        assertThat(calendar.weeks().get(0).contributionDays().get(0).contributionCount())
                .isEqualTo(OLDEST_DATE_POINTS);
        assertThat(calendar.weeks().get(0).contributionDays().get(0).date())
                .isEqualTo(OLDEST_DATE);
    }
}
