package com.hiroinaprotagonist.vizualizer.model.output;

import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionCalendar;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import static java.util.stream.Collectors.toList;

@Component
public class GitHubToD3Mapper {
    public static final String INPUT_MUST_NOT_BE_NULL = "Input must not be null.";

    public D3Output toD3(ContributionCalendar input) {
            Objects.requireNonNull(input, INPUT_MUST_NOT_BE_NULL);

        //None of the relevant API nodes are nullable for the current query:
        //https://docs.github.com/en/graphql/reference/users#object-contributioncalendar
        List<D3DataPoint> points = input.weeks().stream()
                .flatMap(w -> w.contributionDays().stream())
                .sorted(Comparator.comparing(GitHubRequest.ContributionDay::date))
                .map(d -> new D3DataPoint(
                                Objects.requireNonNullElse(d.contributionCount(), 0L),
                                d.date()))
//                .sorted(Comparator.comparing(D3DataPoint::getDate)
                .toList();

        D3DataPoint oldest = points.isEmpty() ? null : points.get(0);
        D3DataPoint newest = points.isEmpty() ? null : points.get(points.size()-1);

        return new D3Output(points, oldest, newest, input.totalContributions());
    }
}
