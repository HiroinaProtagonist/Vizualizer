package com.hiroinaprotagonist.vizualizer.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "commits.github")
@Validated
public record GitHubUsername(@NotBlank
                             @Pattern(regexp = USERNAME_REGEX,
                             message = "Invalid input provided. Valid user input required.")
                             String username) {

    public final static String USERNAME_REGEX =
            "^[A-Za-z0-9](?:[A-Za-z0-9]|-(?=[A-Za-z0-9])){0,38}$";


}
