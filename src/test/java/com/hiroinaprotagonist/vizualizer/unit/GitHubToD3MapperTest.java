package com.hiroinaprotagonist.vizualizer.unit;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionCalendar;
import com.hiroinaprotagonist.vizualizer.model.output.D3DataPoint;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import com.hiroinaprotagonist.vizualizer.model.output.GitHubToD3Mapper;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static com.hiroinaprotagonist.vizualizer.model.output.GitHubToD3Mapper.INPUT_MUST_NOT_BE_NULL;
import static com.hiroinaprotagonist.vizualizer.util.TestConstants.*;
import static com.hiroinaprotagonist.vizualizer.util.TestData.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.InstanceOfAssertFactories.LOCAL_DATE;

class GitHubToD3MapperTest {
    private final GitHubToD3Mapper mapper = new GitHubToD3Mapper();

    @Test
    void d3Output_nullPoints_defensiveCopyEffective() {
        //given
        ContributionCalendar calendar = getContributionCalendar();
        Long totalCommits = getCalendarTotalCommits(calendar.weeks().stream());
        List<D3DataPoint> points = null;
        int pointsInitialSize = 0;

        D3Output output = D3Output.builder()
                .points(points)
                .build();

        //when
        D3DataPoint point = new D3DataPoint(10L, LocalDate.now());
        points = List.of(point);

        //then
        assertThat(output.points()).isEqualTo(List.of());
        assertThat(output.points()).hasSize(pointsInitialSize);
        assertThat(points).hasSize(1);
        assertThatThrownBy(() ->  output.points().add(point))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void d3Output_notNullPoints_defensiveCopyEffective() {
        //given
        ContributionCalendar calendar = getContributionCalendar();
        Long totalCommits = getCalendarTotalCommits(calendar.weeks().stream());
        List<D3DataPoint> points = new ArrayList<>(getPoints(calendar.weeks().stream()));
        D3DataPoint oldest = points.get(0);
        D3DataPoint newest = points.get(points.size()-1);
        int pointsInitialSize = points.size();

        D3Output output = D3Output.builder()
                .points(points)
                .newest(newest)
                .oldest(oldest)
                .totalCommits(totalCommits)
                .build();

        //when
        D3DataPoint point = new D3DataPoint(10L, LocalDate.now());
        points.add(point);

        //then
        assertThat(output.points()).hasSize(pointsInitialSize);
        assertThat(points).hasSize(pointsInitialSize + 1);
        assertThatThrownBy(() ->  output.points().add(point))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    //D3Service passes contents of Optional from fetch to toD3 and cannot pass null.
    //A null would be from a bug resulting in a direct call to
    //toD3(x goes to null) from elsewhere in the application.
    //Graphql schema violation ->
    //  null data.user + errors -> FieldAccessException -> 502 Bad Gateway
    @Test
    void nullInput_expectedMessage() {
        //when
        //then
        assertThatThrownBy(() -> mapper.toD3(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage(INPUT_MUST_NOT_BE_NULL);
    }

    private void outputMapperAssertions(D3Output output) {
        List<D3DataPoint> points = output.points();
        D3DataPoint first = points.get(0);
        D3DataPoint last = points.get(points.size()-1);

        assertThat(first).extracting(D3DataPoint::value, D3DataPoint::date)
                .containsExactly(OLDEST_DATE_POINTS, OLDEST_DATE);

        assertThat(last).extracting(D3DataPoint::value, D3DataPoint::date)
                .containsExactly(NEWEST_DATE_POINTS, NEWEST_DATE);

        assertThat(points).extracting(D3DataPoint::date).isSorted();

        assertThat(output.oldest()).isSameAs(first);
        assertThat(output.newest()).isSameAs(last);
    }

    @Test
    void expectedDataMappedCorrectly() {
        //given
        ContributionCalendar input = getContributionCalendar();

        //when
        D3Output output = mapper.toD3(input);

        //then
        assertThat(output.totalCommits()).isEqualTo(TOTAL_COMMITS);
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
        assertThat(output.totalCommits()).isEqualTo(totalUnsortedCommits);
        outputMapperAssertions(output);
    }

    @Test
    void emptyPoints_mapsToNull() {
        //given
        ContributionCalendar input = getContributionCalendarNullWeeks();

        //when
        D3Output output = mapper.toD3(input);

        //then
        assertThat(output.totalCommits()).isEqualTo(input.totalContributions());
        assertThat(output.points()).isEmpty();
        assertThat(output.oldest()).isNull();
        assertThat(output.newest()).isNull();
    }
}
