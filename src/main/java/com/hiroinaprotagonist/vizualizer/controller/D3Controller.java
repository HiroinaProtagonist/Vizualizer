package com.hiroinaprotagonist.vizualizer.controller;

import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import com.hiroinaprotagonist.vizualizer.service.D3Service;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

import static com.hiroinaprotagonist.vizualizer.config.GitHubUsername.USERNAME_REGEX;

@RestController
@RequestMapping("/api/github")
@RequiredArgsConstructor
public class D3Controller {

    private final D3Service d3Service;

    @GetMapping("/calendar/{username}")
    public ResponseEntity<D3Output> calendar(
            @PathVariable
            @Pattern(regexp = USERNAME_REGEX) String username) {
        D3Output d3Output = d3Service.getCalendarOutput(username);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofMinutes(30)).cachePublic())
                .body(d3Output);
    }
}
