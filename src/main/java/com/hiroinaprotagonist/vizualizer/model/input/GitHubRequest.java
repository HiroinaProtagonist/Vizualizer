package com.hiroinaprotagonist.vizualizer.model.input;

import lombok.Builder;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;


@NoArgsConstructor
public final class GitHubRequest {

    @Builder
    public record ContributionCalendar(Long totalContributions,
                                       List<Week> weeks){
        public ContributionCalendar {
            weeks = (weeks == null) ? List.of() : List.copyOf(weeks);
        }
    }

    @Builder
    public record Week(List<ContributionDay> contributionDays){
        public Week {
            contributionDays = contributionDays == null ? List.of() : List.copyOf(contributionDays);
        }
    }

    @Builder
    public record ContributionDay(Long contributionCount, LocalDate date){}
}
