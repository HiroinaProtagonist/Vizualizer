package com.hiroinaprotagonist.vizualizer.service;

import com.hiroinaprotagonist.vizualizer.config.GitHubUsername;
import com.hiroinaprotagonist.vizualizer.exceptions.UnknownUserException;
import com.hiroinaprotagonist.vizualizer.model.input.CommitsSource;
import com.hiroinaprotagonist.vizualizer.model.output.D3Output;
import com.hiroinaprotagonist.vizualizer.model.output.GitHubToD3Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;

@EnableConfigurationProperties(GitHubUsername.class)
@Service
@RequiredArgsConstructor
public class D3Service {
    private final CommitsSource source;
    private final GitHubToD3Mapper mapper;
    private final GitHubUsername props;

    public D3Output getCalendarOutput(String username) throws UnknownUserException {
        if(!(username.equals(props.username()))) {
            throw new UnknownUserException(username);
        }

        return source.fetch(username).map(mapper::toD3).orElse(null);
    }
}
