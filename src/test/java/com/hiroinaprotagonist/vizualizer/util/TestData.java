package com.hiroinaprotagonist.vizualizer.util;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionCalendar;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionDay;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.Week;
import com.hiroinaprotagonist.vizualizer.model.output.D3DataPoint;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import static com.hiroinaprotagonist.vizualizer.util.TestConstants.TOTAL_COMMITS;

@Slf4j
public class TestData {

    public static ContributionCalendar getCalendarFromJson() {
        return DeserializationHelper.load(
                "/json/GitHubSampleCommits.json",
                "/data/user/contributionsCollection/contributionCalendar",
                ContributionCalendar.class
        );
    }

    public static ContributionCalendar getContributionCalendar() {
        return getCalendarFromJson();
    }

    public static final Long TOTAL_UNSORTED_COMMITS = 45L;
    public static ContributionCalendar buildUnsortedContributionCalendar() {
        int lastWeekIndex = getContributionCalendar().weeks().size()-1;

        List<ContributionDay> reversedDays
                = new LinkedList<>(getWeek(2).contributionDays());
        Collections.reverse(reversedDays);

        Week reversedWeek = Week.builder().contributionDays(reversedDays).build();

        List<Week> weeks = List.of(getWeek(lastWeekIndex),
                getWeek(lastWeekIndex-1),
                reversedWeek,
                getWeek(1),
                getWeek(0));

        Long totalCommits = weeks.stream()
                .flatMap(c -> c.contributionDays().stream())
                        .mapToLong(ContributionDay::contributionCount)
                        .sum();

        return ContributionCalendar.builder()
                .weeks(weeks)
                .totalContributions(totalCommits)
                .build();
    }

    public static List<ContributionDay> getContributionDays() {
        return getContributionCalendar().weeks().get(0).contributionDays();
    }

    public static ContributionDay getContributionDay(Long commits, LocalDate date) {
        return new ContributionDay(commits, date);
    }

    public static List<Week> getWeeks() {
        return getContributionCalendar().weeks();
    }

    public static Week getWeek(int index) {
        return getContributionCalendar().weeks().get(index);
    }

    public static ContributionCalendar getContributionCalendarNullWeeks() {
        return ContributionCalendar.builder()
                .totalContributions(TOTAL_COMMITS)
                .weeks(null)
                .build();
    }

    public static D3Output getD3Output() {
        ContributionCalendar calendar = getContributionCalendar();

        List<D3DataPoint> points = calendar.weeks().stream()
                .flatMap(w -> w.contributionDays().stream()
                .map(d -> new D3DataPoint(d.contributionCount(), d.date())))
                .toList();

        Long count = calendar.weeks().stream()
                .flatMap(w -> w.contributionDays().stream())
                .mapToLong(ContributionDay::contributionCount)
                .sum();

        D3DataPoint oldest = points.get(0);

        D3DataPoint newest = points.get(points.size()-1);

        return D3Output.builder()
                .points(points)
                .newest(newest)
                .oldest(oldest)
                .totalCommits(count)
                .build();
    }
}
