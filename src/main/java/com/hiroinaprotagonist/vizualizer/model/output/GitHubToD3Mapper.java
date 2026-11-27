package com.hiroinaprotagonist.vizualizer.model.output;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionCalendar;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
public class GitHubToD3Mapper {
    private static final int WEEKDAYS = 7;

    public D3Output toD3(ContributionCalendar input) {
        Objects.requireNonNull(input, "Input must not be null.");

        List<D3DataPoint> points = input.weeks().stream()
                .flatMap(w -> w.contributionDays().stream())
                .filter(d -> d.date() != null)
                .map(d -> new D3DataPoint(
                                Objects.requireNonNullElse(d.contributionCount(), 0L),
                                d.date()))
                .sorted(Comparator.comparing(D3DataPoint::getDate)
                ).toList();

        D3DataPoint oldest = points.isEmpty() ? null : points.get(0);
        D3DataPoint newest = points.isEmpty() ? null : points.get(points.size()-1);

        return new D3Output(points, oldest, newest, input.totalContributions());
    }
}
