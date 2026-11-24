package com.hiroinaprotagonist.vizualizer.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(GitHubProperties.class)
public class RestClientConfig {

    @Bean
    public RestClient restClient(GitHubProperties properties,
                                 RestClient.Builder builder) {

        return builder
                .baseUrl(properties.url())
                .defaultHeaders(headers ->
                        headers.setBearerAuth(properties.token()))
                .build();
    }
}
