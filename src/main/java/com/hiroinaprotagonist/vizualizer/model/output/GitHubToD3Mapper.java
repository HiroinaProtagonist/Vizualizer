package com.hiroinaprotagonist.vizualizer.model.output;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.*;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class GitHubToD3Mapper {
    private static final int WEEKDAYS = 7;

    public D3Output toD3(ContributionCalendar input) {
//        ContributionCalendar input = inputOptional.orElse(null);

        List<Week>weeks = input.weeks();

        LocalDate oldestDate = weeks.stream()
                .flatMap(w -> w.contributionDays().stream())
                .map(ContributionDay::date)
                .min(LocalDate::compareTo)
                .orElse(null);

        LocalDate newestDate = weeks.stream()
                .flatMap(w -> w.contributionDays().stream())
                .map(ContributionDay::date)
                .max(LocalDate::compareTo)
                .orElse(null);

        Long highestDayCount = weeks.stream()
                .flatMap(w -> w.contributionDays().stream())
                .mapToLong(c -> c.contributionCount())
                .max()
                .orElse(0L);

        Long lowestDayCount = weeks.stream()
                .flatMap(w -> w.contributionDays().stream())
                .mapToLong(c -> c.contributionCount())
                .min()
                .orElse(0L);

        int valueRange = Math.toIntExact(highestDayCount - lowestDayCount);

        List<D3DataPoint> output = weeks.stream()
                .flatMap(w -> w.contributionDays().stream())
                .map(d -> {
                    return new D3DataPoint(d.contributionCount(), d.date());
                })
                .toList();

        return new D3Output(output, oldestDate, newestDate,
                input.totalContributions());
    }
}
