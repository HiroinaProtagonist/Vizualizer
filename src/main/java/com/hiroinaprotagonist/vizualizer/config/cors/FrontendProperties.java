package com.hiroinaprotagonist.vizualizer.config.cors;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.hibernate.validator.constraints.URL;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@ConfigurationProperties(prefix = "commits.frontend")
public record FrontendProperties(
        @NotEmpty
        List<@NotBlank @URL String> origins) {}
