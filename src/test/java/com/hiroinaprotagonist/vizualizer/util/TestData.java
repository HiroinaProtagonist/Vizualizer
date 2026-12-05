package com.hiroinaprotagonist.vizualizer.util;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionCalendar;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionDay;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.Week;
import com.hiroinaprotagonist.vizualizer.model.output.D3DataPoint;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Stream;

import static com.hiroinaprotagonist.vizualizer.util.TestConstants.TOTAL_COMMITS;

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

    private static final ContributionCalendar CALENDAR = getContributionCalendar();

    public static ContributionCalendar buildUnsortedContributionCalendar() {
        int lastWeekIndex = CALENDAR.weeks().size()-1;

        List<ContributionDay> reversedDays
                = new LinkedList<>(getWeek(2).contributionDays());
        Collections.reverse(reversedDays);

        //Test sorting with unsorted week and day data
        Week reversedWeek = Week.builder().contributionDays(reversedDays).build();

        List<Week> weeks = List.of(getWeek(lastWeekIndex),
                getWeek(lastWeekIndex-1),
                reversedWeek,
                getWeek(1),
                getWeek(0));

        Long totalCommits = getCalendarTotalCommits(weeks.stream());

        return ContributionCalendar.builder()
                .weeks(weeks)
                .totalContributions(totalCommits)
                .build();
    }

    public static ContributionDay getFirstDay(ContributionCalendar calendar) {
        return calendar.weeks().get(0).contributionDays().get(0);
    }

    public static ContributionDay getLastDay(ContributionCalendar calendar) {
        return calendar.weeks().get(calendar.weeks().size()-1)
                .contributionDays().get(calendar.weeks().get(calendar.weeks().size()-1)
                        .contributionDays().size()-1);
    }

    public static Long getCalendarTotalCommits(Stream<Week> input) {
        return input.flatMap(c -> c.contributionDays().stream())
                .mapToLong(GitHubRequest.ContributionDay::contributionCount)
                .sum();
    }

    public static List<ContributionDay> getContributionDays() {
        return CALENDAR.weeks().get(0).contributionDays();
    }

    public static ContributionDay getContributionDay(Long commits, LocalDate date) {
        return new ContributionDay(commits, date);
    }

    public static List<Week> getWeeks() {
        return CALENDAR.weeks();
    }

    public static Week getWeek(int index) {
        return CALENDAR.weeks().get(index);
    }

    public static ContributionCalendar getContributionCalendarNullWeeks() {
        return ContributionCalendar.builder()
                .totalContributions(TOTAL_COMMITS)
                .weeks(null)
                .build();
    }

    public static D3Output getD3Output() {
        ContributionCalendar calendar = CALENDAR;

        List<D3DataPoint> points = calendar.weeks().stream()
                .flatMap(w -> w.contributionDays().stream()
                .map(d -> new D3DataPoint(d.contributionCount(), d.date())))
                .toList();

        Long count = getCalendarTotalCommits(calendar.weeks().stream());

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
