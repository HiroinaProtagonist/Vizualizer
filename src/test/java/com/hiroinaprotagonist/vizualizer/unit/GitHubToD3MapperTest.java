package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionCalendar;
import com.hiroinaprotagonist.vizualizer.model.output.D3DataPoint;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import com.hiroinaprotagonist.vizualizer.model.output.GitHubToD3Mapper;
import org.junit.jupiter.api.Test;

import static com.hiroinaprotagonist.vizualizer.util.TestConstants.*;
import static com.hiroinaprotagonist.vizualizer.util.TestData.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class GitHubToD3MapperTest {
    private final GitHubToD3Mapper mapper = new GitHubToD3Mapper();

    void outputMapperAssertions(D3Output output) {
        assertEquals(OLDEST_DATE, output.getOldest().getDate());
        assertEquals(NEWEST_DATE, output.getNewest().getDate());

        assertThat(output.getPoints()).isNotNull();
        assertThat(output.getPoints()).extracting(D3DataPoint::getDate).isSorted();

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

        //when
        D3Output output = mapper.toD3(input);

        //then
        assertEquals(TOTAL_COMMITS, output.getTotalCommits());
        outputMapperAssertions(output);
    }

    @Test
    void unsortedDataMappedCorrectly() {
        //given
        ContributionCalendar input = buildUnsortedContributionCalendar();
        Long totalUnsortedCommits = getCalendarTotalCommits(input.weeks().stream());

        //when
        D3Output output = mapper.toD3(input);

        //then
        assertEquals(totalUnsortedCommits, output.getTotalCommits());
        outputMapperAssertions(output);
    }

    @Test
    void emptyPoints_mapsToNull() {
        //given
       ContributionCalendar input = getContributionCalendarNullWeeks();

        //when
        D3Output output = mapper.toD3(input);

        //then
        assertEquals(input.totalContributions(), output.getTotalCommits());
        assertThat(output.getPoints()).isEmpty();
        assertNull(output.getOldest());
        assertNull(output.getNewest());
    }
}
