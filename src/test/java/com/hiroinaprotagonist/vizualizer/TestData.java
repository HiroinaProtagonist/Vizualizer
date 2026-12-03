package com.hiroinaprotagonist.vizualizer;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.*;
import com.hiroinaprotagonist.vizualizer.model.output.D3DataPoint;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;

import java.time.LocalDate;
import java.util.List;

import static com.hiroinaprotagonist.vizualizer.TestConstants.*;

public class TestData {

    public static ContributionCalendar getCalendarFromJson() {
        return DeserializationHelper.load(
                "/json/GitHubSampleCommits.json",
                        ContributionCalendar.class);
    }

    public static ContributionDay getContributionDay(LocalDate date, Long totalCommits) {
        return ContributionDay.builder()
                .date(date)
                .contributionCount(totalCommits)
                .build();
    }

    public static List<ContributionDay> getContributionDays() {
        return List.of(getContributionDay(LocalDate.of(YEAR, MONTH, FIRST_DAY), BASE_COMMITS_VALUE),
                getContributionDay(LocalDate.of(YEAR, MONTH, FIRST_DAY+1),
                        BASE_COMMITS_VALUE +1),
                getContributionDay(LocalDate.of(YEAR, MONTH, FIRST_DAY+2),
                        BASE_COMMITS_VALUE +2),
                getContributionDay(LocalDate.of(YEAR, MONTH, FIRST_DAY+3),
                        BASE_COMMITS_VALUE +3),
                getContributionDay(LocalDate.of(YEAR, MONTH, FIRST_DAY+4),
                        BASE_COMMITS_VALUE +4),
                getContributionDay(LocalDate.of(YEAR, MONTH, FIRST_DAY+5),
                        BASE_COMMITS_VALUE +5),
                getContributionDay(LocalDate.of(YEAR, MONTH, FIRST_DAY+6),
                        BASE_COMMITS_VALUE +6));
    }
    
    //TODO make this functional and dependent on a range to simplify new getWeeks function
    public static Week getWeek() {
        return Week.builder()
                .contributionDays(getContributionDays())
                .build();
    }
    
    public static ContributionCalendar getContributionCalendar() {
        return ContributionCalendar.builder()
                .totalContributions(TOTAL_COMMITS)
                .weeks(List.of(getWeek(), getWeek(), getWeek(), getWeek()))
                .build();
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
