package com.hiroinaprotagonist.vizualizer.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import static com.hiroinaprotagonist.vizualizer.controller.D3Controller.USERNAME_REGEX;

//Github username ref: https://docs.github.com/en/enterprise-cloud@latest/admin/managing-iam/iam-configuration-reference/username-considerations-for-external-authentication

@ConfigurationProperties(prefix = "commits.github")
@Validated
public record GitHubUsername(@NotBlank
                             @Pattern(regexp = USERNAME_REGEX,
                             message = "Invalid input provided. Valid user input required.")
                             String username) {}
