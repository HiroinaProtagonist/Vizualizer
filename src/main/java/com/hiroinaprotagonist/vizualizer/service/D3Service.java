package com.hiroinaprotagonist.vizualizer.service;

import com.hiroinaprotagonist.vizualizer.config.GitHubUsername;
import com.hiroinaprotagonist.vizualizer.exceptions.UnknownUserException;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import com.hiroinaprotagonist.vizualizer.model.output.GitHubToD3Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import static com.hiroinaprotagonist.vizualizer.config.caching.CacheConfig.CALENDAR;

@EnableConfigurationProperties(GitHubUsername.class)
@Service
@RequiredArgsConstructor
public class D3Service {
    private final CommitsSource source;
    private final GitHubToD3Mapper mapper;
    private final GitHubUsername props;

    @Cacheable(cacheNames = CALENDAR, sync = true,
            key = "#username.toLowerCase(T(java.util.Locale).ROOT)")
    public D3Output getCalendarOutput(String username) {
        if (!(username.equalsIgnoreCase(props.username()))) {
            throw new UnknownUserException(username);
        }

        return source.fetch(username)
                .map(mapper::toD3)
                .orElseThrow(() -> new UnknownUserException(username));
    }
}
