package com.hiroinaprotagonist.vizualizer.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "commits.github")
@Validated
public record GitHubUsername(@NotBlank String username) {}
