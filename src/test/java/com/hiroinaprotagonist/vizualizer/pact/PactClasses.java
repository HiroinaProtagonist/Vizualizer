package com.hiroinaprotagonist.vizualizer.pact;

import lombok.Builder;

import java.util.List;

public record PactClasses() {

    @Builder
    public record GitHubError(
            List<Error> errors
    ) {}

    @Builder
    public record Error(
            String type,
            List<String> path,
            List<Location> locations,
            String message
    ) {}

    @Builder
    public record Location(
            int line,
            int column
    ){}

}
