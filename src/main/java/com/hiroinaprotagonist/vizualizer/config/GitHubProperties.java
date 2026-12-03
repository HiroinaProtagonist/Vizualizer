package com.hiroinaprotagonist.vizualizer.config;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.URL;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "commits.github")
@Validated
public record GitHubProperties(
        @NotBlank
        @URL
        String url,

        @NotBlank
        @Pattern(regexp = TOKEN_REGEX,
                message = "Invalid input provided. Valid auth input required.")
        String token){

        public final static String TOKEN_REGEX = "^(github_pat_|ghp_)[A-Za-z0-9_]+$";
}
