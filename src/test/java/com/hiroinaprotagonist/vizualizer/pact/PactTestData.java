package com.hiroinaprotagonist.vizualizer.pact;

import java.util.List;

public class PactTestData {
    public static List<PactClasses.Location> getLocation() {
        return List.of(PactClasses.Location
                .builder()
                .line(5)
                .column(3)
                .build());
    }

    public static List<PactClasses.Error> getErrors(String type, List<String> path, String message) {
        return List.of(PactClasses.Error
                .builder()
                .type(type)
                .path(path)
                .locations(getLocation())
                .message(message)
                .build());
    }

    public static PactClasses.GitHubError getException404(String type,
                                                   List<String> path,
                                                   String message) {
        return PactClasses.GitHubError
                .builder()
                .errors(getErrors(type, path, message))
                .build();
    }
}
