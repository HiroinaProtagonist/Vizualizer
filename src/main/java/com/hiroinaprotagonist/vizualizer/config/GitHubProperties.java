package com.hiroinaprotagonist.vizualizer.config;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.regex.Pattern;

@ConfigurationProperties(prefix = "commits.github")
@Validated
public record GitHubProperties(
        @NotBlank
        @URL(protocol = "https")
        String url,

        @NotBlank
        String token) {

    public static final String TOKEN_REGEX = "^(github_pat_)[A-Za-z0-9_]+$";
    private static final Pattern TOKEN_PATTERN = Pattern.compile(TOKEN_REGEX);

    //@Pattern check on bind prints token in error message.
    @AssertTrue(message = "Invalid input provided. Valid auth input required.")
    public boolean isValidTokenFormat() {
        return token != null && TOKEN_PATTERN.matcher(token).matches();
    }

    @Override
    public String toString() {
        return "GitHubProperties[url=" + url + ", token=*******]";
    }
}
