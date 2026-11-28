package com.hiroinaprotagonist.vizualizer.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.URL;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import static com.hiroinaprotagonist.vizualizer.config.RestClientConfig.TOKEN_REGEX;

@ConfigurationProperties(prefix = "commits.github")
@Validated
public record GitHubProperties(
        @NotBlank @URL String url,

        @NotBlank
        @Pattern(regexp = TOKEN_REGEX,
                message = "Invalid input provided. Valid auth input required.")
        String token){}
