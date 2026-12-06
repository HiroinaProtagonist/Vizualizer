package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionCalendar;
import com.hiroinaprotagonist.vizualizer.model.output.D3DataPoint;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import com.hiroinaprotagonist.vizualizer.model.output.GitHubToD3Mapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.hiroinaprotagonist.vizualizer.model.output.GitHubToD3Mapper.INPUT_MUST_NOT_BE_NULL;
import static com.hiroinaprotagonist.vizualizer.util.TestConstants.*;
import static com.hiroinaprotagonist.vizualizer.util.TestData.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class GitHubToD3MapperTest {
    private final GitHubToD3Mapper mapper = new GitHubToD3Mapper();

    //Case represents a programming error in the graphql query sent to remote api
    //Non-null graphql schema violation results in null data.user and
    //errors re query violation -> FieldAccessException -> 502 Bad Gateway
    @Test
    void nullInput_expectedMessage() {
        //when
        //then
        assertThatThrownBy(() -> mapper.toD3(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage(INPUT_MUST_NOT_BE_NULL);
    }

    private void outputMapperAssertions(D3Output output) {
        List<D3DataPoint> points = output.getPoints();
        D3DataPoint first = points.get(0);
        D3DataPoint last = points.get(points.size()-1);

        assertThat(first).extracting(D3DataPoint::getValue, D3DataPoint::getDate)
                .containsExactly(OLDEST_DATE_POINTS, OLDEST_DATE);

        assertThat(last).extracting(D3DataPoint::getValue, D3DataPoint::getDate)
                        .containsExactly(NEWEST_DATE_POINTS, NEWEST_DATE);

        assertThat(points).extracting(D3DataPoint::getDate).isSorted();

        assertThat(output.getOldest()).isSameAs(first);
        assertThat(output.getNewest()).isSameAs(last);
    }

    @Test
    void expectedDataMappedCorrectly() {
        //given
        ContributionCalendar input = getContributionCalendar();

        //when
        D3Output output = mapper.toD3(input);

        //then
        assertThat(output.getTotalCommits()).isEqualTo(TOTAL_COMMITS);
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
        assertThat(output.getTotalCommits()).isEqualTo(totalUnsortedCommits);
        outputMapperAssertions(output);
    }

    @Test
    void emptyPoints_mapsToNull() {
        //given
        ContributionCalendar input = getContributionCalendarNullWeeks();

        //when
        D3Output output = mapper.toD3(input);

        //then
        assertThat(output.getTotalCommits()).isEqualTo(input.totalContributions());
        assertThat(output.getPoints()).isEmpty();
        assertThat(output.getOldest()).isNull();
        assertThat(output.getNewest()).isNull();
    }
}
