package com.hiroinaprotagonist.vizualizer.model.output;

import com.hiroinaprotagonist.vizualizer.exceptions.InvalidUpstreamDataException;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionCalendar;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
public class GitHubToD3Mapper {
    public static final String INPUT_MUST_NOT_BE_NULL = "Input must not be null.";
    public static final String INVALID_UPSTREAM_DATA_EXCEPTION_THROWN =
            "Invalid upstream data exception thrown: ";

    public D3Output toD3(ContributionCalendar input) {
            try {
                Objects.requireNonNull(input, INPUT_MUST_NOT_BE_NULL);
            } catch (NullPointerException e) {
                log.debug(INVALID_UPSTREAM_DATA_EXCEPTION_THROWN + e);
                throw new InvalidUpstreamDataException(e.getMessage());
            }

        //None of the relevant API nodes are nullable for the current query by schema:
        //https://docs.github.com/en/graphql/reference/users#object-contributioncalendar
        //TODO evaluate different sorts for performance-with lowest priority
        List<D3DataPoint> points = input.weeks().stream()
                .flatMap(w -> w.contributionDays().stream())
//                .sorted(Comparator.comparing(GitHubRequest.ContributionDay::date))
                .map(d -> new D3DataPoint(
                        d.contributionCount(), d.date()))
                .sorted(Comparator.comparing(D3DataPoint::getDate))
                .toList();

        D3DataPoint oldest = points.isEmpty() ? null : points.get(0);
        D3DataPoint newest = points.isEmpty() ? null : points.get(points.size()-1);

        return new D3Output(points, oldest, newest, input.totalContributions());
    }
}
