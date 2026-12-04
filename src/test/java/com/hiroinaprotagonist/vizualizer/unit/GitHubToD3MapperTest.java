package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionCalendar;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionDay;
import com.hiroinaprotagonist.vizualizer.model.output.D3DataPoint;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import com.hiroinaprotagonist.vizualizer.model.output.GitHubToD3Mapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import static com.hiroinaprotagonist.vizualizer.model.output.GitHubToD3Mapper.INPUT_MUST_NOT_BE_NULL;
import static com.hiroinaprotagonist.vizualizer.util.TestConstants.*;
import static com.hiroinaprotagonist.vizualizer.util.TestData.*;
import static graphql.Assert.assertNotNull;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.InstanceOfAssertFactories.LOCAL_DATE;
import static org.assertj.core.api.InstanceOfAssertFactories.map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.when;

@ExtendWith(OutputCaptureExtension.class)
class GitHubToD3MapperTest {
    @Mock
    private GitHubToD3Mapper mapper = new GitHubToD3Mapper();

    @Test
    void nullInput_expectedMessage(CapturedOutput logs) {
        //then
        assertThat(logs.getOut().contains(INPUT_MUST_NOT_BE_NULL));
        assertThatThrownBy(() -> mapper.toD3(null))
                .isInstanceOf(NullPointerException.class);
    }

    void outputMapperAssertions(ContributionCalendar input, D3Output output) {
        assertEquals(input.totalContributions(), output.getTotalCommits());

        assertEquals(TOTAL_COMMITS, output.getTotalCommits());
        assertEquals(OLDEST_DATE, output.getOldest().getDate());
        assertEquals(NEWEST_DATE, output.getNewest().getDate());

        assertNotNull(output.getPoints());
        assertThat(output.getPoints()).extracting(D3DataPoint::getDate)
                .isSortedAccordingTo(Comparator.comparing(LocalDate::atStartOfDay));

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
        outputMapperAssertions(input, output);
    }

    @Test
    void unsortedDataMappedCorrectly() {
        //given
        ContributionCalendar input = buildUnsortedContributionCalendar();

        //then
        assertEquals(TOTAL_COMMITS, input.totalContributions());

        assertEquals(LocalDate.of(2026, 11, 15),
                input.weeks().get(0).contributionDays().get(0).date());
        assertEquals(LocalDate.of(2025, 11, 22),
                input.weeks().get(input.weeks().size()-1)
                    .contributionDays().get(input.weeks().get(input.weeks().size()-1)
                        .contributionDays().size()-1).date());

        //when
        D3Output output = mapper.toD3(input);

        //then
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
