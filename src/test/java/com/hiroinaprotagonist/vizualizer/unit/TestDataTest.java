package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.DeserializationHelper;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import static com.hiroinaprotagonist.vizualizer.TestData.getCalendarFromJson;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class TestDataTest {

    @Test
    void calendarDeserializesCorrectly() {
        //given
        //when
        GitHubRequest.ContributionCalendar calendar = getCalendarFromJson();

        //then
        assertNotNull(calendar);
        assertThat(calendar.totalContributions()).isEqualTo(214L);
    }
}
