package com.hiroinaprotagonist.vizualizer.model.input;

import java.util.Optional;
import com.hiroinaprotagonist.vizualizer.model.input.GitHubRequest.ContributionCalendar;

public interface CommitsSource {
    Optional<ContributionCalendar> fetch(String username);
}
